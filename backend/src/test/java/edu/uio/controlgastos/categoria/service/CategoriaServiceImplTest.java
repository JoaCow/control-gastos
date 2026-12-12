package edu.uio.controlgastos.categoria.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.uio.controlgastos.categoria.dto.CategoriaRequest;
import edu.uio.controlgastos.categoria.dto.CategoriaResponse;
import edu.uio.controlgastos.categoria.mapper.CategoriaMapper;
import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.categoria.repository.CategoriaRepository;
import edu.uio.controlgastos.shared.exception.ConflictoException;
import edu.uio.controlgastos.shared.exception.RecursoNoEncontradoException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/** Pruebas unitarias de las reglas de negocio de categorías (sin base de datos). */
@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    private static final Long USUARIO = 10L;
    private static final Long ID = 1L;

    @Mock
    private CategoriaRepository repository;

    @Mock
    private VerificadorUsoCategoria verificadorUso;

    private CategoriaServiceImpl service;

    @BeforeEach
    void configurar() {
        service = new CategoriaServiceImpl(repository, new CategoriaMapper(), verificadorUso);
    }

    @Test
    void crearGuardaLaCategoriaDelUsuarioConElTextoLimpio() {
        when(repository.existsByUsuarioIdAndNombreIgnoreCase(USUARIO, "Comida")).thenReturn(false);
        when(repository.save(any(Categoria.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        CategoriaResponse respuesta = service.crear(
                USUARIO, new CategoriaRequest("  Comida  ", TipoMovimiento.GASTO, "   "));

        ArgumentCaptor<Categoria> guardada = ArgumentCaptor.forClass(Categoria.class);
        verify(repository).save(guardada.capture());
        assertThat(guardada.getValue().getUsuarioId()).isEqualTo(USUARIO);
        assertThat(respuesta.nombre()).isEqualTo("Comida");
        assertThat(respuesta.descripcion()).isNull();
    }

    @Test
    void crearRechazaUnNombreRepetidoDelMismoUsuario() {
        when(repository.existsByUsuarioIdAndNombreIgnoreCase(USUARIO, "Comida")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(USUARIO, new CategoriaRequest("Comida", TipoMovimiento.GASTO, null)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Comida");
        verify(repository, never()).save(any());
    }

    @Test
    void actualizarRechazaCambiarElTipoSiTieneMovimientos() {
        when(repository.findByIdAndUsuarioId(ID, USUARIO)).thenReturn(Optional.of(categoria("Sueldo", TipoMovimiento.INGRESO)));
        when(repository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(USUARIO, "Sueldo", ID)).thenReturn(false);
        when(verificadorUso.estaEnUso(ID)).thenReturn(true);

        assertThatThrownBy(() -> service.actualizar(
                USUARIO, ID, new CategoriaRequest("Sueldo", TipoMovimiento.GASTO, null)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("tipo");
    }

    @Test
    void actualizarPermiteCambiarElTipoSiNoTieneMovimientos() {
        when(repository.findByIdAndUsuarioId(ID, USUARIO)).thenReturn(Optional.of(categoria("Sueldo", TipoMovimiento.INGRESO)));
        when(repository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(USUARIO, "Sueldo", ID)).thenReturn(false);
        when(verificadorUso.estaEnUso(ID)).thenReturn(false);

        CategoriaResponse respuesta = service.actualizar(
                USUARIO, ID, new CategoriaRequest("Sueldo", TipoMovimiento.GASTO, "Corregida"));

        assertThat(respuesta.tipo()).isEqualTo(TipoMovimiento.GASTO);
        assertThat(respuesta.descripcion()).isEqualTo("Corregida");
    }

    @Test
    void actualizarSinCambiarElTipoNoConsultaSiEstaEnUso() {
        when(repository.findByIdAndUsuarioId(ID, USUARIO)).thenReturn(Optional.of(categoria("Comida", TipoMovimiento.GASTO)));
        when(repository.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(USUARIO, "Alimentación", ID)).thenReturn(false);

        CategoriaResponse respuesta = service.actualizar(
                USUARIO, ID, new CategoriaRequest("Alimentación", TipoMovimiento.GASTO, null));

        assertThat(respuesta.nombre()).isEqualTo("Alimentación");
        verify(verificadorUso, never()).estaEnUso(any());
    }

    @Test
    void eliminarRechazaUnaCategoriaEnUso() {
        when(repository.findByIdAndUsuarioId(ID, USUARIO)).thenReturn(Optional.of(categoria("Comida", TipoMovimiento.GASTO)));
        when(verificadorUso.estaEnUso(ID)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(USUARIO, ID)).isInstanceOf(ConflictoException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void eliminarBorraUnaCategoriaSinMovimientos() {
        Categoria comida = categoria("Comida", TipoMovimiento.GASTO);
        when(repository.findByIdAndUsuarioId(ID, USUARIO)).thenReturn(Optional.of(comida));
        when(verificadorUso.estaEnUso(ID)).thenReturn(false);

        service.eliminar(USUARIO, ID);

        verify(repository).delete(comida);
    }

    @Test
    void unaCategoriaDeOtroUsuarioSeTrataComoInexistente() {
        when(repository.findByIdAndUsuarioId(ID, USUARIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(USUARIO, ID))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("id 1");
    }

    private static Categoria categoria(String nombre, TipoMovimiento tipo) {
        Categoria categoria = new Categoria(USUARIO, nombre, tipo, null);
        ReflectionTestUtils.setField(categoria, "id", ID);
        return categoria;
    }
}
