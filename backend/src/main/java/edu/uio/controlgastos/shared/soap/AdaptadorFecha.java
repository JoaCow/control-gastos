package edu.uio.controlgastos.shared.soap;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import java.time.LocalDate;

/**
 * JAXB (la librería que convierte objetos Java a XML y viceversa) no conoce {@link LocalDate}.
 * Este adaptador la escribe y la lee como texto {@code AAAA-MM-DD}, igual que la API JSON.
 * Se usa con {@code @XmlJavaTypeAdapter(AdaptadorFecha.class)}.
 */
public class AdaptadorFecha extends XmlAdapter<String, LocalDate> {

    @Override
    public LocalDate unmarshal(String texto) {
        return texto == null || texto.isBlank() ? null : LocalDate.parse(texto.strip());
    }

    @Override
    public String marshal(LocalDate fecha) {
        return fecha == null ? null : fecha.toString();
    }
}
