package edu.uio.controlgastos.shared.config;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.filter.CorsFilter;

/**
 * Permite que un frontend web en otro origen llame a la API desde el navegador (CORS).
 * Como la API está hecha con servlets, se usa un filtro que se ejecuta antes que ellos
 * y responde también la consulta previa (OPTIONS) del navegador.
 * Los orígenes se configuran en {@code app.cors.origenes-permitidos}.
 */
@Configuration
public class CorsConfig {

    private static final String RUTAS_API = "/api/*";
    /** El simulador del sistema externo llama al servicio SOAP desde el navegador. */
    private static final String RUTAS_SOAP = "/ws/*";
    private static final List<String> METODOS_PERMITIDOS = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");
    private static final List<String> CABECERAS_PERMITIDAS = List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, "SOAPAction");
    /** Cabeceras propias que el navegador deja leer al JavaScript del frontend. */
    private static final List<String> CABECERAS_EXPUESTAS = List.of("X-Total-Count", HttpHeaders.LOCATION);

    @Bean
    public FilterRegistrationBean<CorsFilter> filtroCors(
            @Value("${app.cors.origenes-permitidos}") List<String> origenesPermitidos) {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(origenesPermitidos);
        configuracion.setAllowedMethods(METODOS_PERMITIDOS);
        configuracion.setAllowedHeaders(CABECERAS_PERMITIDAS);
        configuracion.setExposedHeaders(CABECERAS_EXPUESTAS);

        FilterRegistrationBean<CorsFilter> registro = new FilterRegistrationBean<>(new CorsFilter(peticion -> configuracion));
        registro.addUrlPatterns(RUTAS_API, RUTAS_SOAP);
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }
}
