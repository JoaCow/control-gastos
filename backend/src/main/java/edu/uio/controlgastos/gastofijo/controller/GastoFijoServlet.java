package edu.uio.controlgastos.gastofijo.controller;

import edu.uio.controlgastos.gastofijo.dto.GastoFijoRequest;
import edu.uio.controlgastos.gastofijo.dto.GastoFijoResponse;
import edu.uio.controlgastos.gastofijo.service.GastoFijoService;
import edu.uio.controlgastos.shared.seguridad.UsuarioAutenticado;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import edu.uio.controlgastos.shared.servlet.Ruta;
import edu.uio.controlgastos.shared.servlet.ServletApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controlador (la "C" de MVC) hecho con un Servlet: atiende los gastos fijos del usuario de la sesión,
 * en {@value #RUTA}:
 * <ul>
 *   <li>{@code GET /} → 200 con la lista (y la cabecera X-Total-Count)</li>
 *   <li>{@code GET /resumen} → 200 con el total anual y mensual y los pagos próximos</li>
 *   <li>{@code GET /{id}} → 200 con un gasto fijo</li>
 *   <li>{@code POST /} → 201 con el gasto fijo creado y la cabecera Location</li>
 * </ul>
 * Todo el trabajo de negocio lo hace {@link GastoFijoService}; aquí solo se traduce HTTP.
 */
public class GastoFijoServlet extends ServletApi {

    public static final String RUTA = "/api/v1/gastos-fijos";
    static final String SEGMENTO_RESUMEN = "resumen";
    static final String CABECERA_TOTAL = "X-Total-Count";
    private static final String METODOS_COLECCION = "GET, POST";
    private static final String METODOS_ELEMENTO = "GET";

    private final transient GastoFijoService service;

    public GastoFijoServlet(HerramientasServlet herramientas, GastoFijoService service) {
        super(herramientas);
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (ruta.esRaiz()) {
            List<GastoFijoResponse> gastos = service.listar(usuario.id());
            respuesta.setHeader(CABECERA_TOTAL, String.valueOf(gastos.size()));
            responder(respuesta, HttpServletResponse.SC_OK, gastos);
        } else if (ruta.es(SEGMENTO_RESUMEN)) {
            responder(respuesta, HttpServletResponse.SC_OK, service.resumen(usuario.id()));
        } else {
            responder(respuesta, HttpServletResponse.SC_OK, service.obtener(usuario.id(), ruta.id()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (!ruta.esRaiz()) {
            throw metodoNoPermitido(peticion, ruta);
        }
        GastoFijoResponse creado = service.crear(usuario.id(), leerJson(peticion, GastoFijoRequest.class));
        responderCreado(respuesta, RUTA + "/" + creado.id(), creado);
    }

    @Override
    protected String metodosPermitidos(Ruta ruta) {
        return ruta.esRaiz() ? METODOS_COLECCION : METODOS_ELEMENTO;
    }
}
