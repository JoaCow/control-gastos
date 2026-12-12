package edu.uio.controlgastos.movimiento.soap;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.movimiento.dto.FiltroMovimientos;
import edu.uio.controlgastos.movimiento.dto.MovimientoRequest;
import edu.uio.controlgastos.movimiento.service.MovimientoService;
import edu.uio.controlgastos.movimiento.service.MovimientoServiceImpl;
import edu.uio.controlgastos.shared.exception.DatosInvalidosException;
import edu.uio.controlgastos.shared.seguridad.UsuarioAutenticado;
import edu.uio.controlgastos.shared.seguridad.ValidadorSesiones;
import edu.uio.controlgastos.shared.servlet.ParametrosConsulta;
import edu.uio.controlgastos.shared.servlet.ServletApi;
import edu.uio.controlgastos.shared.soap.SoapApi;
import jakarta.annotation.Resource;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.xml.ws.WebServiceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio web SOAP de movimientos (JAX-WS), pensado para cargas masivas y pruebas de estrés.
 * Lo publica {@code SoapConfig} en {@value #RUTA}; el contrato está en {@code /ws/movimientos?wsdl}.
 *
 * <p>Operaciones:
 * <ul>
 *   <li>{@code registrarMovimientos}: guarda de 1 a {@value MovimientoServiceImpl#LOTE_MAXIMO}
 *       movimientos en una sola transacción (todos o ninguno).</li>
 *   <li>{@code buscarMovimientos}: la misma búsqueda con filtros y paginación de la API JSON.</li>
 *   <li>{@code consultarMovimiento}: un movimiento por su código (id); si no existe, SOAP Fault 404.</li>
 * </ul>
 * Igual que los servlets, exige {@code Authorization: Bearer <token>} y delega todo el negocio
 * en {@link MovimientoService}. Los errores salen como SOAP Fault (ver {@link SoapApi}).
 */
@WebService(serviceName = "MovimientosService", portName = "MovimientosPort",
        targetNamespace = MovimientosSoap.ESPACIO_NOMBRES)
public class MovimientosSoap {

    public static final String RUTA = "/ws/movimientos";
    public static final String ESPACIO_NOMBRES = "http://controlgastos.uio.edu/movimientos";
    private static final String CAMPO_DEL_LOTE = "movimiento[%d].%s";

    private final MovimientoService service;
    private final ValidadorSesiones sesiones;
    private final Validator validador;

    /** Lo inyecta Metro en cada petición; da acceso a la petición HTTP (y a su cabecera Authorization). */
    @Resource
    private WebServiceContext contexto;

    public MovimientosSoap(MovimientoService service, ValidadorSesiones sesiones, Validator validador) {
        this.service = service;
        this.sesiones = sesiones;
        this.validador = validador;
    }

    @WebMethod
    @WebResult(name = "resultado")
    public ResultadoLoteSoap registrarMovimientos(
            @WebParam(name = "movimiento") List<MovimientoSoapEntrada> movimientos) {
        return SoapApi.atender(() -> {
            UsuarioAutenticado usuario = SoapApi.autenticar(contexto, sesiones);
            List<MovimientoRequest> requests = validar(movimientos == null ? List.of() : movimientos);
            return MovimientoSoapMapper.aResultadoLote(service.crearVarios(usuario.id(), requests));
        });
    }

    /**
     * Todos los parámetros son opcionales; los que no llegan quedan sin filtro (igual que en JSON).
     * Llegan como texto y los convierte {@link ParametrosConsulta}, igual que en el servlet: así un
     * valor mal escrito ({@code <tipo>OTRO</tipo>}, {@code <desde>01/12/2026</desde>}) responde 400
     * en vez de ignorarse (con tipos de JAXB, un valor inválido se convertiría en null sin avisar).
     *
     * @param tipo        INGRESO o GASTO
     * @param desde       fecha AAAA-MM-DD, incluida
     * @param hasta       fecha AAAA-MM-DD, incluida
     * @param orden       fecha (por defecto), monto o categoria
     * @param pagina      desde 0 (por defecto 0)
     * @param tamano      de 1 a 50 (por defecto 10)
     */
    @WebMethod
    @WebResult(name = "pagina")
    public PaginaMovimientosSoap buscarMovimientos(
            @WebParam(name = "texto") String texto,
            @WebParam(name = "tipo") String tipo,
            @WebParam(name = "categoriaId") String categoriaId,
            @WebParam(name = "desde") String desde,
            @WebParam(name = "hasta") String hasta,
            @WebParam(name = "orden") String orden,
            @WebParam(name = "pagina") String pagina,
            @WebParam(name = "tamano") String tamano) {
        return SoapApi.atender(() -> {
            UsuarioAutenticado usuario = SoapApi.autenticar(contexto, sesiones);
            Map<String, String> valores = new HashMap<>();
            valores.put("texto", texto);
            valores.put("tipo", tipo);
            valores.put("categoriaId", categoriaId);
            valores.put("desde", desde);
            valores.put("hasta", hasta);
            valores.put("orden", orden);
            valores.put("pagina", pagina);
            valores.put("tamano", tamano);
            ParametrosConsulta parametros = ParametrosConsulta.de(valores);
            FiltroMovimientos filtro = new FiltroMovimientos(
                    parametros.texto("texto"),
                    parametros.enumeracion("tipo", TipoMovimiento.class),
                    parametros.largo("categoriaId"),
                    parametros.fecha("desde"),
                    parametros.fecha("hasta"));
            return MovimientoSoapMapper.aPagina(service.buscar(
                    usuario.id(),
                    filtro,
                    parametros.texto("orden"),
                    parametros.entero("pagina", MovimientoServiceImpl.PAGINA_POR_DEFECTO),
                    parametros.entero("tamano", MovimientoServiceImpl.TAMANO_POR_DEFECTO)));
        });
    }

    @WebMethod
    @WebResult(name = "movimiento")
    public MovimientoSoapSalida consultarMovimiento(@WebParam(name = "codigo") Long codigo) {
        return SoapApi.atender(() -> {
            UsuarioAutenticado usuario = SoapApi.autenticar(contexto, sesiones);
            if (codigo == null) {
                throw new DatosInvalidosException(ServletApi.MENSAJE_VALIDACION, Map.of("codigo", "El código es obligatorio"));
            }
            return MovimientoSoapMapper.aSalida(service.obtener(usuario.id(), codigo));
        });
    }

    /**
     * Aplica a cada movimiento las mismas validaciones del DTO de la API JSON. Junta todos los
     * errores del lote para que el cliente los corrija de una vez: {@code movimiento[3].monto → …}.
     */
    private List<MovimientoRequest> validar(List<MovimientoSoapEntrada> movimientos) {
        List<MovimientoRequest> requests = new ArrayList<>(movimientos.size());
        Map<String, String> errores = new LinkedHashMap<>();
        for (int i = 0; i < movimientos.size(); i++) {
            MovimientoRequest request = MovimientoSoapMapper.aRequest(movimientos.get(i));
            for (ConstraintViolation<MovimientoRequest> violacion : validador.validate(request)) {
                errores.putIfAbsent(CAMPO_DEL_LOTE.formatted(i, violacion.getPropertyPath()), violacion.getMessage());
            }
            requests.add(request);
        }
        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(ServletApi.MENSAJE_VALIDACION, errores);
        }
        return requests;
    }
}
