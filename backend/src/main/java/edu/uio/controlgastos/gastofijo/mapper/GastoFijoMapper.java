package edu.uio.controlgastos.gastofijo.mapper;

import edu.uio.controlgastos.gastofijo.dto.GastoFijoRequest;
import edu.uio.controlgastos.gastofijo.dto.GastoFijoResponse;
import edu.uio.controlgastos.gastofijo.dto.ResumenGastosFijosResponse;
import edu.uio.controlgastos.gastofijo.model.GastoFijo;
import edu.uio.controlgastos.gastofijo.model.ResumenGastosFijos;
import edu.uio.controlgastos.shared.util.Textos;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/** Convierte entre el JavaBean {@link GastoFijo} y sus DTO. No contiene reglas de negocio. */
@Component
public class GastoFijoMapper {

    /**
     * Arma el JavaBean con los setters. El monto se guarda siempre con
     * {@value GastoFijo#DECIMALES_MONTO} decimales (250 → 250.00); el DTO ya garantiza que no trae más.
     */
    public GastoFijo aModelo(GastoFijoRequest request, Long usuarioId) {
        GastoFijo gastoFijo = new GastoFijo();
        gastoFijo.setUsuarioId(usuarioId);
        gastoFijo.setNombre(Textos.limpiar(request.nombre()));
        gastoFijo.setMonto(request.monto().setScale(GastoFijo.DECIMALES_MONTO, RoundingMode.UNNECESSARY));
        gastoFijo.setFrecuencia(request.frecuencia());
        gastoFijo.setMedioPago(request.medioPago());
        gastoFijo.setProximoPago(request.proximoPago());
        return gastoFijo;
    }

    public GastoFijoResponse aRespuesta(GastoFijo gastoFijo) {
        return new GastoFijoResponse(
                gastoFijo.getId(),
                gastoFijo.getNombre(),
                gastoFijo.getMonto(),
                gastoFijo.getFrecuencia(),
                gastoFijo.getMedioPago(),
                gastoFijo.getProximoPago());
    }

    public ResumenGastosFijosResponse aRespuesta(ResumenGastosFijos resumen) {
        return new ResumenGastosFijosResponse(
                resumen.totalAnual(),
                resumen.totalMensual(),
                ResumenGastosFijos.DIAS_AVISO,
                resumen.porPagar().stream().map(this::aRespuesta).toList());
    }
}
