package edu.uio.controlgastos.shared.config;

import com.sun.xml.ws.api.BindingID;
import com.sun.xml.ws.api.server.InstanceResolver;
import com.sun.xml.ws.api.server.WSEndpoint;
import com.sun.xml.ws.binding.BindingImpl;
import com.sun.xml.ws.transport.http.HttpAdapter;
import com.sun.xml.ws.transport.http.servlet.ServletAdapterList;
import com.sun.xml.ws.transport.http.servlet.WSServlet;
import com.sun.xml.ws.transport.http.servlet.WSServletDelegate;
import edu.uio.controlgastos.shared.soap.EndpointSoap;
import java.util.List;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.xml.sax.EntityResolver;

/**
 * Publica los servicios SOAP (JAX-WS con Metro) dentro del Tomcat de Spring Boot.
 *
 * <p>En la S25 esto lo hacían {@code web.xml} (el listener y el {@code WSServlet}) y
 * {@code sun-jaxws.xml} (la lista de endpoints). Spring Boot no usa esos archivos, así que aquí:
 * <ol>
 *   <li>{@link #publicadorSoap} crea cada endpoint con la instancia que armó Spring (con su
 *       servicio ya inyectado) y deja la lista en el {@code ServletContext}, donde la busca el
 *       {@code WSServlet}. Es lo mismo que hace {@code WSServletContextListener}.</li>
 *   <li>{@link #servletSoap} registra el {@code WSServlet} de Metro en {@value #RUTAS_SOAP}.</li>
 * </ol>
 */
@Configuration
public class SoapConfig {

    static final String RUTAS_SOAP = "/ws/*";

    static {
        // Sin esto Metro agrega la traza de Java (stack trace) a las fallas que no controlamos,
        // y el cliente vería detalles internos del servidor.
        System.setProperty("com.sun.xml.ws.fault.SOAPFaultBuilder.disableCaptureStackTrace", "true");
    }

    @Bean
    public ServletContextInitializer publicadorSoap(List<EndpointSoap> endpoints) {
        return contextoServlet -> {
            // GET /ws/movimientos sin ?wsdl mostraría una página con el nombre de las clases internas.
            HttpAdapter.setPublishStatus(false);
            ServletAdapterList adaptadores = new ServletAdapterList(contextoServlet);
            for (EndpointSoap endpoint : endpoints) {
                adaptadores.createAdapter(endpoint.nombre(), endpoint.ruta(), crear(endpoint.implementacion()));
            }
            contextoServlet.setAttribute(WSServlet.JAXWS_RI_RUNTIME_INFO, new WSServletDelegate(adaptadores, contextoServlet));
        };
    }

    @Bean
    public ServletRegistrationBean<WSServlet> servletSoap() {
        ServletRegistrationBean<WSServlet> registro = new ServletRegistrationBean<>(new WSServlet(), RUTAS_SOAP);
        registro.setName("soapServlet");
        return registro;
    }

    /** Un endpoint SOAP 1.1 sobre HTTP que siempre usa la misma instancia (singleton). */
    private static <T> WSEndpoint<T> crear(T implementacion) {
        @SuppressWarnings("unchecked")
        Class<T> clase = (Class<T>) implementacion.getClass();
        return WSEndpoint.create(
                clase,
                true,
                InstanceResolver.createSingleton(implementacion).createInvoker(),
                null,
                null,
                null,
                BindingImpl.create(BindingID.SOAP11_HTTP),
                null,
                null,
                (EntityResolver) null,
                false);
    }
}
