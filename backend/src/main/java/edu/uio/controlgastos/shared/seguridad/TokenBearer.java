package edu.uio.controlgastos.shared.seguridad;

import java.util.Optional;

/** Lee el token de la cabecera {@code Authorization: Bearer <token>}. */
public final class TokenBearer {

    private static final String PREFIJO = "Bearer ";

    private TokenBearer() {
    }

    public static Optional<String> extraer(String cabeceraAutorizacion) {
        if (cabeceraAutorizacion == null || !cabeceraAutorizacion.regionMatches(true, 0, PREFIJO, 0, PREFIJO.length())) {
            return Optional.empty();
        }
        String token = cabeceraAutorizacion.substring(PREFIJO.length()).strip();
        return token.isEmpty() ? Optional.empty() : Optional.of(token);
    }
}
