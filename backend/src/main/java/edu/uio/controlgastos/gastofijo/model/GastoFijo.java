package edu.uio.controlgastos.gastofijo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo (la "M" de MVC): un pago que se repite cada cierto tiempo, como el arriendo,
 * el internet o el gimnasio. Corresponde a una fila de la tabla {@code gastos_fijos}.
 *
 * <p>Es un <b>JavaBean</b>: constructor vacío y un getter y un setter por atributo.
 * A diferencia de {@code Categoria} o {@code Movimiento}, no es una entidad JPA:
 * {@code JdbcGastoFijoRepository} lo llena y lo guarda a mano con SQL.</p>
 */
public class GastoFijo {

    public static final int LONGITUD_MAXIMA_NOMBRE = 60;
    public static final int DIGITOS_ENTEROS_MONTO = 8;
    public static final int DECIMALES_MONTO = 2;

    private Long id;
    /** Dueño del gasto fijo; solo es null en los datos de ejemplo cuando aún no hay usuarios. */
    private Long usuarioId;
    private String nombre;
    private BigDecimal monto;
    private Frecuencia frecuencia;
    private MedioPago medioPago;
    private LocalDate proximoPago;

    /** Constructor vacío que exige la convención JavaBean. */
    public GastoFijo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Frecuencia getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(Frecuencia frecuencia) {
        this.frecuencia = frecuencia;
    }

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public LocalDate getProximoPago() {
        return proximoPago;
    }

    public void setProximoPago(LocalDate proximoPago) {
        this.proximoPago = proximoPago;
    }
}
