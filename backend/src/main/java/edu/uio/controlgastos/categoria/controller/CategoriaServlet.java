package edu.uio.controlgastos.categoria.controller;

import edu.uio.controlgastos.categoria.dto.CategoriaRequest;
import edu.uio.controlgastos.categoria.dto.CategoriaResponse;
import edu.uio.controlgastos.categoria.service.CategoriaService;
import edu.uio.controlgastos.shared.seguridad.UsuarioAutenticado;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import edu.uio.controlgastos.shared.servlet.Ruta;
import edu.uio.controlgastos.shared.servlet.ServletApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controlador (la "C" de MVC) hecho con un Servlet: atiende las categorías del usuario de la sesión, en {@value #RUTA}:
 * <ul>
 *   <li>{@code GET /} → 200 con la lista (y la cabecera X-Total-Count)</li>
 *   <li>{@code GET /{id}} → 200 con una categoría</li>
 *   <li>{@code POST /} → 201 con la categoría creada y la cabecera Location</li>
 *   <li>{@code PUT /{id}} → 200 con la categoría editada</li>
 *   <li>{@code DELETE /{id}} → 204</li>
 * </ul>
 * Todo el trabajo de negocio lo hace {@link CategoriaService}; aquí solo se traduce HTTP.
 */
public class CategoriaServlet extends ServletApi {

    public static final String RUTA = "/api/v1/categorias";
    static final String CABECERA_TOTAL = "X-Total-Count";
    private static final String METODOS_COLECCION = "GET, POST";
    private static final String METODOS_ELEMENTO = "GET, PUT, DELETE";

    private final transient CategoriaService service;

    public CategoriaServlet(HerramientasServlet herramientas, CategoriaService service) {
        super(herramientas);
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (ruta.esRaiz()) {
            List<CategoriaResponse> categorias = service.listar(usuario.id());
            respuesta.setHeader(CABECERA_TOTAL, String.valueOf(categorias.size()));
            responder(respuesta, HttpServletResponse.SC_OK, categorias);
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
        CategoriaResponse creada = service.crear(usuario.id(), leerJson(peticion, CategoriaRequest.class));
        responderCreado(respuesta, RUTA + "/" + creada.id(), creada);
    }

    @Override
    protected void doPut(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (ruta.esRaiz()) {
            throw metodoNoPermitido(peticion, ruta);
        }
        Long id = ruta.id();
        responder(respuesta, HttpServletResponse.SC_OK,
                service.actualizar(usuario.id(), id, leerJson(peticion, CategoriaRequest.class)));
    }

    @Override
    protected void doDelete(HttpServletRequest peticion, HttpServletResponse respuesta) {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (ruta.esRaiz()) {
            throw metodoNoPermitido(peticion, ruta);
        }
        service.eliminar(usuario.id(), ruta.id());
        responderSinContenido(respuesta);
    }

    @Override
    protected String metodosPermitidos(Ruta ruta) {
        return ruta.esRaiz() ? METODOS_COLECCION : METODOS_ELEMENTO;
    }
}
