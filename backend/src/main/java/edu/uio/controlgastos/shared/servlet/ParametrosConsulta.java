package edu.uio.controlgastos.shared.servlet;

import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Lee los parámetros de la URL ({@code ?pagina=0&tipo=GASTO}) y los convierte al tipo que
 * hace falta. Si un valor no se puede convertir, responde 400 con un mensaje claro.
 * En REST esto lo hace Spring con {@code @RequestParam}; aquí se hace a mano.
 * El servicio SOAP usa las mismas conversiones con {@link #de(Map)}, para que los dos
 * respondan igual ante un valor mal escrito.
 */
public final class ParametrosConsulta {

    private static final String MENSAJE_VALOR_INVALIDO = "El valor '%s' no es válido para '%s'";
    private static final String MENSAJE_FALTANTE = "Falta el parámetro '%s'";

    /** Dado el nombre de un parámetro, devuelve su texto (o null si no vino). */
    private final UnaryOperator<String> lector;

    private ParametrosConsulta(UnaryOperator<String> lector) {
        this.lector = lector;
    }

    public static ParametrosConsulta de(HttpServletRequest peticion) {
        return new ParametrosConsulta(peticion::getParameter);
    }

    /** Los parámetros ya leídos de otro lado (por ejemplo, de un sobre SOAP); admite valores null. */
    public static ParametrosConsulta de(Map<String, String> valores) {
        return new ParametrosConsulta(valores::get);
    }

    static String valorInvalido(String valor, String nombre) {
        return MENSAJE_VALOR_INVALIDO.formatted(valor, nombre);
    }

    /** El texto tal cual, o null si no vino o vino vacío. */
    public String texto(String nombre) {
        String valor = lector.apply(nombre);
        return valor == null || valor.isBlank() ? null : valor;
    }

    public int entero(String nombre, int porDefecto) {
        String valor = texto(nombre);
        if (valor == null) {
            return porDefecto;
        }
        try {
            return Integer.parseInt(valor.strip());
        } catch (NumberFormatException e) {
            throw new SolicitudInvalidaException(valorInvalido(valor, nombre));
        }
    }

    public Long largo(String nombre) {
        String valor = texto(nombre);
        if (valor == null) {
            return null;
        }
        try {
            return Long.valueOf(valor.strip());
        } catch (NumberFormatException e) {
            throw new SolicitudInvalidaException(valorInvalido(valor, nombre));
        }
    }

    /** Fecha en formato AAAA-MM-DD, o null si no vino. */
    public LocalDate fecha(String nombre) {
        String valor = texto(nombre);
        if (valor == null) {
            return null;
        }
        try {
            return LocalDate.parse(valor.strip());
        } catch (DateTimeParseException e) {
            throw new SolicitudInvalidaException(valorInvalido(valor, nombre));
        }
    }

    public LocalDate fechaObligatoria(String nombre) {
        LocalDate fecha = fecha(nombre);
        if (fecha == null) {
            throw new SolicitudInvalidaException(MENSAJE_FALTANTE.formatted(nombre));
        }
        return fecha;
    }

    /** Un valor de un enum escrito exactamente igual (por ejemplo GASTO), o null si no vino. */
    public <E extends Enum<E>> E enumeracion(String nombre, Class<E> tipo) {
        String valor = texto(nombre);
        if (valor == null) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, valor.strip());
        } catch (IllegalArgumentException e) {
            throw new SolicitudInvalidaException(valorInvalido(valor, nombre));
        }
    }
}
