package edu.uio.controlgastos.movimiento.config;

import edu.uio.controlgastos.movimiento.controller.MovimientoServlet;
import edu.uio.controlgastos.movimiento.service.MovimientoService;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra el servlet de movimientos en el Tomcat que trae Spring Boot
 * (el equivalente moderno de declararlo en web.xml). El patrón {@code /*} hace que
 * atienda {@code /api/v1/movimientos}, {@code /api/v1/movimientos/5} y {@code /api/v1/movimientos/resumen}.
 */
@Configuration
public class MovimientoServletConfig {

    @Bean
    public ServletRegistrationBean<MovimientoServlet> movimientoServlet(
            HerramientasServlet herramientas, MovimientoService service) {
        ServletRegistrationBean<MovimientoServlet> registro = new ServletRegistrationBean<>(
                new MovimientoServlet(herramientas, service), MovimientoServlet.RUTA + "/*");
        registro.setName("movimientoServlet");
        return registro;
    }
}
