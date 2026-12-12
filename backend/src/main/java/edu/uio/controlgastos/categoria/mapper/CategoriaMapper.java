package edu.uio.controlgastos.categoria.mapper;

import edu.uio.controlgastos.categoria.dto.CategoriaRequest;
import edu.uio.controlgastos.categoria.dto.CategoriaResponse;
import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.shared.util.Textos;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad {@link Categoria} y sus DTO. No contiene reglas de negocio. */
@Component
public class CategoriaMapper {

    public Categoria aEntidad(CategoriaRequest request, Long usuarioId) {
        return new Categoria(
                usuarioId,
                Textos.limpiar(request.nombre()),
                request.tipo(),
                Textos.limpiar(request.descripcion()));
    }

    public void actualizarEntidad(Categoria categoria, CategoriaRequest request) {
        categoria.actualizar(
                Textos.limpiar(request.nombre()),
                request.tipo(),
                Textos.limpiar(request.descripcion()));
    }

    public CategoriaResponse aRespuesta(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getTipo(),
                categoria.getDescripcion());
    }
}
