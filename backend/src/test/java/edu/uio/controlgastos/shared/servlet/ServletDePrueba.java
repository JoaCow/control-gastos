package edu.uio.controlgastos.shared.servlet;

import edu.uio.controlgastos.shared.seguridad.ValidadorSesiones;
import jakarta.servlet.http.HttpServlet;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Ayudas para probar los servlets sin levantar Tomcat: arma peticiones simuladas,
 * ejecuta el servlet y lee el JSON de la respuesta.
 */
public final class ServletDePrueba {

    public static final String TOKEN = "token-de-prueba";
    /** Igual que el JsonMapper de Spring Boot: ignora propiedades desconocidas (como un "id" enviado de más). */
    public static final JsonMapper JSON = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();
    private static final ValidatorFactory FABRICA_VALIDADORES = Validation.buildDefaultValidatorFactory();

    private ServletDePrueba() {
    }

    public static HerramientasServlet herramientas(ValidadorSesiones sesiones) {
        Validator validador = FABRICA_VALIDADORES.getValidator();
        return new HerramientasServlet(JSON, validador, sesiones);
    }

    /**
     * Una petición a {@code rutaServlet + resto}, como la armaría Tomcat: la parte que va después
     * de la ruta del servlet queda en pathInfo.
     */
    public static MockHttpServletRequest peticion(String metodo, String rutaServlet, String resto) {
        MockHttpServletRequest peticion = new MockHttpServletRequest(metodo, rutaServlet + resto);
        peticion.setServletPath(rutaServlet);
        peticion.setPathInfo(resto.isEmpty() ? null : resto);
        peticion.setCharacterEncoding(StandardCharsets.UTF_8.name());
        return peticion;
    }

    public static MockHttpServletRequest conToken(MockHttpServletRequest peticion) {
        peticion.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN);
        return peticion;
    }

    public static MockHttpServletRequest conJson(MockHttpServletRequest peticion, String json) {
        peticion.setContentType("application/json");
        peticion.setContent(json.getBytes(StandardCharsets.UTF_8));
        return peticion;
    }

    /** Ejecuta el servlet como lo haría Tomcat (service elige doGet, doPost, etc.). */
    public static MockHttpServletResponse ejecutar(HttpServlet servlet, MockHttpServletRequest peticion) throws Exception {
        MockHttpServletResponse respuesta = new MockHttpServletResponse();
        servlet.service(peticion, respuesta);
        return respuesta;
    }

    public static JsonNode cuerpo(MockHttpServletResponse respuesta) throws Exception {
        return JSON.readTree(respuesta.getContentAsString(StandardCharsets.UTF_8));
    }
}
