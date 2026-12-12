package edu.uio.controlgastos.categoria.service;

/**
 * Pregunta si una categoría está siendo usada por otros datos del sistema.
 *
 * La define este módulo, pero la implementa el módulo movimiento
 * (principio de inversión de dependencias): así categoria no depende de movimiento
 * y no se forma un ciclo entre los dos módulos.
 */
public interface VerificadorUsoCategoria {

    boolean estaEnUso(Long categoriaId);
}
