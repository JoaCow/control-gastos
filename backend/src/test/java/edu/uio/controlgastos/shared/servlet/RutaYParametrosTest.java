package edu.uio.controlgastos.shared.servlet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.shared.exception.RutaNoEncontradaException;
import edu.uio.controlgastos.shared.exception.SolicitudInvalidaException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/** Pruebas de cómo se leen a mano la ruta y los parámetros de la URL. */
class RutaYParametrosTest {

    @Test
    void sinNadaDespuesDeLaRutaDelServletEsLaRaiz() {
        assertThat(Ruta.de("/api/v1/categorias", null).esRaiz()).isTrue();
        assertThat(Ruta.de("/api/v1/categorias/", "/").esRaiz()).isTrue();
    }

    @Test
    void leeElIdYLosLiterales() {
        assertThat(Ruta.de("/api/v1/categorias/5", "/5").id()).isEqualTo(5L);
        assertThat(Ruta.de("/api/v1/movimientos/resumen", "/resumen").es("resumen")).isTrue();
    }

    @Test
    void unIdQueNoEsNumeroEs400YUnaRutaMasLargaEs404() {
        assertThatThrownBy(() -> Ruta.de("/x/abc", "/abc").id())
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("El valor 'abc' no es válido para 'id'");
        assertThatThrownBy(() -> Ruta.de("/x/5/otra", "/5/otra").id())
                .isInstanceOf(RutaNoEncontradaException.class)
                .hasMessage("No existe la ruta /x/5/otra");
    }

    @Test
    void convierteLosParametrosYUsaLosValoresPorDefecto() {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.addParameter("pagina", "2");
        peticion.addParameter("tipo", "GASTO");
        peticion.addParameter("desde", "2026-11-01");
        peticion.addParameter("q", "   ");
        ParametrosConsulta parametros = ParametrosConsulta.de(peticion);

        assertThat(parametros.entero("pagina", 0)).isEqualTo(2);
        assertThat(parametros.entero("tamano", 10)).isEqualTo(10);
        assertThat(parametros.enumeracion("tipo", TipoMovimiento.class)).isEqualTo(TipoMovimiento.GASTO);
        assertThat(parametros.fecha("desde")).isEqualTo(LocalDate.of(2026, 11, 1));
        assertThat(parametros.texto("q")).isNull();
        assertThat(parametros.largo("categoriaId")).isNull();
    }

    @Test
    void valoresMalEscritosOFaltantesSon400ConMensajeClaro() {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.addParameter("pagina", "abc");
        peticion.addParameter("tipo", "AHORRO");
        peticion.addParameter("desde", "17/11/2026");
        ParametrosConsulta parametros = ParametrosConsulta.de(peticion);

        assertThatThrownBy(() -> parametros.entero("pagina", 0)).hasMessage("El valor 'abc' no es válido para 'pagina'");
        assertThatThrownBy(() -> parametros.enumeracion("tipo", TipoMovimiento.class))
                .hasMessage("El valor 'AHORRO' no es válido para 'tipo'");
        assertThatThrownBy(() -> parametros.fecha("desde")).isInstanceOf(SolicitudInvalidaException.class);
        assertThatThrownBy(() -> parametros.fechaObligatoria("hasta")).hasMessage("Falta el parámetro 'hasta'");
    }
}
