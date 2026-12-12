package edu.uio.controlgastos.movimiento.service;

import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;

/**
 * Lista blanca de órdenes permitidos. El valor que llega en {@code ?orden=} nunca se usa
 * como nombre de columna: se traduce a uno de estos criterios fijos o se responde 400.
 * (Un parámetro de SQL solo puede reemplazar valores, no nombres de columnas; por eso
 * {@code ORDER BY :orden} no funciona y concatenarlo abriría la puerta a inyección SQL.)
 *
 * Todos terminan en el id para que el orden sea estable y las páginas no repitan filas.
 */
public enum OrdenMovimientos {

    /** Los más recientes primero (orden por defecto). */
    FECHA("fecha", Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))),
    /** Los montos más altos primero. */
    MONTO("monto", Sort.by(Sort.Order.desc("monto"), Sort.Order.desc("fecha"), Sort.Order.desc("id"))),
    /** Por nombre de categoría (A–Z) y, dentro de cada una, los más recientes primero. */
    CATEGORIA("categoria", Sort.by(Sort.Order.asc("categoria.nombre"), Sort.Order.desc("fecha"), Sort.Order.desc("id")));

    private final String valor;
    private final Sort criterio;

    OrdenMovimientos(String valor, Sort criterio) {
        this.valor = valor;
        this.criterio = criterio;
    }

    public Sort criterio() {
        return criterio;
    }

    /** Traduce el texto recibido; vacío o null = {@link #FECHA}. */
    public static OrdenMovimientos desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return FECHA;
        }
        return Arrays.stream(values())
                .filter(orden -> orden.valor.equalsIgnoreCase(texto.strip()))
                .findFirst()
                .orElseThrow(() -> new SolicitudInvalidaException(
                        "El orden '%s' no es válido; usa uno de: %s".formatted(texto, valoresPermitidos())));
    }

    private static String valoresPermitidos() {
        return Arrays.stream(values()).map(orden -> orden.valor).collect(Collectors.joining(", "));
    }
}
