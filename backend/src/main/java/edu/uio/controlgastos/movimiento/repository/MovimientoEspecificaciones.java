package edu.uio.controlgastos.movimiento.repository;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.movimiento.dto.FiltroMovimientos;
import edu.uio.controlgastos.movimiento.model.Movimiento;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/**
 * Arma la consulta de búsqueda de movimientos con condiciones que se agregan solo si llega
 * el filtro (la misma idea que el "WHERE 1 = 1 AND ..." de la S15, pero con el Criteria API de JPA).
 *
 * <p>Seguridad: el texto del usuario nunca se concatena al SQL; JPA lo envía siempre como parámetro.
 * Además se escapan los comodines % y _ para que se busquen como caracteres normales.
 *
 * <p>Abierto/cerrado: un filtro nuevo es un método más aquí y una línea en {@link #para}.
 */
public final class MovimientoEspecificaciones {

    private static final String ATRIBUTO_USUARIO = "usuarioId";
    private static final String ATRIBUTO_CATEGORIA = "categoria";
    private static final String ATRIBUTO_ID = "id";
    private static final String ATRIBUTO_TIPO = "tipo";
    private static final String ATRIBUTO_NOMBRE = "nombre";
    private static final String ATRIBUTO_DESCRIPCION = "descripcion";
    private static final String ATRIBUTO_FECHA = "fecha";

    /** Tildes que se quitan en la base con translate(), para buscar "economico" y encontrar "Económico". */
    private static final String CON_TILDE = "áàäâéèëêíìïîóòöôúùüûñ";
    private static final String SIN_TILDE = "aaaaeeeeiiiioooouuuun";
    private static final String FUNCION_TRADUCIR = "translate";
    private static final char ESCAPE = '\\';
    private static final String COMODIN = "%";

    private MovimientoEspecificaciones() {
    }

    /** Todos los filtros que vienen, siempre limitados a los movimientos del usuario. */
    public static Specification<Movimiento> para(Long usuarioId, FiltroMovimientos filtro) {
        List<Specification<Movimiento>> condiciones = new ArrayList<>();
        condiciones.add(delUsuario(usuarioId));
        if (filtro.tipo() != null) {
            condiciones.add(deTipo(filtro.tipo()));
        }
        if (filtro.categoriaId() != null) {
            condiciones.add(deCategoria(filtro.categoriaId()));
        }
        if (filtro.desde() != null) {
            condiciones.add(desde(filtro.desde()));
        }
        if (filtro.hasta() != null) {
            condiciones.add(hasta(filtro.hasta()));
        }
        if (filtro.texto() != null && !filtro.texto().isBlank()) {
            condiciones.add(conTexto(filtro.texto()));
        }
        return Specification.allOf(condiciones);
    }

    private static Specification<Movimiento> delUsuario(Long usuarioId) {
        return (raiz, consulta, cb) -> cb.equal(raiz.get(ATRIBUTO_USUARIO), usuarioId);
    }

    private static Specification<Movimiento> deTipo(TipoMovimiento tipo) {
        return (raiz, consulta, cb) -> cb.equal(raiz.get(ATRIBUTO_CATEGORIA).get(ATRIBUTO_TIPO), tipo);
    }

    private static Specification<Movimiento> deCategoria(Long categoriaId) {
        return (raiz, consulta, cb) -> cb.equal(raiz.get(ATRIBUTO_CATEGORIA).get(ATRIBUTO_ID), categoriaId);
    }

    private static Specification<Movimiento> desde(LocalDate fecha) {
        return (raiz, consulta, cb) -> cb.greaterThanOrEqualTo(raiz.get(ATRIBUTO_FECHA), fecha);
    }

    private static Specification<Movimiento> hasta(LocalDate fecha) {
        return (raiz, consulta, cb) -> cb.lessThanOrEqualTo(raiz.get(ATRIBUTO_FECHA), fecha);
    }

    /** La descripción o el nombre de la categoría contienen el texto, sin importar mayúsculas ni tildes. */
    private static Specification<Movimiento> conTexto(String texto) {
        String patron = COMODIN + escaparComodines(normalizar(texto)) + COMODIN;
        return (raiz, consulta, cb) -> {
            Expression<String> descripcion = sinTildes(cb, cb.lower(cb.coalesce(raiz.get(ATRIBUTO_DESCRIPCION), "")));
            Expression<String> categoria = sinTildes(cb, cb.lower(raiz.get(ATRIBUTO_CATEGORIA).get(ATRIBUTO_NOMBRE)));
            return cb.or(cb.like(descripcion, patron, ESCAPE), cb.like(categoria, patron, ESCAPE));
        };
    }

    private static Expression<String> sinTildes(CriteriaBuilder cb, Expression<String> texto) {
        return cb.function(FUNCION_TRADUCIR, String.class, texto, cb.literal(CON_TILDE), cb.literal(SIN_TILDE));
    }

    /** "  Económico " → "economico" (igual que hace translate() en la base). */
    static String normalizar(String texto) {
        return Normalizer.normalize(texto.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    /** "50%_off" → "50\%\_off": los comodines del usuario se buscan como texto literal. */
    static String escaparComodines(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
