package edu.uio.controlgastos.shared.config;

import edu.uio.controlgastos.shared.seguridad.ValidadorSesiones;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import jakarta.validation.Validator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/** Arma las herramientas comunes que reciben todos los servlets de la API. */
@Configuration
public class ServletApiConfig {

    @Bean
    public HerramientasServlet herramientasServlet(JsonMapper json, Validator validador, ValidadorSesiones sesiones) {
        return new HerramientasServlet(json, validador, sesiones);
    }
}
