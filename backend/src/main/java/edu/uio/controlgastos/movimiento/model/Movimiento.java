package edu.uio.controlgastos.movimiento.model;

import edu.uio.controlgastos.categoria.model.Categoria;
import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Modelo (la "M" de MVC): un ingreso o un gasto concreto, por ejemplo
 * "Almuerzo, 3.50 USD, 2026-11-17, categoría Comida".
 * El tipo (INGRESO o GASTO) no se guarda aquí: se toma de la categoría.
 */
@Entity
@Table(name = "movimientos")
public class Movimiento {

    public static final int DIGITOS_ENTEROS_MONTO = 10;
    public static final int DECIMALES_MONTO = 2;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    public static final String ORIGEN_WEB = "WEB";
    /** Registrado por el sistema externo (el banco simulado) a través del servicio SOAP. */
    public static final String ORIGEN_SOAP = "SOAP";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Dueño del movimiento. Se guarda solo el id (sin relación JPA) para que este módulo
     * no dependa de las clases del módulo de autenticación. Puede ser null únicamente en
     * datos creados antes del login, hasta que se registra el primer usuario.
     */
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, precision = DIGITOS_ENTEROS_MONTO + DECIMALES_MONTO, scale = DECIMALES_MONTO)
    private BigDecimal monto;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = LONGITUD_MAXIMA_DESCRIPCION)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    /** Por dónde llegó el movimiento: WEB (el frontend) o SOAP (el sistema externo). */
    @Column(nullable = false, length = 10)
    @ColumnDefault("'" + ORIGEN_WEB + "'")
    private String origen = ORIGEN_WEB;

    /** Constructor vacío que exige JPA. */
    protected Movimiento() {
    }

    public Movimiento(Long usuarioId, BigDecimal monto, LocalDate fecha, String descripcion, Categoria categoria) {
        this.usuarioId = usuarioId;
        actualizar(monto, fecha, descripcion, categoria);
    }

    /**
     * Reemplaza los datos editables del movimiento. El monto se guarda siempre con
     * {@value #DECIMALES_MONTO} decimales (460 → 460.00); el DTO ya garantiza que no trae más.
     */
    public final void actualizar(BigDecimal monto, LocalDate fecha, String descripcion, Categoria categoria) {
        this.monto = monto.setScale(DECIMALES_MONTO, RoundingMode.UNNECESSARY);
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.categoria = categoria;
    }

    /** Un movimiento es ingreso o gasto según su categoría. */
    public TipoMovimiento getTipo() {
        return categoria.getTipo();
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getOrigen() {
        return origen;
    }

    /** Marca el movimiento como registrado por el sistema externo. */
    public Movimiento desdeSistemaExterno() {
        this.origen = ORIGEN_SOAP;
        return this;
    }
}
