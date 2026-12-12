package edu.uio.controlgastos.shared.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj de la aplicación. Se inyecta en vez de llamar a {@code Instant.now()} directamente
 * para que las pruebas puedan fijar la hora (por ejemplo, para probar sesiones vencidas).
 */
@Configuration
public class RelojConfig {

    @Bean
    public Clock reloj() {
        return Clock.systemUTC();
    }
}
