package edu.uio.controlgastos.categoria.service;

import edu.uio.controlgastos.categoria.model.Categoria;

/**
 * Lo único que otros módulos (por ejemplo, movimiento) necesitan de este módulo:
 * obtener una categoría del usuario por su id. Es una interfaz pequeña a propósito
 * (principio de segregación de interfaces): quien la usa no ve el resto del CRUD.
 */
public interface BuscadorCategorias {

    /**
     * Devuelve la categoría con ese id si pertenece al usuario.
     *
     * @throws edu.uio.controlgastos.shared.exception.RecursoNoEncontradoException si no existe o es de otro usuario
     */
    Categoria buscarPorId(Long usuarioId, Long id);
}
