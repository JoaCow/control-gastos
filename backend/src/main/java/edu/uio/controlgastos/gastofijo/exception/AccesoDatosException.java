package edu.uio.controlgastos.gastofijo.exception;

/**
 * Envuelve una {@link java.sql.SQLException} de JDBC (que es "checked") en una excepción
 * "unchecked", para que el servicio y el servlet no tengan que declararla.
 * {@code ServletApi} la trata como un error no previsto: responde 500 con un mensaje genérico
 * y el detalle (incluida la SQLException original) queda solo en el log del servidor.
 */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
