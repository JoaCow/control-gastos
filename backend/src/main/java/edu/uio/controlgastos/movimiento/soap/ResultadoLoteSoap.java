package edu.uio.controlgastos.movimiento.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta de un lote: cuántos movimientos se guardaron y sus ids, en el orden en que llegaron.
 * No devuelve cada movimiento completo para que la respuesta de una carga masiva sea liviana.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "resultadoLote", propOrder = {"registrados", "ids"})
public class ResultadoLoteSoap {

    private int registrados;

    /** Cada id sale como {@code <id>15</id>}. */
    @XmlElement(name = "id")
    private List<Long> ids = new ArrayList<>();

    /** Constructor vacío que exige JAXB. */
    public ResultadoLoteSoap() {
    }

    public ResultadoLoteSoap(List<Long> ids) {
        this.ids = new ArrayList<>(ids);
        this.registrados = ids.size();
    }

    public int getRegistrados() {
        return registrados;
    }

    public List<Long> getIds() {
        return List.copyOf(ids);
    }
}
