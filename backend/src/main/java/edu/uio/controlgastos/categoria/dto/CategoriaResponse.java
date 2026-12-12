package edu.uio.controlgastos.categoria.dto;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;

/**
 * Vista (la "V" de MVC en una API JSON): la forma en que una categoría se devuelve en JSON.
 * Se separa de la entidad para no exponer detalles internos de la base de datos.
 */
public record CategoriaResponse(
        Long id,
        String nombre,
        TipoMovimiento tipo,
        String descripcion
) {
}
