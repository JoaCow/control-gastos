# Control de Gastos

Proyecto personal de **Lenguaje de Programación 2** (ITQ, Desarrollo de Software, PAO II 2026).
Aplicación web para llevar la cuenta de **ingresos y gastos personales**, con un servicio SOAP que recibe datos de un
sistema externo (un banco simulado).

```mermaid
flowchart LR
    F["Frontend React<br/>:5173"] -- "JSON + Bearer<br/>/api/v1" --> B["Backend Spring Boot<br/>Servlets :8080"]
    S["Simulador Banco Andino<br/>:5174"] -- "SOAP (XML)<br/>/ws/movimientos" --> B
    B -- "JPA y JDBC" --> P[("PostgreSQL<br/>control_gastos")]
```

| Quién llama | Cómo | Para qué |
|---|---|---|
| Frontend (usuarios) | **Servlets** (`HttpServlet` con JSON) en `/api/v1`, con token Bearer | CRUD de categorías, movimientos y gastos fijos, búsqueda y resumen |
| Simulador del banco | **SOAP** (JAX-WS): WSDL en `/ws/movimientos?wsdl` | Consultar un movimiento por su código y registrar consumos de tarjeta |

Las dos entradas llaman al **mismo `MovimientoService`**, así que las reglas no se duplican.

## Estructura

```text
├── backend/          Java 25 + Spring Boot 4 + Servlets + JAX-WS (Metro) + PostgreSQL (ver backend/README.md)
├── frontend/         React 19 + Vite 8 + TypeScript (ver frontend/README.md)
├── simulador-banco/  Pantalla del sistema externo: una página HTML que consume el SOAP
├── bd/bd.sql         Tablas, restricciones, índice y semilla
├── docs/             Modelo entidad-relación
├── postman/          Colección con las peticiones JSON y SOAP
├── pruebas-estres/   Prueba de estrés del SOAP (2 000 a 100 000 movimientos) y sus resultados
└── IA.md             Declaración de uso de inteligencia artificial
```

## Cómo levantarlo

Requisitos: JDK 25, PostgreSQL 18, Node.js y pnpm.

### 1. Base de datos

```bash
createdb control_gastos
```

```bash
psql -d control_gastos -v ON_ERROR_STOP=1 -f bd/bd.sql
```

La conexión se configura con variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; ver
`backend/.env.example`). Sin ellas usa `localhost:5432/control_gastos` con tu usuario del sistema y sin clave.
Las cuentas de la semilla tienen contraseñas aleatorias que no se guardaron: para entrar, **crea tu cuenta** en el frontend.

### 2. Backend (puerto 8080)

```bash
cd backend && ./mvnw spring-boot:run
```

O en IntelliJ: `ControlGastosApplication` → ▶. Necesita `JAVA_HOME` apuntando a un JDK 25.

### 3. Frontend (puerto 5173)

```bash
cd frontend && pnpm install && pnpm dev
```

### 4. Simulador del sistema externo (puerto 5174)

```bash
jwebserver -p 5174 -d "$PWD/simulador-banco"
```

`jwebserver` viene con el JDK. Abre <http://localhost:5174>, vincula tu cuenta, registra un consumo y búscalo en el
frontend: aparece con `origen = SOAP` en la base. Si el backend está en otro puerto: `http://localhost:5174/?backend=http://localhost:8081`.

### Pruebas

```bash
cd backend && ./mvnw test
```

Postman: **Import** → `postman/Control-Gastos.postman_collection.json` y ejecutar la colección completa.

## Validación en tres barreras

1. **Frontend:** revisa la cédula y el monto antes de enviar, y muestra debajo de cada campo los errores que devuelve el back.
2. **Backend:** Bean Validation en los DTO (`@NotBlank`, `@Positive`, `@Digits`, `@PastOrPresent`…), con 400 y errores por
   campo. Lo que llega por SOAP pasa por **las mismas** reglas y, si falla, responde un SOAP Fault.
3. **Base de datos:** `UNIQUE`, `CHECK` y `FOREIGN KEY` como última barrera. Si se violan, el back responde **409**
   (o un SOAP Fault con estado 409).

## Códigos HTTP

`201` + `Location` al crear · `204` al eliminar · `400` datos inválidos · `401` sin sesión · `404` no existe ·
`409` duplicado o regla violada.

## Seguridad

- Contraseñas cifradas con PBKDF2 (600 000 iteraciones); de los tokens solo se guarda su hash SHA-256.
- Ninguna credencial en el código: la conexión sale de variables de entorno y `.env` está en `.gitignore`.
- CORS solo para el frontend (5173) y el simulador (5174).
- Cada usuario ve solo sus datos: pedir un movimiento ajeno responde 404.

## Conclusión

> **Pendiente de escribir por Joaquín:** qué aprendí al llevar el tema a un CRUD completo con validación y una
> integración SOAP con un sistema externo, qué me costó más y qué haría distinto.
