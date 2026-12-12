package edu.uio.controlgastos.shared.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Anota en el log cuánto tardó el servidor en atender cada petición de la API,
 * por ejemplo {@code GET /api/v1/categorias → 200 en 1,84 ms}.
 *
 * <p>Es un filtro de Servlet: empieza antes de que la petición llegue al servlet
 * y termina cuando el JSON ya está escrito. Sirve para ver cuánto tarda cada operación.
 */
@Component
public class RegistroTiempos extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(RegistroTiempos.class);
    private static final double NANOS_POR_MILISEGUNDO = 1_000_000.0;
    private static final String[] PREFIJOS_MEDIDOS = {"/api/", "/servlet/", "/ws/"};

    @Override
    protected boolean shouldNotFilter(HttpServletRequest peticion) {
        String ruta = peticion.getRequestURI();
        for (String prefijo : PREFIJOS_MEDIDOS) {
            if (ruta.startsWith(prefijo)) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        long inicio = System.nanoTime();
        try {
            cadena.doFilter(peticion, respuesta);
        } finally {
            double milisegundos = (System.nanoTime() - inicio) / NANOS_POR_MILISEGUNDO;
            LOG.info("{} {} → {} en {} ms", peticion.getMethod(), peticion.getRequestURI(), respuesta.getStatus(),
                    String.format(Locale.forLanguageTag("es-EC"), "%.2f", milisegundos));
        }
    }
}
