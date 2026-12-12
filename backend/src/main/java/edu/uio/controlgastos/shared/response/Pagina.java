package edu.uio.controlgastos.shared.response;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * Respuesta paginada reutilizable para cualquier listado (movimientos, y más adelante otros).
 * Jackson serializa solo los cinco componentes; los métodos {@code de}, {@code desde} y {@code map}
 * no aparecen en el JSON.
 *
 * @param contenido      elementos de esta página
 * @param pagina         número de página, empezando en 0
 * @param tamano         cuántos elementos se pidieron por página
 * @param totalElementos cuántos elementos cumplen los filtros (en todas las páginas)
 * @param totalPaginas   cuántas páginas hay con ese tamaño
 */
public record Pagina<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas
) {

    /** Crea la página calculando el total de páginas, para que nadie se equivoque en la cuenta. */
    public static <T> Pagina<T> de(List<T> contenido, int pagina, int tamano, long totalElementos) {
        int totalPaginas = (int) Math.ceil((double) totalElementos / tamano);
        return new Pagina<>(List.copyOf(contenido), pagina, tamano, totalElementos, totalPaginas);
    }

    /** Adapta la página de Spring Data (que ya trae el conteo hecho con los mismos filtros). */
    public static <T> Pagina<T> desde(Page<T> pagina) {
        return de(pagina.getContent(), pagina.getNumber(), pagina.getSize(), pagina.getTotalElements());
    }

    /** Convierte el contenido (por ejemplo, de entidades a DTO) conservando los datos de paginación. */
    public <R> Pagina<R> map(Function<? super T, ? extends R> conversor) {
        List<R> convertidos = contenido.stream().<R>map(conversor).toList();
        return new Pagina<>(convertidos, pagina, tamano, totalElementos, totalPaginas);
    }
}
