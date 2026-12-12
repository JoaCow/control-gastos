package edu.uio.controlgastos.categoria.config;

import edu.uio.controlgastos.categoria.controller.CategoriaServlet;
import edu.uio.controlgastos.categoria.service.CategoriaService;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra el servlet de categorías en el Tomcat que trae Spring Boot
 * (el equivalente moderno de declararlo en web.xml). El patrón {@code /*} hace que
 * atienda tanto {@code /api/v1/categorias} como {@code /api/v1/categorias/5}.
 */
@Configuration
public class CategoriaServletConfig {

    @Bean
    public ServletRegistrationBean<CategoriaServlet> categoriaServlet(
            HerramientasServlet herramientas, CategoriaService service) {
        ServletRegistrationBean<CategoriaServlet> registro = new ServletRegistrationBean<>(
                new CategoriaServlet(herramientas, service), CategoriaServlet.RUTA + "/*");
        registro.setName("categoriaServlet");
        return registro;
    }
}
