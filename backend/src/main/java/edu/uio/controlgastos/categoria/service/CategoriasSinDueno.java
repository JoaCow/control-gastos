package edu.uio.controlgastos.categoria.service;

import edu.uio.controlgastos.autenticacion.service.DatosSinDueno;
import edu.uio.controlgastos.categoria.repository.CategoriaRepository;
import org.springframework.stereotype.Component;

/** Entrega al primer usuario registrado las categorías creadas antes del login. */
@Component
public class CategoriasSinDueno implements DatosSinDueno {

    private final CategoriaRepository repository;

    public CategoriasSinDueno(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void asignarA(Long usuarioId) {
        repository.asignarSinDueno(usuarioId);
    }
}
