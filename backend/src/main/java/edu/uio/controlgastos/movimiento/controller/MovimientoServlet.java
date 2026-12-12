package edu.uio.controlgastos.movimiento.controller;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.movimiento.dto.FiltroMovimientos;
import edu.uio.controlgastos.movimiento.dto.MovimientoRequest;
import edu.uio.controlgastos.movimiento.dto.MovimientoResponse;
import edu.uio.controlgastos.movimiento.service.MovimientoService;
import edu.uio.controlgastos.movimiento.service.MovimientoServiceImpl;
import edu.uio.controlgastos.shared.response.Pagina;
import edu.uio.controlgastos.shared.seguridad.UsuarioAutenticado;
import edu.uio.controlgastos.shared.servlet.HerramientasServlet;
import edu.uio.controlgastos.shared.servlet.ParametrosConsulta;
import edu.uio.controlgastos.shared.servlet.Ruta;
import edu.uio.controlgastos.shared.servlet.ServletApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;

/**
 * Controlador (la "C" de MVC) hecho con un Servlet: atiende los movimientos del usuario de la sesión, en {@value #RUTA}:
 * <ul>
 *   <li>{@code GET /?q=&tipo=&categoriaId=&desde=&hasta=&orden=&pagina=&tamano=} → 200 con una
 *       {@link Pagina} (y las cabeceras X-Total-Count y Cache-Control: no-store)</li>
 *   <li>{@code GET /resumen?desde=&hasta=} → 200 con los totales del período</li>
 *   <li>{@code GET /{id}} → 200 con un movimiento</li>
 *   <li>{@code POST /} → 201 con el movimiento creado y la cabecera Location</li>
 *   <li>{@code PUT /{id}} → 200 con el movimiento editado</li>
 *   <li>{@code DELETE /{id}} → 204</li>
 * </ul>
 * Todo el trabajo de negocio lo hace {@link MovimientoService}; aquí solo se traduce HTTP.
 */
public class MovimientoServlet extends ServletApi {

    public static final String RUTA = "/api/v1/movimientos";
    static final String RESUMEN = "resumen";
    static final String CABECERA_TOTAL = "X-Total-Count";
    private static final String SIN_CACHE = "no-store";
    private static final String METODOS_COLECCION = "GET, POST";
    private static final String METODOS_RESUMEN = "GET";
    private static final String METODOS_ELEMENTO = "GET, PUT, DELETE";

    private final transient MovimientoService service;

    public MovimientoServlet(HerramientasServlet herramientas, MovimientoService service) {
        super(herramientas);
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        ParametrosConsulta parametros = parametros(peticion);
        if (ruta.esRaiz()) {
            buscar(usuario, parametros, respuesta);
        } else if (ruta.es(RESUMEN)) {
            responder(respuesta, HttpServletResponse.SC_OK, service.resumir(
                    usuario.id(), parametros.fechaObligatoria("desde"), parametros.fechaObligatoria("hasta")));
        } else {
            responder(respuesta, HttpServletResponse.SC_OK, service.obtener(usuario.id(), ruta.id()));
        }
    }

    /** Lee los filtros de la URL; los que no vienen quedan en null (sin ese filtro). */
    private void buscar(UsuarioAutenticado usuario, ParametrosConsulta parametros, HttpServletResponse respuesta)
            throws IOException {
        FiltroMovimientos filtro = new FiltroMovimientos(
                parametros.texto("q"),
                parametros.enumeracion("tipo", TipoMovimiento.class),
                parametros.largo("categoriaId"),
                parametros.fecha("desde"),
                parametros.fecha("hasta"));
        Pagina<MovimientoResponse> resultado = service.buscar(
                usuario.id(),
                filtro,
                parametros.texto("orden"),
                parametros.entero("pagina", MovimientoServiceImpl.PAGINA_POR_DEFECTO),
                parametros.entero("tamano", MovimientoServiceImpl.TAMANO_POR_DEFECTO));
        respuesta.setHeader(CABECERA_TOTAL, String.valueOf(resultado.totalElementos()));
        respuesta.setHeader(HttpHeaders.CACHE_CONTROL, SIN_CACHE);
        responder(respuesta, HttpServletResponse.SC_OK, resultado);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (!ruta.esRaiz()) {
            throw metodoNoPermitido(peticion, ruta);
        }
        MovimientoResponse creado = service.crear(usuario.id(), leerJson(peticion, MovimientoRequest.class));
        responderCreado(respuesta, RUTA + "/" + creado.id(), creado);
    }

    @Override
    protected void doPut(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (ruta.esRaiz() || ruta.es(RESUMEN)) {
            throw metodoNoPermitido(peticion, ruta);
        }
        Long id = ruta.id();
        responder(respuesta, HttpServletResponse.SC_OK,
                service.actualizar(usuario.id(), id, leerJson(peticion, MovimientoRequest.class)));
    }

    @Override
    protected void doDelete(HttpServletRequest peticion, HttpServletResponse respuesta) {
        UsuarioAutenticado usuario = autenticar(peticion);
        Ruta ruta = ruta(peticion);
        if (ruta.esRaiz() || ruta.es(RESUMEN)) {
            throw metodoNoPermitido(peticion, ruta);
        }
        service.eliminar(usuario.id(), ruta.id());
        responderSinContenido(respuesta);
    }

    @Override
    protected String metodosPermitidos(Ruta ruta) {
        if (ruta.esRaiz()) {
            return METODOS_COLECCION;
        }
        return ruta.es(RESUMEN) ? METODOS_RESUMEN : METODOS_ELEMENTO;
    }
}
