package edu.uio.controlgastos.autenticacion.config;

import edu.uio.controlgastos.autenticacion.controller.AutenticacionServlet;
import edu.uio.controlgastos.autenticacion.service.AutenticacionService;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra el servlet de autenticación en el Tomcat que trae Spring Boot
 * (el equivalente moderno de declararlo en web.xml).
 */
@Configuration
public class AutenticacionServletConfig {

    @Bean
    public ServletRegistrationBean<AutenticacionServlet> autenticacionServlet(
            HerramientasServlet herramientas, AutenticacionService service) {
        ServletRegistrationBean<AutenticacionServlet> registro = new ServletRegistrationBean<>(
                new AutenticacionServlet(herramientas, service), AutenticacionServlet.RUTA + "/*");
        registro.setName("autenticacionServlet");
        return registro;
    }
}
