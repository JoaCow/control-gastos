package edu.uio.controlgastos.gastofijo.exception;

import edu.uio.controlgastos.shared.exception.RecursoNoEncontradoException;

/**
 * El gasto fijo pedido no existe o es de otro usuario. Al heredar de
 * {@link RecursoNoEncontradoException}, el manejador de errores de {@code ServletApi}
 * ya sabe responder 404 sin cambiarle nada (principio abierto/cerrado).
 */
public class GastoFijoNoEncontradoException extends RecursoNoEncontradoException {

    private static final String RECURSO = "el gasto fijo";

    public GastoFijoNoEncontradoException(Long id) {
        super(RECURSO, id);
    }
}
