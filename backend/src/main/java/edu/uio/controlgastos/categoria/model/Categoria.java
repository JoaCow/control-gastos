package edu.uio.controlgastos.categoria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Modelo (la "M" de MVC): una categoría para agrupar movimientos,
 * por ejemplo "Comida" (GASTO) o "Sueldo" (INGRESO). Cada usuario tiene las suyas,
 * así que dos usuarios pueden tener una categoría con el mismo nombre.
 */
@Entity
@Table(name = "categorias", uniqueConstraints = @UniqueConstraint(
        name = "uk_categorias_usuario_nombre", columnNames = {"usuario_id", "nombre"}))
public class Categoria {

    public static final int LONGITUD_MAXIMA_NOMBRE = 50;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Dueño de la categoría. Se guarda solo el id (sin relación JPA) para que este módulo
     * no dependa de las clases del módulo de autenticación. Puede ser null únicamente en
     * datos creados antes del login, hasta que se registra el primer usuario.
     */
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, length = LONGITUD_MAXIMA_NOMBRE)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo;

    @Column(length = LONGITUD_MAXIMA_DESCRIPCION)
    private String descripcion;

    /** Constructor vacío que exige JPA. */
    protected Categoria() {
    }

    public Categoria(Long usuarioId, String nombre, TipoMovimiento tipo, String descripcion) {
        this.usuarioId = usuarioId;
        actualizar(nombre, tipo, descripcion);
    }

    /** Reemplaza los datos editables de la categoría (el dueño no cambia). */
    public final void actualizar(String nombre, TipoMovimiento tipo, String descripcion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
