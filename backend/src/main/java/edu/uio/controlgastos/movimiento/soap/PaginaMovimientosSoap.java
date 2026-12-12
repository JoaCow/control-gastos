package edu.uio.controlgastos.movimiento.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/** Una página de la búsqueda, con los mismos datos que {@code Pagina<T>} en la API JSON. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "paginaMovimientos",
        propOrder = {"movimientos", "pagina", "tamano", "totalElementos", "totalPaginas"})
public class PaginaMovimientosSoap {

    /** Cada elemento sale como {@code <movimiento>…</movimiento>}. */
    @XmlElement(name = "movimiento")
    private List<MovimientoSoapSalida> movimientos = new ArrayList<>();

    private int pagina;
    private int tamano;
    private long totalElementos;
    private int totalPaginas;

    /** Constructor vacío que exige JAXB. */
    public PaginaMovimientosSoap() {
    }

    public PaginaMovimientosSoap(List<MovimientoSoapSalida> movimientos, int pagina, int tamano,
                                 long totalElementos, int totalPaginas) {
        this.movimientos = new ArrayList<>(movimientos);
        this.pagina = pagina;
        this.tamano = tamano;
        this.totalElementos = totalElementos;
        this.totalPaginas = totalPaginas;
    }

    public List<MovimientoSoapSalida> getMovimientos() {
        return List.copyOf(movimientos);
    }

    public int getPagina() {
        return pagina;
    }

    public int getTamano() {
        return tamano;
    }

    public long getTotalElementos() {
        return totalElementos;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }
}
