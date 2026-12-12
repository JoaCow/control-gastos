package edu.uio.controlgastos.movimiento.service;

import edu.uio.controlgastos.categoria.service.VerificadorUsoCategoria;
import edu.uio.controlgastos.movimiento.repository.MovimientoRepository;
import org.springframework.stereotype.Component;

/**
 * Implementa la pregunta que hace el módulo categoria ("¿esta categoría está en uso?")
 * mirando si tiene movimientos. Ver {@link VerificadorUsoCategoria}.
 */
@Component
public class VerificadorUsoCategoriaPorMovimientos implements VerificadorUsoCategoria {

    private final MovimientoRepository repository;

    public VerificadorUsoCategoriaPorMovimientos(MovimientoRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean estaEnUso(Long categoriaId) {
        return repository.existsByCategoriaId(categoriaId);
    }
}
