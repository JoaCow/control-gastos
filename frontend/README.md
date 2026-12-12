# Control de Gastos · Frontend

Interfaz web sencilla para la API del backend: registrar ingresos y gastos, ver los totales
y administrar las categorías.

Stack: **React 19 · Vite 8 · TypeScript**, sin librerías extra (ni router ni componentes de UI).

## Ejecutar

El backend debe estar encendido en `http://localhost:8080` (ver `../backend/README.md`).

```bash
pnpm install
```

```bash
pnpm dev
```

Abre `http://localhost:5173`. En desarrollo, Vite reenvía las peticiones de `/api` al backend
(ver `vite.config.ts`), así que no hace falta configurar nada más. Si el backend corre en otro
puerto: `BACKEND_URL=http://localhost:8081 pnpm dev`.

Otros comandos:

```bash
pnpm build
```

```bash
pnpm lint
```

Si la API está en otra dirección (por ejemplo, al publicar la app), define `VITE_API_URL`
en un archivo `.env.local`, por ejemplo `VITE_API_URL=https://mi-servidor.com/api/v1`.

## Pantallas

- **Acceso**
  - Pestañas «Iniciar sesión» y «Crear cuenta». La sesión queda guardada en el navegador
    (`localStorage`) y dura 7 días; al recargar se comprueba con el servidor que siga vigente.
  - «Crear cuenta» pide la **cédula**: el campo solo acepta números (si se pega `171-003-4065` quita
    los guiones) y antes de enviar se revisa con `autenticacion/cedula.ts` (10 números, provincia,
    tercer dígito y dígito verificador). Si está mal, el motivo aparece debajo del campo sin llamar
    a la API; el backend la vuelve a revisar igual.
  - Si el servidor rechaza el token (sesión vencida o cerrada), la app vuelve sola a esta pantalla
    con el aviso «Tu sesión terminó».
  - Arriba a la derecha se ve «Hola, {nombre}» y el botón **Salir**.
  - Cada usuario ve solo sus categorías y movimientos.
- **Movimientos**
  - Selector de mes (‹ Noviembre de 2026 ›, con botón «Hoy» si estás en otro mes).
  - Totales del mes: ingresos, gastos y balance (azul si es positivo, rojo si es negativo).
  - Lista agrupada por día, con filtros Todos / Gastos / Ingresos y un buscador que no distingue
    mayúsculas ni tildes.
  - «¿En qué se fue el dinero?»: barras con el gasto de cada categoría en el mes.
  - **+ Nuevo movimiento** abre una ventana: primero se elige Gasto o Ingreso (la lista de categorías
    se filtra según eso), el monto acepta coma o punto (`3,50`) y Enter guarda.
  - Tocar un movimiento abre la misma ventana para editarlo o eliminarlo (con confirmación).
- **Gastos fijos** (arriendo, internet, gimnasio…)
  - Tres tarjetas: cuánto suman al mes (promedio), al año y lo que hay que pagar en los próximos 7 días.
  - «Tus gastos fijos»: la lista completa con frecuencia, medio de pago y fecha del próximo pago.
  - «Por pagar pronto»: los que vencen en 7 días o menos, con una etiqueta «Hoy», «Mañana», «En 3 días»
    o «Atrasado 2 días» (en rojo si faltan 2 días o menos).
  - **+ Nuevo gasto fijo** abre una ventana con nombre, monto, frecuencia, próximo pago y medio de pago.
    Por ahora no se pueden editar ni eliminar porque la API solo tiene GET y POST (como en la S22).
- **Categorías**
  - Dos columnas: gastos e ingresos. Tocar una categoría abre la ventana para editarla o eliminarla.

Al guardar o eliminar aparece una notificación abajo («Gasto registrado: $3,50»). Los errores de la API
(«Ya existe una categoría llamada 'Comida'», «No se puede eliminar 'Comida' porque tiene movimientos
registrados»…) se muestran dentro de la ventana, arriba del formulario y debajo de cada campo.
Las ventanas se cierran con Escape, con la × o tocando fuera.

## Organización

Igual que el backend, el código se agrupa por módulo:

```text
src/
├── main.tsx, App.tsx, App.css, index.css   Arranque, pestañas y estilos
├── autenticacion/             tipos, API, almacén de la sesión, ProveedorSesion, PantallaAcceso y cedula.ts
├── shared/
│   ├── api/clienteHttp.ts     fetch a la API, token en cada petición y errores (ApiError)
│   ├── hooks/                 useLista (cargar y recargar) y useGuardado (guardar y recordar errores)
│   ├── components/            Dialogo, AccionesFormulario, Campo, Aviso y SelectorMes
│   ├── notificaciones/        Mensajes breves de confirmación (contexto de React)
│   ├── formato.ts             montos en USD (mostrar y leer "3,50")
│   ├── validacionCampos.ts    revisiones antes de enviar (monto) con el mismo formato de error que la API
│   └── fechas.ts              meses y días en español, sin errores de zona horaria
├── categorias/                tipos, API, SelectorTipo, formulario y pantalla
├── movimientos/               tipos, API, cálculos, filtros, lista, gráfico, formulario y pantalla
└── gastosFijos/               tipos, API, plazos («Hoy», «En 3 días»), formulario y pantalla
```

- Los archivos `*Api.ts` solo hablan con el backend; los componentes no llaman a `fetch` directamente.
- `calcularResumen.ts` (porcentaje de cada barra) y `filtrarMovimientos.ts` (agrupar la página por
  día) son lógica pura de presentación, sin React.
- Los tipos de `*Types.ts` copian los DTO del backend (`CategoriaResponse`, `MovimientoRequest`...).
- **El backend filtra, ordena, pagina y suma** (S15). El front solo arma los parámetros
  (`q`, `tipo`, `desde`, `hasta`, `orden`, `pagina`, `tamano`) con `useConsulta`, que vuelve a pedir
  los datos cuando cambian, y muestra la página que llega con «Página 2 de 5 · 47 movimientos».
- El buscador espera 350 ms después de la última tecla (`useValorDiferido`) para no hacer una
  petición por letra. Cambiar cualquier filtro vuelve a la página 1.
- Los totales y las barras de «¿En qué se fue el dinero?» vienen de `GET /movimientos/resumen`.
