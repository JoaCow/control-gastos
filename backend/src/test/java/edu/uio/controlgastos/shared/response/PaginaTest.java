package edu.uio.controlgastos.shared.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Pruebas del cálculo de páginas y de la conversión del contenido. */
class PaginaTest {

    @Test
    void calculaElTotalDePaginasRedondeandoHaciaArriba() {
        assertThat(Pagina.de(List.of("a", "b"), 0, 10, 25).totalPaginas()).isEqualTo(3);
        assertThat(Pagina.de(List.of(), 0, 10, 20).totalPaginas()).isEqualTo(2);
        assertThat(Pagina.de(List.of(), 0, 10, 0).totalPaginas()).isZero();
    }

    @Test
    void mapConvierteElContenidoYConservaLosDatosDePaginacion() {
        Pagina<Integer> numeros = Pagina.de(List.of(1, 2), 1, 2, 5);

        Pagina<String> textos = numeros.map(numero -> "#" + numero);

        assertThat(textos.contenido()).containsExactly("#1", "#2");
        assertThat(textos.pagina()).isEqualTo(1);
        assertThat(textos.tamano()).isEqualTo(2);
        assertThat(textos.totalElementos()).isEqualTo(5);
        assertThat(textos.totalPaginas()).isEqualTo(3);
    }
}
