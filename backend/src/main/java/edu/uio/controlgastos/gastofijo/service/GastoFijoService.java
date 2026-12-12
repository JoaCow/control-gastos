package edu.uio.controlgastos.gastofijo.service;

import edu.uio.controlgastos.gastofijo.dto.GastoFijoRequest;
import edu.uio.controlgastos.gastofijo.dto.GastoFijoResponse;
import edu.uio.controlgastos.gastofijo.dto.ResumenGastosFijosResponse;
import java.util.List;

/**
 * Casos de uso de los gastos fijos de un usuario. El servlet depende de esta
 * interfaz y no de la implementación (principio de inversión de dependencias).
 */
public interface GastoFijoService {

    List<GastoFijoResponse> listar(Long usuarioId);

    GastoFijoResponse obtener(Long usuarioId, Long id);

    GastoFijoResponse crear(Long usuarioId, GastoFijoRequest request);

    /** Total anual y mensual de los gastos fijos y cuáles hay que pagar pronto. */
    ResumenGastosFijosResponse resumen(Long usuarioId);
}
