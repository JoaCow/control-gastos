package edu.uio.controlgastos.movimiento.service;

import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.categoria.service.BuscadorCategorias;
import edu.uio.controlgastos.movimiento.dto.FiltroMovimientos;
import edu.uio.controlgastos.movimiento.dto.MovimientoRequest;
import edu.uio.controlgastos.movimiento.dto.MovimientoResponse;
import edu.uio.controlgastos.movimiento.dto.ResumenResponse;
import edu.uio.controlgastos.movimiento.dto.TotalCategoriaResponse;
import edu.uio.controlgastos.movimiento.mapper.MovimientoMapper;
import edu.uio.controlgastos.movimiento.model.Movimiento;
import edu.uio.controlgastos.movimiento.repository.MovimientoEspecificaciones;
import edu.uio.controlgastos.movimiento.repository.MovimientoRepository;
import edu.uio.controlgastos.movimiento.repository.TotalPorCategoria;
import edu.uio.controlgastos.shared.exception.RecursoNoEncontradoException;
import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import edu.uio.controlgastos.shared.response.Pagina;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de los movimientos:
 * <ul>
 *   <li>Todo se limita a los movimientos del usuario de la sesión.</li>
 *   <li>La página empieza en 0 y el tamaño va de 1 a {@value #TAMANO_MAXIMO}: nadie puede pedir
 *       la tabla entera de una vez.</li>
 *   <li>En un rango de fechas, "desde" no puede ser posterior a "hasta".</li>
 *   <li>La categoría de un movimiento debe existir y ser del mismo usuario.</li>
 *   <li>Un lote (carga masiva por SOAP) trae de 1 a {@value #LOTE_MAXIMO} movimientos y se guarda
 *       completo o no se guarda nada.</li>
 * </ul>
 * Las validaciones de formato (monto positivo, fecha no futura...) se hacen antes, en el DTO.
 */
@Service
@Transactional(readOnly = true)
public class MovimientoServiceImpl implements MovimientoService {

    /** Límite de tamaño de página: decisión del negocio sobre el uso del sistema. */
    public static final int TAMANO_MAXIMO = 50;
    /** Valores por defecto de la búsqueda cuando el cliente no envía página o tamaño (JSON y SOAP). */
    public static final int PAGINA_POR_DEFECTO = 0;
    public static final int TAMANO_POR_DEFECTO = 10;
    /** Límite de movimientos por lote: evita que una sola petición bloquee la base demasiado tiempo. */
    public static final int LOTE_MAXIMO = 1000;
    private static final String RECURSO = "el movimiento";

    private final MovimientoRepository repository;
    private final BuscadorCategorias buscadorCategorias;
    private final MovimientoMapper mapper;

    public MovimientoServiceImpl(
            MovimientoRepository repository,
            BuscadorCategorias buscadorCategorias,
            MovimientoMapper mapper) {
        this.repository = repository;
        this.buscadorCategorias = buscadorCategorias;
        this.mapper = mapper;
    }

    @Override
    public Pagina<MovimientoResponse> buscar(
            Long usuarioId, FiltroMovimientos filtro, String orden, int pagina, int tamano) {
        validarPaginacion(pagina, tamano);
        validarRango(filtro.desde(), filtro.hasta());
        PageRequest solicitud = PageRequest.of(pagina, tamano, OrdenMovimientos.desdeTexto(orden).criterio());
        return Pagina.desde(repository.findAll(MovimientoEspecificaciones.para(usuarioId, filtro), solicitud))
                .map(mapper::aRespuesta);
    }

    @Override
    public ResumenResponse resumir(Long usuarioId, LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        List<TotalPorCategoria> totales = repository.totalesPorCategoria(usuarioId, desde, hasta);
        BigDecimal ingresos = sumar(totales, TipoMovimiento.INGRESO);
        BigDecimal gastos = sumar(totales, TipoMovimiento.GASTO);
        List<TotalCategoriaResponse> gastosPorCategoria = totales.stream()
                .filter(total -> total.tipo() == TipoMovimiento.GASTO)
                .map(mapper::aTotalCategoria)
                .toList();
        return new ResumenResponse(desde, hasta, ingresos, gastos, ingresos.subtract(gastos), gastosPorCategoria);
    }

    @Override
    public MovimientoResponse obtener(Long usuarioId, Long id) {
        return mapper.aRespuesta(buscarPorId(usuarioId, id));
    }

    @Override
    @Transactional
    public MovimientoResponse crear(Long usuarioId, MovimientoRequest request) {
        Categoria categoria = buscadorCategorias.buscarPorId(usuarioId, request.categoriaId());
        Movimiento guardado = repository.save(mapper.aEntidad(request, categoria, usuarioId));
        return mapper.aRespuesta(guardado);
    }

    @Override
    @Transactional
    public List<MovimientoResponse> crearVarios(Long usuarioId, List<MovimientoRequest> requests) {
        validarLote(requests);
        // Cada categoría se busca una sola vez aunque se repita en muchos movimientos del lote.
        Map<Long, Categoria> categorias = new HashMap<>();
        List<Movimiento> nuevos = requests.stream()
                .map(request -> mapper.aEntidad(request, categorias.computeIfAbsent(
                        request.categoriaId(), id -> buscadorCategorias.buscarPorId(usuarioId, id)), usuarioId))
                .map(Movimiento::desdeSistemaExterno)
                .toList();
        return repository.saveAll(nuevos).stream().map(mapper::aRespuesta).toList();
    }

    @Override
    @Transactional
    public MovimientoResponse actualizar(Long usuarioId, Long id, MovimientoRequest request) {
        Movimiento movimiento = buscarPorId(usuarioId, id);
        Categoria categoria = buscadorCategorias.buscarPorId(usuarioId, request.categoriaId());
        mapper.actualizarEntidad(movimiento, request, categoria);
        return mapper.aRespuesta(movimiento);
    }

    @Override
    @Transactional
    public void eliminar(Long usuarioId, Long id) {
        repository.delete(buscarPorId(usuarioId, id));
    }

    private Movimiento buscarPorId(Long usuarioId, Long id) {
        return repository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
    }

    private static void validarPaginacion(int pagina, int tamano) {
        if (pagina < 0) {
            throw new SolicitudInvalidaException("La página no puede ser negativa (la primera es 0)");
        }
        if (tamano < 1 || tamano > TAMANO_MAXIMO) {
            throw new SolicitudInvalidaException(
                    "El tamaño de página debe estar entre 1 y %d".formatted(TAMANO_MAXIMO));
        }
    }

    private static void validarLote(List<MovimientoRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new SolicitudInvalidaException("Envía al menos un movimiento");
        }
        if (requests.size() > LOTE_MAXIMO) {
            throw new SolicitudInvalidaException(
                    "Un lote admite hasta %d movimientos y llegaron %d".formatted(LOTE_MAXIMO, requests.size()));
        }
    }

    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
    }

    private static BigDecimal sumar(List<TotalPorCategoria> totales, TipoMovimiento tipo) {
        return totales.stream()
                .filter(total -> total.tipo() == tipo)
                .map(TotalPorCategoria::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
