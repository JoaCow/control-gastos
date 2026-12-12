package edu.uio.controlgastos.gastofijo.service;

import edu.uio.controlgastos.autenticacion.service.DatosSinDueno;
import edu.uio.controlgastos.gastofijo.repository.GastoFijoRepository;
import org.springframework.stereotype.Component;

/**
 * Entrega al primer usuario registrado los gastos fijos de ejemplo de {@code schema.sql}
 * que se crearon cuando todavía no había usuarios.
 */
@Component
public class GastosFijosSinDueno implements DatosSinDueno {

    private final GastoFijoRepository repository;

    public GastosFijosSinDueno(GastoFijoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void asignarA(Long usuarioId) {
        repository.asignarSinDueno(usuarioId);
    }
}
