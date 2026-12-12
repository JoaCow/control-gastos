package edu.uio.controlgastos.movimiento.soap;

import edu.uio.controlgastos.movimiento.dto.MovimientoRequest;
import edu.uio.controlgastos.movimiento.dto.MovimientoResponse;
import edu.uio.controlgastos.shared.response.Pagina;
import java.util.List;

/**
 * Convierte entre las clases del XML (JavaBeans de JAXB) y los DTO que ya usa el servicio.
 * Así el servicio de negocio es el mismo para JSON y para SOAP.
 */
final class MovimientoSoapMapper {

    private MovimientoSoapMapper() {
    }

    static MovimientoRequest aRequest(MovimientoSoapEntrada entrada) {
        return new MovimientoRequest(entrada.getMonto(), entrada.getFecha(), entrada.getDescripcion(), entrada.getCategoriaId());
    }

    static MovimientoSoapSalida aSalida(MovimientoResponse movimiento) {
        return new MovimientoSoapSalida(
                movimiento.id(),
                movimiento.monto(),
                movimiento.fecha(),
                movimiento.descripcion(),
                movimiento.tipo(),
                movimiento.categoriaId(),
                movimiento.categoriaNombre());
    }

    static PaginaMovimientosSoap aPagina(Pagina<MovimientoResponse> pagina) {
        return new PaginaMovimientosSoap(
                pagina.contenido().stream().map(MovimientoSoapMapper::aSalida).toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.totalElementos(),
                pagina.totalPaginas());
    }

    static ResultadoLoteSoap aResultadoLote(List<MovimientoResponse> creados) {
        return new ResultadoLoteSoap(creados.stream().map(MovimientoResponse::id).toList());
    }
}
