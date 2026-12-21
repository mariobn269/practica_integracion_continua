# Informe: Pipeline de Integración Continua

## Qué hace cada paso del pipeline

El workflow `ci.yml` se ejecuta automáticamente en cada `push` y en cada `pull_request`, en una máquina virtual Ubuntu de GitHub Actions. Tiene dos trabajos:

**Trabajo `compilar`**

1. **Configurar JDK:** instala Java 25 (Temurin) para compilar y ejecutar el código.
2. **Checkout del código:** descarga el repositorio en la máquina virtual, que empieza vacía.
3. **Compilar con javac:** compila los `.java` de `fuentes/com/iescastelar` en `compilados`. Un error de sintaxis hace fallar el pipeline aquí.
4. **Descargar y ejecutar Checkstyle:** baja el `checkstyle-all.jar` y revisa el estilo con `herramientas/checkstyle.xml` (líneas de 100 caracteres como máximo). Si hay incumplimientos, el pipeline se pone en rojo.
5. **Descargar y ejecutar SpotBugs:** baja SpotBugs 4.10.5 (`.tgz`), lo descomprime en `lib` y analiza los `.class` de `compilados`. Detecta el bug `SBSC` en `concatenarNumeros` (concatenar `String` con `+` en un bucle). Solo avisa, no para el pipeline.
6. **Descargar JUnit y ejecutar las pruebas:** baja el `junit-platform-console-standalone`, compila `CalculadoraTest` con el JAR en el classpath y lanza las pruebas con `execute --scan-class-path`. Si falla alguna prueba, el pipeline sale en rojo.
7. **Generar y subir la documentación:** `javadoc` crea la documentación HTML en `docs`, que se sube como artefacto de Pages.

**Trabajo `desplegar`** (solo si `compilar` sale bien): publica la documentación en GitHub Pages.

## Qué aprendí al verlo fallar

- **Un fallo es información.** El log de Actions dice el paso y la línea exacta del problema.
- **El YAML es muy estricto.** Un `run:` duplicado o un tabulador invalidan todo el workflow antes de ejecutar nada.
- **El linter ve lo que el compilador no ve.** Con `LineLength` a 50, Checkstyle encontró 57 incumplimientos en código que compilaba.
- **Un analizador de bugs no siempre rompe el build.** SpotBugs encuentra el bug pero el pipeline sigue en verde. Hay que leer el log, no solo mirar el color.
- **Las pruebas sí paran el pipeline.** Al añadir tests para `restar` y `esPar` el pipeline salió en rojo (esperado 1 y obtuvo 5; esperado `true` y obtuvo `false`). Así vi los dos errores escondidos y, al corregirlos, volvió a verde.
- **Hay que fijarse en rutas y versiones.** SpotBugs se descomprime fuera de `lib` si no se mueve. La versión 6 de JUnit necesita la orden `execute`. En Windows el classpath se separa con `;` y en Linux con `:`.
- **Los permisos también fallan.** Publicar en Pages exige activar Pages y dar los permisos `pages` e `id-token` al trabajo de despliegue.
- **Probar en local ahorra tiempo.** Ejecutar cada comando en mi equipo antes de subirlo evita muchos ciclos de push y espera.
