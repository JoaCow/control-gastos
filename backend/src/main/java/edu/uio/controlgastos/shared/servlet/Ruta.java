package edu.uio.controlgastos.shared.servlet;

import edu.uio.controlgastos.shared.exception.RutaNoEncontradaException;
import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import java.util.Arrays;
import java.util.List;

/**
 * La parte de la URL que viene después de la ruta del servlet ({@code getPathInfo()}), separada
 * en segmentos. Con un servlet registrado en {@code /api/v1/categorias/*}:
 * <ul>
 *   <li>{@code /api/v1/categorias} → sin segmentos ({@link #esRaiz()})</li>
 *   <li>{@code /api/v1/categorias/5} → ["5"] ({@link #id()} = 5)</li>
 *   <li>{@code /api/v1/movimientos/resumen} → ["resumen"] ({@link #es(String)})</li>
 * </ul>
 * En REST esto lo hace Spring con {@code @PathVariable}; aquí se hace a mano.
 */
public record Ruta(String completa, List<String> segmentos) {

    private static final String SEPARADOR = "/";

    public Ruta {
        segmentos = List.copyOf(segmentos);
    }

    /** @param rutaCompleta la URI pedida (para los mensajes de error) */
    public static Ruta de(String rutaCompleta, String pathInfo) {
        List<String> segmentos = pathInfo == null
                ? List.of()
                : Arrays.stream(pathInfo.split(SEPARADOR)).filter(segmento -> !segmento.isBlank()).toList();
        return new Ruta(rutaCompleta, segmentos);
    }

    /** La colección completa, sin nada después: {@code /api/v1/categorias}. */
    public boolean esRaiz() {
        return segmentos.isEmpty();
    }

    /** Un único segmento con ese texto exacto: {@code /resumen}. */
    public boolean es(String literal) {
        return segmentos.size() == 1 && segmentos.getFirst().equals(literal);
    }

    /**
     * El id de {@code /api/v1/categorias/5}.
     *
     * @throws RutaNoEncontradaException  si hay más de un segmento (404)
     * @throws SolicitudInvalidaException si el segmento no es un número (400)
     */
    public Long id() {
        if (segmentos.size() != 1) {
            throw new RutaNoEncontradaException(completa);
        }
        String valor = segmentos.getFirst();
        try {
            return Long.valueOf(valor);
        } catch (NumberFormatException e) {
            throw new SolicitudInvalidaException(ParametrosConsulta.valorInvalido(valor, "id"));
        }
    }
}
