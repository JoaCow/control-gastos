package edu.uio.controlgastos.autenticacion.service;

import edu.uio.controlgastos.autenticacion.dto.LoginRequest;
import edu.uio.controlgastos.autenticacion.dto.RegistroRequest;
import edu.uio.controlgastos.autenticacion.dto.SesionResponse;

/** Casos de uso de la autenticación: crear cuenta, entrar y salir. */
public interface AutenticacionService {

    SesionResponse registrar(RegistroRequest request);

    SesionResponse iniciarSesion(LoginRequest request);

    void cerrarSesion(String token);
}
