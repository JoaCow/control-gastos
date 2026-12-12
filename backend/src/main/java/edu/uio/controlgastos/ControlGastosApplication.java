package edu.uio.controlgastos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API de Control de Gastos.
 *
 * El proyecto es un monolito modular organizado por funcionalidad (package by feature):
 * cada módulo (categoria, movimiento) tiene su propio controller, service, repository,
 * model, dto y mapper. Lo común a todos los módulos vive en {@code shared}.
 */
@SpringBootApplication
public class ControlGastosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ControlGastosApplication.class, args);
    }
}
