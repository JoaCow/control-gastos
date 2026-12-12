package edu.uio.controlgastos.shared.servlet;

import edu.uio.controlgastos.shared.seguridad.ValidadorSesiones;
import jakarta.validation.Validator;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lo que todos los servlets necesitan además de su servicio: convertir JSON, validar los DTO
 * y comprobar el token. Agruparlo evita constructores largos en cada servlet.
 *
 * @param json      el JsonMapper que configura Spring Boot (fechas ISO, ignora propiedades desconocidas)
 * @param validador el validador de Bean Validation (las anotaciones de los records)
 * @param sesiones  quién valida los tokens
 */
public record HerramientasServlet(JsonMapper json, Validator validador, ValidadorSesiones sesiones) {
}
