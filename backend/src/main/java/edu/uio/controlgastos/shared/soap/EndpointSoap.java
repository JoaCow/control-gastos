package edu.uio.controlgastos.shared.soap;

/**
 * Un servicio SOAP para publicar: cada módulo declara uno como {@code @Bean} y {@code SoapConfig}
 * los publica todos (lo que en la S25 hacía el archivo {@code sun-jaxws.xml}).
 *
 * @param nombre         nombre interno del endpoint (para los logs de Metro)
 * @param ruta           URL donde atiende, por ejemplo {@code /ws/movimientos}; el WSDL queda en {@code ruta?wsdl}
 * @param implementacion la instancia de la clase anotada con {@code @WebService}
 */
public record EndpointSoap(String nombre, String ruta, Object implementacion) {
}
