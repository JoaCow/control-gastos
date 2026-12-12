# Declaración de uso de inteligencia artificial

## 1. Herramientas y versión

| | |
|---|---|
| Herramienta | **Claude Code** (pestaña Code de la app de escritorio de Claude, de Anthropic) |
| Modelo | Claude Opus (la última sesión, de diciembre de 2026, con **Claude Opus 5.5**, `claude-opus-5-5`) |
| Período | Del 17 de noviembre al 12 de diciembre de 2026 |

## 2. Para qué la usé

- Generar el backend (Servlets, servicios, repositorios, DTO, validación y manejo de errores) y el frontend en React.
- Explicarme las diapositivas de clase (S14, S15, S22, S25) y aplicarlas al proyecto.
- El servicio SOAP de movimientos, la prueba de estrés, el `bd.sql`, el simulador del banco y la documentación.
- Redactar el borrador de esta sección 6 y de la conclusión del README a partir de lo que hice y decidí.
- Revisar la seguridad: versiones sin vulnerabilidades, que no se suban credenciales y que la API no filtre datos.

## 3. Prompts principales (copiados tal como los escribí)

1. > Control de gastos app web y futura app mobil, se va usar java spring, por ahora crud, primero backend

   y después:

   > tambien aplicar SOLID, MVC, organizacion de la carpetas MODULAR

2. > todo el proyecto vamos usar servlet, si seria mejor rest pero por ahora servelt

3. > no soap el tipo de api para datos masivos, ya que vamos hacer el proceso de estres, primero soap y ya despues te digo como va ser la carga

   y la carga de la prueba:

   > bien prosigue la prueba sera: Saturar los datos con  2 mil, 5 mil,10k,20k,50k,100k

## 4. Qué generó la IA y qué cambié yo

**Lo generó la IA:** casi todo el código del backend y del frontend, las pruebas unitarias, la colección de Postman,
el `bd.sql`, el simulador del banco y los README.

**Lo decidí o cambié yo:**

- El tema (control de gastos) y que fuera **modular**: cada módulo (`autenticacion`, `categoria`, `movimiento`,
  `gastofijo`) con sus propias capas.
- **Servlets en lugar de REST**, para aprender HTTP a fondo. Primero, por indicación del docente, comparamos un módulo
  con Servlets y otro con REST; después elegí Servlets para todo el proyecto.
- Pedir la **validación de la cédula ecuatoriana** basándome en un algoritmo público
  (<https://gist.github.com/vickoman/7800717>), en el servicio y en el formulario de registro.
- Usar **SOAP para las cargas masivas** y definir los niveles de la prueba de estrés (de 2 000 a 100 000 movimientos).

**Ejemplo concreto:** en la primera versión del backend escribí "sabes que noto, que no hay MVC, no veo los controller".
La IA había puesto los servlets sin separar el controlador. Le pedí reorganizarlo como el profesor y desde entonces cada
módulo tiene `controller`, `service`, `repository`, `dto` y `model`.

## 5. Un error de la IA que detecté y cómo se corrigió

- **Faltaba MVC (lo detecté yo):** como se explica arriba, los servlets no tenían una capa de controlador clara.
  Se corrigió reorganizando cada módulo en capas.
- **Fecha en UTC en el simulador del banco (se detectó al probarlo):** el simulador ponía la fecha de "hoy" con
  `valueAsDate`, que usa la hora UTC. De noche en Ecuador ya era el día siguiente, y el backend rechazó el registro con
  un SOAP Fault ("La fecha no puede estar en el futuro"). Se corrigió usando la fecha local del navegador.
- **Ruta de Java equivocada en el README:** los comandos apuntaban a una versión de Java que ya no estaba instalada en
  mi Mac nueva. Se corrigió al preparar la entrega.

## 6. Qué partes escribí sin IA

La mayor parte del código la generó la IA. Lo que hice yo sin IA fue:

- **Elegir y defender el tema** y el alcance: control de gastos, primero el backend y después el frontend.
- **Las decisiones de arquitectura:** Servlets en vez de REST, estructura modular con MVC en cada módulo y SOAP para
  las cargas masivas, después de hablarlo con el docente en clase.
- **Definir la prueba de estrés:** los niveles (2 000 a 100 000 movimientos) y qué se quería medir.
- **Probar la aplicación a mano:** crear cuentas, registrar movimientos y gastos fijos, revisar los datos en DBeaver.
- **Revisar el código generado:** así noté que faltaba la capa de controladores (MVC) y pedí reorganizarlo.
- **El cambio en vivo** que pida el docente en la revisión.
