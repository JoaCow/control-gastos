package edu.uio.controlgastos.gastofijo.config;

import edu.uio.controlgastos.gastofijo.controller.GastoFijoServlet;
import edu.uio.controlgastos.gastofijo.service.GastoFijoService;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra el servlet de gastos fijos en el Tomcat de Spring Boot (el equivalente moderno de
 * declararlo en web.xml). El patrón {@code /*} hace que atienda {@code /api/v1/gastos-fijos},
 * {@code /api/v1/gastos-fijos/5} y {@code /api/v1/gastos-fijos/resumen}.
 */
@Configuration
public class GastoFijoServletConfig {

    @Bean
    public ServletRegistrationBean<GastoFijoServlet> gastoFijoServlet(
            HerramientasServlet herramientas, GastoFijoService service) {
        ServletRegistrationBean<GastoFijoServlet> registro = new ServletRegistrationBean<>(
                new GastoFijoServlet(herramientas, service), GastoFijoServlet.RUTA + "/*");
        registro.setName("gastoFijoServlet");
        return registro;
    }
}
