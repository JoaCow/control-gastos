package edu.uio.controlgastos.movimiento.mapper;

import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.movimiento.dto.MovimientoRequest;
import edu.uio.controlgastos.movimiento.dto.MovimientoResponse;
import edu.uio.controlgastos.movimiento.dto.TotalCategoriaResponse;
import edu.uio.controlgastos.movimiento.repository.TotalPorCategoria;
import edu.uio.controlgastos.movimiento.model.Movimiento;
import edu.uio.controlgastos.shared.util.Textos;
import org.springframework.stereotype.Component;

/** Convierte entre la entidad {@link Movimiento} y sus DTO. No contiene reglas de negocio. */
@Component
public class MovimientoMapper {

    public Movimiento aEntidad(MovimientoRequest request, Categoria categoria, Long usuarioId) {
        return new Movimiento(
                usuarioId,
                request.monto(),
                request.fecha(),
                Textos.limpiar(request.descripcion()),
                categoria);
    }

    public void actualizarEntidad(Movimiento movimiento, MovimientoRequest request, Categoria categoria) {
        movimiento.actualizar(
                request.monto(),
                request.fecha(),
                Textos.limpiar(request.descripcion()),
                categoria);
    }

    public TotalCategoriaResponse aTotalCategoria(TotalPorCategoria total) {
        return new TotalCategoriaResponse(total.categoriaId(), total.nombre(), total.total());
    }

    public MovimientoResponse aRespuesta(Movimiento movimiento) {
        Categoria categoria = movimiento.getCategoria();
        return new MovimientoResponse(
                movimiento.getId(),
                movimiento.getMonto(),
                movimiento.getFecha(),
                movimiento.getDescripcion(),
                movimiento.getTipo(),
                categoria.getId(),
                categoria.getNombre());
    }
}
