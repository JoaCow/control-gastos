package edu.uio.controlgastos.categoria.service;

import edu.uio.controlgastos.categoria.dto.CategoriaRequest;
import edu.uio.controlgastos.categoria.dto.CategoriaResponse;
import java.util.List;

/**
 * Casos de uso del CRUD de categorías de un usuario. El servlet depende de esta
 * interfaz y no de la implementación (principio de inversión de dependencias).
 */
public interface CategoriaService {

    List<CategoriaResponse> listar(Long usuarioId);

    CategoriaResponse obtener(Long usuarioId, Long id);

    CategoriaResponse crear(Long usuarioId, CategoriaRequest request);

    CategoriaResponse actualizar(Long usuarioId, Long id, CategoriaRequest request);

    void eliminar(Long usuarioId, Long id);
}
