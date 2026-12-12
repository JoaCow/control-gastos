import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prueba de estrés del servicio SOAP de movimientos: satura la base con 2 000, 5 000, 10 000, 20 000,
 * 50 000 y 100 000 movimientos y mide cuánto tarda cada nivel.
 *
 * <p>Para cada nivel:
 * <ol>
 *   <li>Crea una cuenta nueva (con una cédula válida) y dos categorías, con la API JSON.</li>
 *   <li>Envía los movimientos por SOAP en lotes de 1 000 ({@code registrarMovimientos}), con varios
 *       hilos a la vez, y mide cada lote.</li>
 *   <li>Comprueba que no se perdió nada: {@code buscarMovimientos} debe contar exactamente los enviados.</li>
 *   <li>Mide la búsqueda con la tabla ya saturada (con y sin filtro de texto).</li>
 * </ol>
 * Los datos se acumulan entre niveles (la tabla termina con 187 000 filas), como pasaría en uso real.
 *
 * <p>Se ejecuta sin compilar (Java 11+ ejecuta un archivo .java directamente):
 * <pre>
 * java PruebaEstresSoap.java --api=http://localhost:8080/api/v1 --soap=http://localhost:8080/ws/movimientos
 * java -ea PruebaEstresSoap.java --verificar      (solo revisa el generador de cédulas y los percentiles)
 * </pre>
 * Opciones: {@code --niveles=2000,5000,...}, {@code --lote=1000}, {@code --hilos=4}, {@code --salida=resultados}.
 */
public class PruebaEstresSoap {

    static final List<Integer> NIVELES_POR_DEFECTO = List.of(2_000, 5_000, 10_000, 20_000, 50_000, 100_000);
    static final int LOTE_POR_DEFECTO = 1_000;
    static final int HILOS_POR_DEFECTO = 4;
    static final int REPETICIONES_BUSQUEDA = 5;
    static final int TAMANO_PAGINA_BUSQUEDA = 50;
    static final String CONTRASENA_PRUEBA = "clave-de-estres-123";

    public static void main(String[] args) throws Exception {
        if (Arrays.asList(args).contains("--verificar")) {
            AutoPrueba.ejecutar();
            return;
        }
        Configuracion configuracion = Configuracion.desde(args);
        ClienteControlGastos cliente = new ClienteControlGastos(configuracion.api(), configuracion.soap());
        String ejecucion = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());

        Reporte.imprimirInicio(configuracion);
        List<ResultadoNivel> resultados = new ArrayList<>();
        for (int i = 0; i < configuracion.niveles().size(); i++) {
            int nivel = configuracion.niveles().get(i);
            CuentaPrueba cuenta = cliente.prepararCuenta("estres-%d-%s".formatted(nivel, ejecucion),
                    GeneradorDatos.cedulaValida(Long.parseLong(ejecucion.substring(8)) * 10 + i));
            ResultadoNivel resultado = new EjecutorNivel(cliente, configuracion).ejecutar(nivel, cuenta);
            resultados.add(resultado);
            Reporte.imprimirNivel(resultado);
        }
        Path archivo = Reporte.guardar(configuracion, resultados);
        System.out.println("\nResultados guardados en " + archivo.toAbsolutePath());
    }

    // ---------------------------------------------------------------- datos

    /** Opciones de la línea de comandos. */
    record Configuracion(URI api, URI soap, List<Integer> niveles, int tamanoLote, int hilos, Path salida) {

        static Configuracion desde(String[] args) {
            String api = "http://localhost:8080/api/v1";
            String soap = "http://localhost:8080/ws/movimientos";
            List<Integer> niveles = NIVELES_POR_DEFECTO;
            int lote = LOTE_POR_DEFECTO;
            int hilos = HILOS_POR_DEFECTO;
            String salida = "resultados";
            for (String argumento : args) {
                String[] partes = argumento.split("=", 2);
                if (partes.length != 2) {
                    throw new IllegalArgumentException("Opción no reconocida: " + argumento + " (usa --nombre=valor)");
                }
                switch (partes[0]) {
                    case "--api" -> api = partes[1];
                    case "--soap" -> soap = partes[1];
                    case "--niveles" -> niveles = Arrays.stream(partes[1].split(",")).map(String::strip).map(Integer::valueOf).toList();
                    case "--lote" -> lote = Integer.parseInt(partes[1]);
                    case "--hilos" -> hilos = Integer.parseInt(partes[1]);
                    case "--salida" -> salida = partes[1];
                    default -> throw new IllegalArgumentException("Opción no reconocida: " + partes[0]);
                }
            }
            if (lote < 1 || hilos < 1 || niveles.stream().anyMatch(n -> n < 1)) {
                throw new IllegalArgumentException("Los niveles, el lote y los hilos deben ser mayores que cero");
            }
            return new Configuracion(URI.create(api), URI.create(soap), niveles, lote, hilos, Path.of(salida));
        }
    }

    /** La cuenta con la que se carga un nivel. */
    record CuentaPrueba(String usuario, String token, long categoriaGastoId, long categoriaIngresoId) {
    }

    /** Un movimiento a enviar. */
    record Movimiento(BigDecimal monto, LocalDate fecha, String descripcion, long categoriaId) {
    }

    /** Lo que pasó con un lote: cuántos se guardaron, cuánto tardó y el error si falló. */
    record ResultadoLote(int registrados, long milisegundos, String error) {

        boolean fallo() {
            return error != null;
        }
    }

    /** Lo que devuelve una búsqueda: cuántos movimientos cumplen el filtro y cuánto tardó. */
    record ResultadoBusqueda(long totalElementos, long milisegundos) {
    }

    /** Promedio y percentiles de una lista de tiempos en milisegundos. */
    record Estadisticas(double promedio, long p50, long p95, long maximo) {

        static Estadisticas de(List<Long> tiempos) {
            if (tiempos.isEmpty()) {
                return new Estadisticas(0, 0, 0, 0);
            }
            List<Long> ordenados = new ArrayList<>(tiempos);
            Collections.sort(ordenados);
            double promedio = ordenados.stream().mapToLong(Long::longValue).average().orElse(0);
            return new Estadisticas(promedio, percentil(ordenados, 50), percentil(ordenados, 95), ordenados.getLast());
        }

        /** Percentil por "rango más cercano": el p95 es el tiempo que el 95 % de los lotes no supera. */
        static long percentil(List<Long> ordenados, int porcentaje) {
            int posicion = (int) Math.ceil(porcentaje / 100.0 * ordenados.size()) - 1;
            return ordenados.get(Math.max(posicion, 0));
        }
    }

    /** Resultado completo de un nivel de carga. */
    record ResultadoNivel(
            int nivel,
            int lotes,
            int hilos,
            long milisegundosCarga,
            int registrados,
            int lotesFallidos,
            String primerError,
            Estadisticas latenciaLote,
            long totalEnLaBase,
            double busquedaMs,
            double busquedaTextoMs) {

        double registrosPorSegundo() {
            return milisegundosCarga == 0 ? 0 : registrados * 1000.0 / milisegundosCarga;
        }

        boolean integro() {
            return lotesFallidos == 0 && registrados == nivel && totalEnLaBase == nivel;
        }
    }

    // ---------------------------------------------------------------- generación de datos

    static final class GeneradorDatos {

        private static final String PROVINCIA_PICHINCHA = "17";
        private static final int DIGITOS_SECUENCIA = 6;
        private static final int DIAS_ATRAS = 365;
        private static final int CENTAVOS_MINIMOS = 100;
        private static final int RANGO_CENTAVOS = 9_900;

        private GeneradorDatos() {
        }

        /**
         * Cédula ecuatoriana válida: provincia 17, tercer dígito 0, seis dígitos de la semilla y el
         * dígito verificador (coeficientes 2,1,2,1…; si el producto pasa de 9 se le resta 9).
         */
        static String cedulaValida(long semilla) {
            String base = PROVINCIA_PICHINCHA + "0"
                    + String.format("%0" + DIGITOS_SECUENCIA + "d", Math.floorMod(semilla, (long) Math.pow(10, DIGITOS_SECUENCIA)));
            int suma = 0;
            for (int i = 0; i < base.length(); i++) {
                int producto = (base.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
                suma += producto > 9 ? producto - 9 : producto;
            }
            return base + (10 - suma % 10) % 10;
        }

        /** Movimientos variados: montos de 1,00 a 99,99, fechas del último año y las dos categorías. */
        static List<Movimiento> movimientos(int desde, int cantidad, CuentaPrueba cuenta, LocalDate hoy) {
            List<Movimiento> movimientos = new ArrayList<>(cantidad);
            for (int i = desde; i < desde + cantidad; i++) {
                BigDecimal monto = BigDecimal.valueOf(CENTAVOS_MINIMOS + (i * 37L) % RANGO_CENTAVOS, 2);
                long categoria = i % 10 == 0 ? cuenta.categoriaIngresoId() : cuenta.categoriaGastoId();
                movimientos.add(new Movimiento(monto, hoy.minusDays(i % DIAS_ATRAS), "Carga " + (i + 1), categoria));
            }
            return movimientos;
        }
    }

    // ---------------------------------------------------------------- cliente HTTP

    /**
     * Habla con el backend: JSON para crear la cuenta y las categorías, SOAP para cargar y buscar.
     * Las respuestas se leen con expresiones regulares porque el JDK no trae un lector de JSON y solo
     * hace falta sacar uno o dos valores.
     */
    static final class ClienteControlGastos {

        private static final Duration ESPERA_MAXIMA = Duration.ofMinutes(2);
        private static final Pattern TOKEN = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
        private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
        private static final Pattern REGISTRADOS = Pattern.compile("<registrados>(\\d+)</registrados>");
        private static final Pattern TOTAL = Pattern.compile("<totalElementos>(\\d+)</totalElementos>");
        private static final Pattern FALLA = Pattern.compile("<faultstring>(.*?)</faultstring>", Pattern.DOTALL);
        private static final String SOBRE = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" \
                xmlns:mov="http://controlgastos.uio.edu/movimientos"><soapenv:Body>%s</soapenv:Body></soapenv:Envelope>""";

        private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        private final URI api;
        private final URI soap;

        ClienteControlGastos(URI api, URI soap) {
            this.api = api;
            this.soap = soap;
        }

        CuentaPrueba prepararCuenta(String usuario, String cedula) throws IOException, InterruptedException {
            String registro = """
                    {"nombre":"Prueba de estrés","cedula":"%s","usuario":"%s","contrasena":"%s"}"""
                    .formatted(cedula, usuario, CONTRASENA_PRUEBA);
            String token = extraer(TOKEN, postJson("/auth/registro", registro, null, 201), "token");
            long gasto = Long.parseLong(extraer(ID, postJson("/categorias",
                    "{\"nombre\":\"Comida\",\"tipo\":\"GASTO\"}", token, 201), "id"));
            long ingreso = Long.parseLong(extraer(ID, postJson("/categorias",
                    "{\"nombre\":\"Sueldo\",\"tipo\":\"INGRESO\"}", token, 201), "id"));
            return new CuentaPrueba(usuario, token, gasto, ingreso);
        }

        ResultadoLote registrarLote(String token, List<Movimiento> movimientos) {
            StringBuilder cuerpo = new StringBuilder("<mov:registrarMovimientos>");
            for (Movimiento m : movimientos) {
                // Las descripciones las genera esta clase ("Carga 15"), así que no hace falta escapar XML.
                cuerpo.append("<movimiento><monto>").append(m.monto().toPlainString())
                        .append("</monto><fecha>").append(m.fecha())
                        .append("</fecha><descripcion>").append(m.descripcion())
                        .append("</descripcion><categoriaId>").append(m.categoriaId())
                        .append("</categoriaId></movimiento>");
            }
            cuerpo.append("</mov:registrarMovimientos>");
            long inicio = System.nanoTime();
            try {
                HttpResponse<String> respuesta = postSoap(cuerpo.toString(), token);
                long ms = (System.nanoTime() - inicio) / 1_000_000;
                Matcher registrados = REGISTRADOS.matcher(respuesta.body());
                if (respuesta.statusCode() == 200 && registrados.find()) {
                    return new ResultadoLote(Integer.parseInt(registrados.group(1)), ms, null);
                }
                return new ResultadoLote(0, ms, "HTTP " + respuesta.statusCode() + ": " + falla(respuesta.body()));
            } catch (IOException e) {
                return new ResultadoLote(0, (System.nanoTime() - inicio) / 1_000_000, "Sin respuesta: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new ResultadoLote(0, 0, "Interrumpido");
            }
        }

        ResultadoBusqueda buscar(String token, String texto) throws IOException, InterruptedException {
            String filtro = texto == null ? "" : "<texto>" + texto + "</texto>";
            String cuerpo = "<mov:buscarMovimientos>%s<orden>monto</orden><pagina>0</pagina><tamano>%d</tamano></mov:buscarMovimientos>"
                    .formatted(filtro, TAMANO_PAGINA_BUSQUEDA);
            long inicio = System.nanoTime();
            HttpResponse<String> respuesta = postSoap(cuerpo, token);
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            if (respuesta.statusCode() != 200) {
                throw new IllegalStateException("La búsqueda falló: " + falla(respuesta.body()));
            }
            return new ResultadoBusqueda(Long.parseLong(extraer(TOTAL, respuesta.body(), "totalElementos")), ms);
        }

        private HttpResponse<String> postSoap(String operacion, String token) throws IOException, InterruptedException {
            HttpRequest peticion = HttpRequest.newBuilder(soap)
                    .timeout(ESPERA_MAXIMA)
                    .header("Content-Type", "text/xml; charset=utf-8")
                    .header("SOAPAction", "\"\"")
                    .header("Authorization", "Bearer " + token)
                    .POST(HttpRequest.BodyPublishers.ofString(SOBRE.formatted(operacion), StandardCharsets.UTF_8))
                    .build();
            return http.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        }

        private String postJson(String ruta, String json, String token, int esperado) throws IOException, InterruptedException {
            HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(api + ruta))
                    .timeout(ESPERA_MAXIMA)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
            if (token != null) {
                peticion.header("Authorization", "Bearer " + token);
            }
            HttpResponse<String> respuesta = http.send(peticion.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (respuesta.statusCode() != esperado) {
                throw new IllegalStateException("POST %s respondió %d: %s".formatted(ruta, respuesta.statusCode(), respuesta.body()));
            }
            return respuesta.body();
        }

        private static String extraer(Pattern patron, String texto, String nombre) {
            Matcher m = patron.matcher(texto);
            if (!m.find()) {
                throw new IllegalStateException("No se encontró '" + nombre + "' en la respuesta: " + texto);
            }
            return m.group(1);
        }

        private static String falla(String cuerpo) {
            Matcher m = FALLA.matcher(cuerpo);
            return m.find() ? m.group(1) : cuerpo.substring(0, Math.min(cuerpo.length(), 200));
        }
    }

    // ---------------------------------------------------------------- ejecución de un nivel

    /** Carga un nivel con varios hilos a la vez y después verifica y mide la búsqueda. */
    static final class EjecutorNivel {

        private final ClienteControlGastos cliente;
        private final Configuracion configuracion;

        EjecutorNivel(ClienteControlGastos cliente, Configuracion configuracion) {
            this.cliente = cliente;
            this.configuracion = configuracion;
        }

        ResultadoNivel ejecutar(int nivel, CuentaPrueba cuenta) throws Exception {
            LocalDate hoy = LocalDate.now();
            List<List<Movimiento>> lotes = new ArrayList<>();
            for (int desde = 0; desde < nivel; desde += configuracion.tamanoLote()) {
                lotes.add(GeneradorDatos.movimientos(desde, Math.min(configuracion.tamanoLote(), nivel - desde), cuenta, hoy));
            }

            List<ResultadoLote> resultados = new ArrayList<>();
            long inicio = System.nanoTime();
            try (ExecutorService hilos = Executors.newFixedThreadPool(configuracion.hilos())) {
                List<Future<ResultadoLote>> pendientes = new ArrayList<>();
                for (List<Movimiento> lote : lotes) {
                    pendientes.add(hilos.submit(() -> cliente.registrarLote(cuenta.token(), lote)));
                }
                for (Future<ResultadoLote> pendiente : pendientes) {
                    resultados.add(esperar(pendiente));
                }
            }
            long milisegundos = (System.nanoTime() - inicio) / 1_000_000;

            int registrados = resultados.stream().mapToInt(ResultadoLote::registrados).sum();
            List<ResultadoLote> fallidos = resultados.stream().filter(ResultadoLote::fallo).toList();
            long totalEnLaBase = cliente.buscar(cuenta.token(), null).totalElementos();
            return new ResultadoNivel(
                    nivel,
                    lotes.size(),
                    configuracion.hilos(),
                    milisegundos,
                    registrados,
                    fallidos.size(),
                    fallidos.isEmpty() ? null : fallidos.getFirst().error(),
                    Estadisticas.de(resultados.stream().filter(r -> !r.fallo()).map(ResultadoLote::milisegundos).toList()),
                    totalEnLaBase,
                    promedioBusqueda(cuenta, null),
                    promedioBusqueda(cuenta, "carga 1"));
        }

        /** Promedio de varias búsquedas iguales (la primera se descarta: calienta la caché). */
        private double promedioBusqueda(CuentaPrueba cuenta, String texto) throws IOException, InterruptedException {
            cliente.buscar(cuenta.token(), texto);
            long total = 0;
            for (int i = 0; i < REPETICIONES_BUSQUEDA; i++) {
                total += cliente.buscar(cuenta.token(), texto).milisegundos();
            }
            return (double) total / REPETICIONES_BUSQUEDA;
        }

        private static ResultadoLote esperar(Future<ResultadoLote> pendiente) throws InterruptedException {
            try {
                return pendiente.get();
            } catch (ExecutionException e) {
                return new ResultadoLote(0, 0, "Error en el hilo: " + e.getCause());
            }
        }
    }

    // ---------------------------------------------------------------- reporte

    static final class Reporte {

        private static final Locale ECUADOR = Locale.forLanguageTag("es-EC");
        private static final String ENCABEZADO_CSV =
                "nivel,lotes,hilos,segundos,registros_por_segundo,lote_promedio_ms,lote_p50_ms,lote_p95_ms,lote_max_ms,"
                        + "lotes_fallidos,total_en_base,integro,busqueda_ms,busqueda_texto_ms";

        private Reporte() {
        }

        static void imprimirInicio(Configuracion c) {
            System.out.printf("Prueba de estrés SOAP: niveles %s, lotes de %d, %d hilos%nServicio: %s%n%n",
                    c.niveles(), c.tamanoLote(), c.hilos(), c.soap());
            System.out.printf("%8s %6s %9s %10s %11s %9s %9s %8s %7s %11s %12s%n", "Nivel", "Lotes", "Segundos",
                    "Regs/seg", "Lote prom", "Lote p95", "Lote máx", "Fallos", "Íntegro", "Búsqueda", "Búsq. texto");
        }

        static void imprimirNivel(ResultadoNivel r) {
            System.out.printf(ECUADOR, "%8d %6d %9.2f %10.0f %9.0f ms %6d ms %6d ms %8d %7s %8.1f ms %9.1f ms%n",
                    r.nivel(), r.lotes(), r.milisegundosCarga() / 1000.0, r.registrosPorSegundo(), r.latenciaLote().promedio(),
                    r.latenciaLote().p95(), r.latenciaLote().maximo(), r.lotesFallidos(), r.integro() ? "sí" : "NO",
                    r.busquedaMs(), r.busquedaTextoMs());
            if (r.primerError() != null) {
                System.out.println("         Primer error: " + r.primerError());
            }
        }

        /** Guarda un CSV (para Excel o gráficos) con un nombre que incluye la fecha y la hora. */
        static Path guardar(Configuracion c, List<ResultadoNivel> resultados) throws IOException {
            Files.createDirectories(c.salida());
            String marca = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmm").format(LocalDateTime.now());
            Path archivo = c.salida().resolve("estres-soap_%s_%dhilos.csv".formatted(marca, c.hilos()));
            List<String> lineas = new ArrayList<>();
            lineas.add(ENCABEZADO_CSV);
            for (ResultadoNivel r : resultados) {
                lineas.add(String.format(Locale.ROOT, "%d,%d,%d,%.3f,%.1f,%.1f,%d,%d,%d,%d,%d,%s,%.1f,%.1f",
                        r.nivel(), r.lotes(), r.hilos(), r.milisegundosCarga() / 1000.0, r.registrosPorSegundo(),
                        r.latenciaLote().promedio(), r.latenciaLote().p50(), r.latenciaLote().p95(), r.latenciaLote().maximo(),
                        r.lotesFallidos(), r.totalEnLaBase(), r.integro(), r.busquedaMs(), r.busquedaTextoMs()));
            }
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
            return archivo;
        }
    }

    // ---------------------------------------------------------------- autoprueba

    /** Revisa la lógica propia del script sin servidor. Ejecutar con {@code java -ea … --verificar}. */
    static final class AutoPrueba {

        private AutoPrueba() {
        }

        static void ejecutar() {
            boolean asercionesActivas = false;
            assert asercionesActivas = true;
            if (!asercionesActivas) {
                throw new IllegalStateException("Ejecuta con -ea para activar las verificaciones");
            }
            // Calculada a mano: 1·2 + 7 + 0 + 0 + 0 + 3 + 4·2 + 0 + (6·2 = 12 → 3) = 23 → 30 − 23 = 7.
            assert GeneradorDatos.cedulaValida(3406).equals("1700034067") : GeneradorDatos.cedulaValida(3406);
            for (long semilla = 0; semilla < 2_000; semilla++) {
                String cedula = GeneradorDatos.cedulaValida(semilla);
                assert cedula.length() == 10 && cedula.startsWith("170") : cedula;
                assert digitoCorrecto(cedula) : cedula;
            }
            List<Long> tiempos = List.of(10L, 20L, 30L, 40L, 50L, 60L, 70L, 80L, 90L, 100L);
            Estadisticas e = Estadisticas.de(tiempos);
            assert e.p50() == 50 && e.p95() == 100 && e.maximo() == 100 && e.promedio() == 55.0 : e;
            assert Estadisticas.percentil(List.of(7L), 95) == 7;
            CuentaPrueba cuenta = new CuentaPrueba("x", "t", 1, 2);
            List<Movimiento> lote = GeneradorDatos.movimientos(0, 1_000, cuenta, LocalDate.of(2026, 12, 9));
            assert lote.size() == 1_000;
            assert lote.stream().allMatch(m -> m.monto().signum() > 0 && m.monto().scale() == 2 && !m.fecha().isAfter(LocalDate.of(2026, 12, 9)));
            assert lote.stream().filter(m -> m.categoriaId() == 2).count() == 100;
            System.out.println("Autoprueba correcta: cédulas, percentiles y generador de movimientos.");
        }

        /** Verificación independiente con el algoritmo de CedulaEcuatoriana del backend. */
        private static boolean digitoCorrecto(String cedula) {
            int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
            int suma = 0;
            for (int i = 0; i < 9; i++) {
                int valor = (cedula.charAt(i) - '0') * coeficientes[i];
                suma += valor >= 10 ? valor - 9 : valor;
            }
            return (10 - suma % 10) % 10 == cedula.charAt(9) - '0';
        }
    }
}
