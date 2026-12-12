package edu.uio.controlgastos.movimiento.config;

import edu.uio.controlgastos.movimiento.service.MovimientoService;
import edu.uio.controlgastos.movimiento.soap.MovimientosSoap;
import edu.uio.controlgastos.shared.seguridad.ValidadorSesiones;
import edu.uio.controlgastos.shared.soap.EndpointSoap;
import jakarta.validation.Validator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declara el servicio SOAP de movimientos (la línea {@code <endpoint …/>} del {@code sun-jaxws.xml}
 * de la S25). {@code MovimientosSoap} se crea con {@code new} y no como {@code @Component}: así Spring
 * no intenta llenar su {@code @Resource WebServiceContext}, que le corresponde a Metro.
 */
@Configuration
public class MovimientoSoapConfig {

    @Bean
    public EndpointSoap movimientosSoap(MovimientoService service, ValidadorSesiones sesiones, Validator validador) {
        return new EndpointSoap("movimientos", MovimientosSoap.RUTA, new MovimientosSoap(service, sesiones, validador));
    }
}
