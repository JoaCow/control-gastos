package edu.uio.controlgastos.movimiento.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import edu.uio.controlgastos.movimiento.repository.MovimientoRepository;
import edu.uio.controlgastos.movimiento.repository.TotalPorCategoria;
import edu.uio.controlgastos.shared.exception.RecursoNoEncontradoException;
import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import edu.uio.controlgastos.shared.response.Pagina;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/** Pruebas unitarias de las reglas de negocio de movimientos (sin base de datos). */
@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    private static final Long USUARIO = 10L;
    private static final Long ID_CATEGORIA = 7L;
    private static final Long ID_MOVIMIENTO = 3L;
    private static final LocalDate FECHA = LocalDate.of(2026, 11, 17);
    private static final FiltroMovimientos SIN_FILTROS = new FiltroMovimientos(null, null, null, null, null);

    @Mock
    private MovimientoRepository repository;

    @Mock
    private BuscadorCategorias buscadorCategorias;

    private MovimientoServiceImpl service;

    @BeforeEach
    void configurar() {
        service = new MovimientoServiceImpl(repository, buscadorCategorias, new MovimientoMapper());
    }

    @Test
    void crearGuardaElMovimientoDelUsuarioConElTipoDeLaCategoria() {
        when(buscadorCategorias.buscarPorId(USUARIO, ID_CATEGORIA)).thenReturn(categoria("Comida", TipoMovimiento.GASTO));
        when(repository.save(any(Movimiento.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        MovimientoResponse respuesta = service.crear(
                USUARIO, new MovimientoRequest(new BigDecimal("3.50"), FECHA, " Almuerzo ", ID_CATEGORIA));

        ArgumentCaptor<Movimiento> guardado = ArgumentCaptor.forClass(Movimiento.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getUsuarioId()).isEqualTo(USUARIO);
        assertThat(respuesta.tipo()).isEqualTo(TipoMovimiento.GASTO);
        assertThat(respuesta.categoriaNombre()).isEqualTo("Comida");
        assertThat(respuesta.descripcion()).isEqualTo("Almuerzo");
        assertThat(respuesta.monto()).isEqualByComparingTo("3.50");
    }

    @Test
    void crearFallaSiLaCategoriaNoEsDelUsuario() {
        when(buscadorCategorias.buscarPorId(USUARIO, ID_CATEGORIA))
                .thenThrow(new RecursoNoEncontradoException("la categoría", ID_CATEGORIA));

        assertThatThrownBy(() -> service.crear(
                USUARIO, new MovimientoRequest(BigDecimal.TEN, FECHA, null, ID_CATEGORIA)))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void crearVariosGuardaTodoElLoteYBuscaCadaCategoriaUnaSolaVez() {
        when(buscadorCategorias.buscarPorId(USUARIO, ID_CATEGORIA)).thenReturn(categoria("Comida", TipoMovimiento.GASTO));
        when(repository.saveAll(ArgumentMatchers.<List<Movimiento>>any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        List<MovimientoRequest> lote = List.of(
                new MovimientoRequest(new BigDecimal("3.50"), FECHA, "Almuerzo", ID_CATEGORIA),
                new MovimientoRequest(new BigDecimal("1.25"), FECHA, " Café ", ID_CATEGORIA),
                new MovimientoRequest(BigDecimal.TEN, FECHA, null, ID_CATEGORIA));

        List<MovimientoResponse> creados = service.crearVarios(USUARIO, lote);

        assertThat(creados).extracting(MovimientoResponse::descripcion).containsExactly("Almuerzo", "Café", null);
        assertThat(creados).extracting(MovimientoResponse::monto)
                .containsExactly(new BigDecimal("3.50"), new BigDecimal("1.25"), new BigDecimal("10.00"));
        verify(buscadorCategorias, times(1)).buscarPorId(USUARIO, ID_CATEGORIA);
    }

    @Test
    void crearVariosRechazaUnLoteVacioOMayorAlMaximo() {
        List<MovimientoRequest> demasiados = Collections.nCopies(
                MovimientoServiceImpl.LOTE_MAXIMO + 1, new MovimientoRequest(BigDecimal.ONE, FECHA, null, ID_CATEGORIA));

        assertThatThrownBy(() -> service.crearVarios(USUARIO, List.of()))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("Envía al menos un movimiento");
        assertThatThrownBy(() -> service.crearVarios(USUARIO, demasiados))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("1000");
        verifyNoInteractions(repository, buscadorCategorias);
    }

    @Test
    void crearVariosNoGuardaNadaSiUnaCategoriaNoEsDelUsuario() {
        when(buscadorCategorias.buscarPorId(USUARIO, ID_CATEGORIA)).thenReturn(categoria("Comida", TipoMovimiento.GASTO));
        when(buscadorCategorias.buscarPorId(USUARIO, 99L)).thenThrow(new RecursoNoEncontradoException("la categoría", 99L));
        List<MovimientoRequest> lote = List.of(
                new MovimientoRequest(BigDecimal.ONE, FECHA, null, ID_CATEGORIA),
                new MovimientoRequest(BigDecimal.ONE, FECHA, null, 99L));

        assertThatThrownBy(() -> service.crearVarios(USUARIO, lote)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(repository, never()).saveAll(any());
    }

        @Test
    void actualizarCambiaLaCategoriaYElTipo() {
        Movimiento movimiento = new Movimiento(
                USUARIO, BigDecimal.TEN, FECHA, null, categoria("Comida", TipoMovimiento.GASTO));
        when(repository.findByIdAndUsuarioId(ID_MOVIMIENTO, USUARIO)).thenReturn(Optional.of(movimiento));
        when(buscadorCategorias.buscarPorId(USUARIO, ID_CATEGORIA)).thenReturn(categoria("Sueldo", TipoMovimiento.INGRESO));

        MovimientoResponse respuesta = service.actualizar(
                USUARIO, ID_MOVIMIENTO, new MovimientoRequest(new BigDecimal("500"), FECHA, "Pago", ID_CATEGORIA));

        assertThat(respuesta.tipo()).isEqualTo(TipoMovimiento.INGRESO);
        assertThat(respuesta.categoriaNombre()).isEqualTo("Sueldo");
        assertThat(respuesta.monto()).isEqualTo(new BigDecimal("500.00"));
    }

    @Test
    void buscarPideALaBaseLaPaginaConElOrdenElegido() {
        Movimiento movimiento = new Movimiento(
                USUARIO, BigDecimal.TEN, FECHA, null, categoria("Comida", TipoMovimiento.GASTO));
        when(repository.findAll(ArgumentMatchers.<Specification<Movimiento>>any(), any(Pageable.class)))
                .thenAnswer(invocacion -> new PageImpl<>(List.of(movimiento), invocacion.getArgument(1), 21));

        Pagina<MovimientoResponse> pagina = service.buscar(USUARIO, SIN_FILTROS, "monto", 2, 10);

        ArgumentCaptor<Pageable> solicitud = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(ArgumentMatchers.<Specification<Movimiento>>any(), solicitud.capture());
        assertThat(solicitud.getValue().getPageNumber()).isEqualTo(2);
        assertThat(solicitud.getValue().getPageSize()).isEqualTo(10);
        assertThat(solicitud.getValue().getSort()).isEqualTo(OrdenMovimientos.MONTO.criterio());
        assertThat(pagina.totalElementos()).isEqualTo(21);
        assertThat(pagina.totalPaginas()).isEqualTo(3);
        assertThat(pagina.contenido()).extracting(MovimientoResponse::categoriaNombre).containsExactly("Comida");
    }

    @Test
    void buscarRechazaPaginaNegativaYTamanosFueraDeRango() {
        assertThatThrownBy(() -> service.buscar(USUARIO, SIN_FILTROS, null, -1, 10))
                .isInstanceOf(SolicitudInvalidaException.class);
        assertThatThrownBy(() -> service.buscar(USUARIO, SIN_FILTROS, null, 0, 0))
                .isInstanceOf(SolicitudInvalidaException.class);
        assertThatThrownBy(() -> service.buscar(USUARIO, SIN_FILTROS, null, 0, MovimientoServiceImpl.TAMANO_MAXIMO + 1))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("50");
        verifyNoInteractions(repository);
    }

    @Test
    void buscarRechazaUnRangoDeFechasInvertido() {
        FiltroMovimientos invertido = new FiltroMovimientos(null, null, null, FECHA, FECHA.minusDays(1));

        assertThatThrownBy(() -> service.buscar(USUARIO, invertido, null, 0, 10))
                .isInstanceOf(SolicitudInvalidaException.class);
    }

    @Test
    void resumirSumaIngresosYGastosYDevuelveSoloLosGastosPorCategoria() {
        LocalDate desde = FECHA.withDayOfMonth(1);
        when(repository.totalesPorCategoria(USUARIO, desde, FECHA)).thenReturn(List.of(
                new TotalPorCategoria(4L, "Sueldo", TipoMovimiento.INGRESO, new BigDecimal("460.00")),
                new TotalPorCategoria(1L, "Comida", TipoMovimiento.GASTO, new BigDecimal("30.50")),
                new TotalPorCategoria(2L, "Transporte", TipoMovimiento.GASTO, new BigDecimal("12.00"))));

        ResumenResponse resumen = service.resumir(USUARIO, desde, FECHA);

        assertThat(resumen.ingresos()).isEqualByComparingTo("460.00");
        assertThat(resumen.gastos()).isEqualByComparingTo("42.50");
        assertThat(resumen.balance()).isEqualByComparingTo("417.50");
        assertThat(resumen.gastosPorCategoria()).extracting(TotalCategoriaResponse::nombre)
                .containsExactly("Comida", "Transporte");
    }

    @Test
    void eliminarFallaSiElMovimientoNoEsDelUsuario() {
        when(repository.findByIdAndUsuarioId(ID_MOVIMIENTO, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(USUARIO, ID_MOVIMIENTO))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("movimiento");
        verify(repository, never()).delete(any(Movimiento.class));
    }

    private static Categoria categoria(String nombre, TipoMovimiento tipo) {
        Categoria categoria = new Categoria(USUARIO, nombre, tipo, null);
        ReflectionTestUtils.setField(categoria, "id", ID_CATEGORIA);
        return categoria;
    }
}
