package edu.uio.controlgastos.movimiento.soap;

import edu.uio.controlgastos.shared.soap.AdaptadorFecha;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Un movimiento tal como llega dentro del sobre SOAP:
 * {@code <movimiento><monto>3.50</monto><fecha>2026-11-17</fecha><descripcion>Almuerzo</descripcion><categoriaId>1</categoriaId></movimiento>}.
 *
 * <p>Es un JavaBean (constructor vacío) y no un record porque JAXB todavía no sabe crear records.
 * Las reglas (monto positivo, fecha no futura…) no van aquí: se revisan con las mismas
 * anotaciones de {@code MovimientoRequest}, así JSON y SOAP validan igual.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "movimientoEntrada", propOrder = {"monto", "fecha", "descripcion", "categoriaId"})
public class MovimientoSoapEntrada {

    @XmlElement(required = true)
    private BigDecimal monto;

    @XmlElement(required = true)
    @XmlJavaTypeAdapter(AdaptadorFecha.class)
    @XmlSchemaType(name = "date")
    private LocalDate fecha;

    private String descripcion;

    @XmlElement(required = true)
    private Long categoriaId;

    /** Constructor vacío que exige JAXB. */
    public MovimientoSoapEntrada() {
    }

    public MovimientoSoapEntrada(BigDecimal monto, LocalDate fecha, String descripcion, Long categoriaId) {
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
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

    public Long getCategoriaId() {
        return categoriaId;
    }
}
