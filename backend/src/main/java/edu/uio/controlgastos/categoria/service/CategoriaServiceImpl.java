package edu.uio.controlgastos.categoria.service;

import edu.uio.controlgastos.categoria.dto.CategoriaRequest;
import edu.uio.controlgastos.categoria.dto.CategoriaResponse;
import edu.uio.controlgastos.categoria.mapper.CategoriaMapper;
import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.categoria.repository.CategoriaRepository;
import edu.uio.controlgastos.shared.exception.ConflictoException;
import edu.uio.controlgastos.shared.exception.RecursoNoEncontradoException;
import edu.uio.controlgastos.shared.util.Textos;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de las categorías (siempre dentro de las del mismo usuario):
 * <ul>
 *   <li>El nombre no se repite (sin distinguir mayúsculas).</li>
 *   <li>No se puede cambiar el tipo de una categoría que ya tiene movimientos.</li>
 *   <li>No se puede eliminar una categoría que ya tiene movimientos.</li>
 *   <li>Una categoría de otro usuario se trata como inexistente (404).</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class CategoriaServiceImpl implements CategoriaService, BuscadorCategorias {

    private static final String RECURSO = "la categoría";

    private final CategoriaRepository repository;
    private final CategoriaMapper mapper;
    private final VerificadorUsoCategoria verificadorUso;

    public CategoriaServiceImpl(
            CategoriaRepository repository,
            CategoriaMapper mapper,
            VerificadorUsoCategoria verificadorUso) {
        this.repository = repository;
        this.mapper = mapper;
        this.verificadorUso = verificadorUso;
    }

    @Override
    public List<CategoriaResponse> listar(Long usuarioId) {
        return repository.findAllByUsuarioIdOrderByNombreAsc(usuarioId).stream()
                .map(mapper::aRespuesta)
                .toList();
    }

    @Override
    public CategoriaResponse obtener(Long usuarioId, Long id) {
        return mapper.aRespuesta(buscarPorId(usuarioId, id));
    }

    @Override
    @Transactional
    public CategoriaResponse crear(Long usuarioId, CategoriaRequest request) {
        String nombre = Textos.limpiar(request.nombre());
        if (repository.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre)) {
            throw nombreRepetido(nombre);
        }
        Categoria guardada = repository.save(mapper.aEntidad(request, usuarioId));
        return mapper.aRespuesta(guardada);
    }

    @Override
    @Transactional
    public CategoriaResponse actualizar(Long usuarioId, Long id, CategoriaRequest request) {
        Categoria categoria = buscarPorId(usuarioId, id);
        String nombre = Textos.limpiar(request.nombre());
        if (repository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(usuarioId, nombre, id)) {
            throw nombreRepetido(nombre);
        }
        boolean cambiaTipo = categoria.getTipo() != request.tipo();
        if (cambiaTipo && verificadorUso.estaEnUso(id)) {
            throw new ConflictoException(
                    "No se puede cambiar el tipo de '%s' porque ya tiene movimientos registrados"
                            .formatted(categoria.getNombre()));
        }
        mapper.actualizarEntidad(categoria, request);
        return mapper.aRespuesta(categoria);
    }

    @Override
    @Transactional
    public void eliminar(Long usuarioId, Long id) {
        Categoria categoria = buscarPorId(usuarioId, id);
        if (verificadorUso.estaEnUso(id)) {
            throw new ConflictoException(
                    "No se puede eliminar '%s' porque tiene movimientos registrados"
                            .formatted(categoria.getNombre()));
        }
        repository.delete(categoria);
    }

    @Override
    public Categoria buscarPorId(Long usuarioId, Long id) {
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
    }

    private static ConflictoException nombreRepetido(String nombre) {
        return new ConflictoException("Ya existe una categoría llamada '%s'".formatted(nombre));
    }
}
