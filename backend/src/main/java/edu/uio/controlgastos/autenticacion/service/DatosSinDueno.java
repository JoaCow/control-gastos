package edu.uio.controlgastos.autenticacion.service;

/**
 * Datos creados antes de que existiera el login (no tienen usuario).
 * Cuando se registra el primer usuario, se le asignan a él.
 *
 * La define este módulo y la implementan los módulos que guardan datos por usuario
 * (categoria, movimiento): así autenticacion no depende de ellos (inversión de dependencias).
 */
public interface DatosSinDueno {

    void asignarA(Long usuarioId);
}
