package edu.uio.controlgastos.gastofijo.service;

import edu.uio.controlgastos.gastofijo.dto.GastoFijoRequest;
import edu.uio.controlgastos.gastofijo.dto.GastoFijoResponse;
import edu.uio.controlgastos.gastofijo.dto.ResumenGastosFijosResponse;
import edu.uio.controlgastos.gastofijo.exception.GastoFijoNoEncontradoException;
import edu.uio.controlgastos.gastofijo.mapper.GastoFijoMapper;
import edu.uio.controlgastos.gastofijo.model.ResumenGastosFijos;
import edu.uio.controlgastos.gastofijo.repository.GastoFijoRepository;
import edu.uio.controlgastos.shared.exception.ConflictoException;
import edu.uio.controlgastos.shared.util.Textos;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Reglas de negocio de los gastos fijos (siempre dentro de los del mismo usuario):
 * <ul>
 *   <li>El nombre no se repite (sin distinguir mayúsculas): 409.</li>
 *   <li>Un gasto fijo de otro usuario se trata como inexistente: 404.</li>
 *   <li>El resumen usa la fecha de hoy del {@link Clock} (en las pruebas se fija).</li>
 * </ul>
 */
@Service
public class GastoFijoServiceImpl implements GastoFijoService {

    private final GastoFijoRepository repository;
    private final GastoFijoMapper mapper;
    private final Clock reloj;

    public GastoFijoServiceImpl(GastoFijoRepository repository, GastoFijoMapper mapper, Clock reloj) {
        this.repository = repository;
        this.mapper = mapper;
        this.reloj = reloj;
    }

    @Override
    public List<GastoFijoResponse> listar(Long usuarioId) {
        return repository.listarPorUsuario(usuarioId).stream()
                .map(mapper::aRespuesta)
                .toList();
    }

    @Override
    public GastoFijoResponse obtener(Long usuarioId, Long id) {
        return repository.buscarPorId(usuarioId, id)
                .map(mapper::aRespuesta)
                .orElseThrow(() -> new GastoFijoNoEncontradoException(id));
    }

    @Override
    public GastoFijoResponse crear(Long usuarioId, GastoFijoRequest request) {
        String nombre = Textos.limpiar(request.nombre());
        if (repository.existeNombre(usuarioId, nombre)) {
            throw new ConflictoException("Ya existe un gasto fijo llamado '%s'".formatted(nombre));
        }
        return mapper.aRespuesta(repository.guardar(mapper.aModelo(request, usuarioId)));
    }

    @Override
    public ResumenGastosFijosResponse resumen(Long usuarioId) {
        ResumenGastosFijos resumen = ResumenGastosFijos.calcular(repository.listarPorUsuario(usuarioId), hoy());
        return mapper.aRespuesta(resumen);
    }

    // El reloj de la app está en UTC; la fecha de "hoy" se toma en la zona del servidor (Ecuador),
    // igual que la validación @FutureOrPresent del DTO.
    private LocalDate hoy() {
        return LocalDate.ofInstant(reloj.instant(), ZoneId.systemDefault());
    }
}
