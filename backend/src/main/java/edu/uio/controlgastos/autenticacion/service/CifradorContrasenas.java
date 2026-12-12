package edu.uio.controlgastos.autenticacion.service;

/**
 * Cifra contraseñas de forma irreversible y comprueba si una contraseña coincide.
 * Es una interfaz para poder cambiar el algoritmo sin tocar el resto del código.
 */
public interface CifradorContrasenas {

    /** Devuelve un texto con todo lo necesario para verificar después (algoritmo, sal y hash). */
    String cifrar(String contrasena);

    boolean coincide(String contrasena, String cifrada);
}
