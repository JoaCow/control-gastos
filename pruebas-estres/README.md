# Prueba de estrés del servicio SOAP

Satura la base con **2 000, 5 000, 10 000, 20 000, 50 000 y 100 000 movimientos** enviados por el
servicio SOAP (`registrarMovimientos`) y mide cuánto aguanta: tiempo de carga, registros por segundo,
latencia de cada lote, errores, si se perdió algún dato y cuánto tarda la búsqueda con la tabla llena.

Los niveles los decidió Joaquín (2026-12-09).

## Cómo ejecutarla

1. Crear una base vacía solo para la prueba (no uses `control_gastos`: quedarían 187 000 movimientos de prueba):

   ```bash
   createdb control_gastos_estres
   ```

2. Arrancar el backend contra esa base. En IntelliJ: *Run → Edit Configurations* →
   `ControlGastosApplication` → *Program arguments*:
   `--spring.datasource.url=jdbc:postgresql://localhost:5432/control_gastos_estres`. O desde la terminal:

   ```bash
   cd backend && JAVA_HOME=~/Library/Java/JavaVirtualMachines/temurin-25.0.5.1/Contents/Home ./mvnw spring-boot:run -Dspring-boot.run.arguments=--spring.datasource.url=jdbc:postgresql://localhost:5432/control_gastos_estres
   ```

3. Ejecutar la prueba (un solo archivo de Java, sin compilar ni librerías):

   ```bash
   cd pruebas-estres && java PruebaEstresSoap.java
   ```

Opciones (todas opcionales): `--api=http://localhost:8080/api/v1`, `--soap=http://localhost:8080/ws/movimientos`,
`--niveles=2000,5000,10000,20000,50000,100000`, `--lote=1000`, `--hilos=4`, `--salida=resultados`.

Para revisar la lógica del script sin servidor (cédulas, percentiles y datos generados):

```bash
java -ea PruebaEstresSoap.java --verificar
```

## Qué hace `PruebaEstresSoap.java`

Para cada nivel:

1. Crea una cuenta nueva con la API JSON (usuario `estres-<nivel>-<fecha>` y una cédula válida generada con el
   mismo algoritmo del backend) y dos categorías: «Comida» (gasto) y «Sueldo» (ingreso).
2. Genera los movimientos (montos de 1,00 a 99,99, fechas del último año, 1 de cada 10 es ingreso) y los envía
   por SOAP en lotes de 1000 con **4 hilos a la vez** (como 4 clientes enviando en paralelo).
3. **Verifica la integridad:** pide `buscarMovimientos` y comprueba que la base cuente exactamente los movimientos enviados.
4. Mide la búsqueda con la tabla ya saturada: sin filtro y con filtro de texto (`carga 1`), 5 veces cada una
   (más una de calentamiento que no cuenta), ordenando por monto y con páginas de 50.

Los datos **se acumulan**: el nivel de 100 000 se mide con la tabla en 187 000 filas, como pasaría con el uso real.
El resultado sale en pantalla y en un CSV en `resultados/` (se abre en Excel para hacer gráficos).

Organización del código (una clase por responsabilidad, en un solo archivo para poder ejecutarlo con `java`):
`Configuracion` (opciones), `GeneradorDatos`, `ClienteControlGastos` (HTTP con el `HttpClient` del JDK, como el
`ClienteSoap` de la S29), `EjecutorNivel` (hilos y mediciones), `Estadisticas` (promedio y percentiles) y `Reporte`.

## Resultados (2026-12-09)

Equipo: MacBook Air M3 (8 núcleos, 16 GB), backend y PostgreSQL 18.7 en la misma máquina, Java 25.
CSV: [`resultados/estres-soap_2026-12-09_1114_4hilos.csv`](resultados/estres-soap_2026-12-09_1114_4hilos.csv).

| Nivel | Lotes | Tiempo de carga | Registros/s | Lote promedio | Lote p95 | Lote máx. | Fallos | Íntegro | Búsqueda | Búsqueda con texto |
|---:|---:|---:|---:|---:|---:|---:|---:|:---:|---:|---:|
| 2 000 | 2 | 0,29 s | 6 803 | 292 ms | 292 ms | 292 ms | 0 | sí | 6,2 ms | 12,8 ms |
| 5 000 | 5 | 0,25 s | 20 080 | 157 ms | 180 ms | 180 ms | 0 | sí | 6,8 ms | 20,2 ms |
| 10 000 | 10 | 0,37 s | 26 810 | 129 ms | 147 ms | 147 ms | 0 | sí | 9,4 ms | 38,6 ms |
| 20 000 | 20 | 0,35 s | 57 971 | 68 ms | 100 ms | 101 ms | 0 | sí | 10,4 ms | 66,8 ms |
| 50 000 | 50 | 0,71 s | 70 522 | 54 ms | 70 ms | 71 ms | 0 | sí | 20,0 ms | 181,0 ms |
| 100 000 | 100 | 1,35 s | 74 294 | 53 ms | 69 ms | 84 ms | 0 | sí | 39,2 ms | 370,2 ms |

- **p95:** el tiempo que no supera el 95 % de los lotes (se fija en los casos lentos, no solo en el promedio).
- Base al final: 187 000 movimientos, 18 MB, 0 duplicados. Servidor Java: 445 MB de memoria. Sin errores en el log.
- El servidor midió lo mismo desde adentro (`RegistroTiempos`): 265 peticiones SOAP, mediana 48,8 ms, p95 176,8 ms.

### Qué muestran

1. **La carga no se satura en estos niveles.** Los 187 000 movimientos entraron sin un solo error ni dato perdido,
   y cada lote de 1000 tarda lo mismo (~50 ms) con 0 o con 187 000 filas en la tabla.
2. **Los primeros niveles son más lentos por el "calentamiento" de Java**, no por la carga: la JVM compila
   el código más usado mientras trabaja (JIT), así que los primeros lotes tardan ~290 ms y después bajan a ~50 ms.
   Por eso los registros por segundo suben con el nivel.
3. **Lo que sí se degrada es la búsqueda**, y crece en proporción al tamaño de la tabla: sin filtro pasa de
   6 a 39 ms (×6) y con texto de 13 a 370 ms (×29). Con `EXPLAIN ANALYZE` se ve la causa: PostgreSQL hace un
   **Seq Scan** (recorre las 187 000 filas) porque `movimientos` no tiene índice en `usuario_id`; además descarta
   87 000 filas de otros usuarios. La búsqueda con texto es la más lenta porque aplica `translate()` (quitar tildes)
   a cada fila, y la API hace dos consultas: la página y el `COUNT(*)` del total.

### Recomendaciones (Recomendación de Claude, no decidida)

- Agregar un índice `(usuario_id, fecha)` a `movimientos` y repetir la prueba para comparar antes y después.
- Para la búsqueda con texto en tablas grandes: un índice de texto (`pg_trgm`) o guardar la descripción ya sin tildes.
- Las inserciones no se agrupan en *batch* (cada movimiento es un `INSERT`) porque el id lo genera la base
  (`IDENTITY`); con estos números no hace falta cambiarlo.

### Límites de la prueba

- Una sola ejecución (los tiempos de un nivel pueden variar algunos milisegundos de una corrida a otra).
- Cliente, servidor y base en la misma Mac: no mide la red. En un servidor real las cifras serán otras.
- Mide volumen de datos con 4 clientes a la vez, no cuántos usuarios simultáneos aguanta (eso sería subir `--hilos`).

**Decisiones (Recomendación de Claude, no decidida):** 4 hilos, lotes de 1000 (el máximo del servicio), una
cuenta nueva por nivel, datos acumulados entre niveles y una base aparte (`control_gastos_estres`).
