package edu.uio.controlgastos.movimiento.service;

import edu.uio.controlgastos.autenticacion.service.DatosSinDueno;
import edu.uio.controlgastos.movimiento.repository.MovimientoRepository;
import org.springframework.stereotype.Component;

/** Entrega al primer usuario registrado los movimientos creados antes del login. */
@Component
public class MovimientosSinDueno implements DatosSinDueno {

    private final MovimientoRepository repository;

    public MovimientosSinDueno(MovimientoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void asignarA(Long usuarioId) {
        repository.asignarSinDueno(usuarioId);
    }
}
