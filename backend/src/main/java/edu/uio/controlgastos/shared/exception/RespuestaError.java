package edu.uio.controlgastos.shared.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Formato único de los errores que devuelve la API, para que el frontend web y la app
 * móvil los muestren siempre de la misma manera. Lo escribe {@code ServletApi}.
 *
 * @param estado  código HTTP (400, 404, 409...)
 * @param error   nombre corto del error
 * @param mensaje explicación en español para mostrar al usuario
 * @param campos  errores de validación por campo (vacío si no aplica)
 * @param ruta    ruta de la petición que falló
 * @param fecha   momento en que ocurrió el error
 */
public record RespuestaError(
        int estado,
        String error,
        String mensaje,
        Map<String, String> campos,
        String ruta,
        Instant fecha
) {
}
