package edu.uio.controlgastos.movimiento.soap;

import edu.uio.controlgastos.categoria.model.TipoMovimiento;
import edu.uio.controlgastos.shared.soap.AdaptadorFecha;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Un movimiento en la respuesta SOAP: los mismos datos que {@code MovimientoResponse} en JSON. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "movimiento",
        propOrder = {"id", "monto", "fecha", "descripcion", "tipo", "categoriaId", "categoriaNombre"})
public class MovimientoSoapSalida {

    private Long id;
    private BigDecimal monto;

    @XmlJavaTypeAdapter(AdaptadorFecha.class)
    @XmlSchemaType(name = "date")
    private LocalDate fecha;

    private String descripcion;
    private TipoMovimiento tipo;
    private Long categoriaId;
    private String categoriaNombre;

    /** Constructor vacío que exige JAXB. */
    public MovimientoSoapSalida() {
    }

    public MovimientoSoapSalida(Long id, BigDecimal monto, LocalDate fecha, String descripcion,
                                TipoMovimiento tipo, Long categoriaId, String categoriaNombre) {
        this.id = id;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
    }

    public Long getId() {
        return id;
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

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }
}
