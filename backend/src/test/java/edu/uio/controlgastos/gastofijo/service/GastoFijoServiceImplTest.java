package edu.uio.controlgastos.gastofijo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.uio.controlgastos.gastofijo.dto.GastoFijoRequest;
import edu.uio.controlgastos.gastofijo.dto.GastoFijoResponse;
import edu.uio.controlgastos.gastofijo.dto.ResumenGastosFijosResponse;
import edu.uio.controlgastos.gastofijo.exception.GastoFijoNoEncontradoException;
import edu.uio.controlgastos.gastofijo.mapper.GastoFijoMapper;
import edu.uio.controlgastos.gastofijo.model.Frecuencia;
import edu.uio.controlgastos.gastofijo.model.GastoFijo;
import edu.uio.controlgastos.gastofijo.model.MedioPago;
import edu.uio.controlgastos.gastofijo.model.ResumenGastosFijos;
import edu.uio.controlgastos.gastofijo.repository.GastoFijoRepository;
import edu.uio.controlgastos.shared.exception.ConflictoException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias de las reglas de negocio de gastos fijos (sin base de datos). */
@ExtendWith(MockitoExtension.class)
class GastoFijoServiceImplTest {

    private static final Long USUARIO = 10L;
    private static final Long ID = 7L;
    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);
    // Mediodía UTC: en cualquier zona horaria de América sigue siendo el mismo día.
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private GastoFijoRepository repository;

    private GastoFijoServiceImpl service;

    @BeforeEach
    void configurar() {
        service = new GastoFijoServiceImpl(repository, new GastoFijoMapper(), RELOJ);
    }

    private static GastoFijo gasto(Long id, String nombre, LocalDate proximoPago) {
        GastoFijo gastoFijo = new GastoFijo();
        gastoFijo.setId(id);
        gastoFijo.setUsuarioId(USUARIO);
        gastoFijo.setNombre(nombre);
        gastoFijo.setMonto(new BigDecimal("120.00"));
        gastoFijo.setFrecuencia(Frecuencia.MENSUAL);
        gastoFijo.setMedioPago(MedioPago.TRANSFERENCIA);
        gastoFijo.setProximoPago(proximoPago);
        return gastoFijo;
    }

    @Test
    void crearGuardaElGastoDelUsuarioConElNombreLimpioYElMontoConDosDecimales() {
        when(repository.existeNombre(USUARIO, "Arriendo")).thenReturn(false);
        when(repository.guardar(any(GastoFijo.class))).thenAnswer(invocacion -> {
            GastoFijo nuevo = invocacion.getArgument(0);
            nuevo.setId(ID);
            return nuevo;
        });

        GastoFijoResponse respuesta = service.crear(USUARIO, new GastoFijoRequest(
                "  Arriendo  ", new BigDecimal("250"), Frecuencia.MENSUAL, MedioPago.TRANSFERENCIA, HOY));

        ArgumentCaptor<GastoFijo> guardado = ArgumentCaptor.forClass(GastoFijo.class);
        verify(repository).guardar(guardado.capture());
        assertThat(guardado.getValue().getUsuarioId()).isEqualTo(USUARIO);
        assertThat(respuesta.id()).isEqualTo(ID);
        assertThat(respuesta.nombre()).isEqualTo("Arriendo");
        assertThat(respuesta.monto()).isEqualTo(new BigDecimal("250.00"));
    }

    @Test
    void crearConUnNombreRepetidoDevuelveConflictoYNoGuarda() {
        when(repository.existeNombre(USUARIO, "Internet")).thenReturn(true);

        GastoFijoRequest request = new GastoFijoRequest(
                "Internet", new BigDecimal("28.50"), Frecuencia.MENSUAL, MedioPago.TARJETA_DEBITO, HOY);

        assertThatThrownBy(() -> service.crear(USUARIO, request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe un gasto fijo llamado 'Internet'");
        verify(repository, never()).guardar(any());
    }

    @Test
    void obtenerUnGastoQueNoEsDelUsuarioDevuelveNoEncontrado() {
        when(repository.buscarPorId(USUARIO, ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(USUARIO, ID))
                .isInstanceOf(GastoFijoNoEncontradoException.class)
                .hasMessage("No existe el gasto fijo con id 7");
    }

    @Test
    void resumenUsaLaFechaDeHoyDelReloj() {
        GastoFijo proximo = gasto(1L, "Arriendo", HOY.plusDays(ResumenGastosFijos.DIAS_AVISO));
        GastoFijo lejano = gasto(2L, "Seguro", HOY.plusDays(ResumenGastosFijos.DIAS_AVISO + 1L));
        when(repository.listarPorUsuario(USUARIO)).thenReturn(List.of(proximo, lejano));

        ResumenGastosFijosResponse resumen = service.resumen(USUARIO);

        assertThat(resumen.totalAnual()).isEqualByComparingTo("2880.00");   // 2 × 120 × 12
        assertThat(resumen.totalMensual()).isEqualByComparingTo("240.00");
        assertThat(resumen.diasAviso()).isEqualTo(ResumenGastosFijos.DIAS_AVISO);
        assertThat(resumen.porPagar()).extracting(GastoFijoResponse::nombre).containsExactly("Arriendo");
    }
}
