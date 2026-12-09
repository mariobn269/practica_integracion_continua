# Informe: Pipeline de Integración Continua

## Qué hace cada paso del pipeline

El workflow `ci.yml` se ejecuta automáticamente en cada `push` y corre en una máquina virtual Ubuntu de GitHub Actions:

1. **Configurar JDK:** instala Java 25 (distribución Temurin) para poder compilar y ejecutar el código.
2. **Checkout del código:** descarga el repositorio en la máquina virtual, porque empieza vacía.
3. **Compilar con javac:** crea el directorio `compilados` y compila los `.java` de `fuentes/com/iescastelar`. Si hay un error de sintaxis, el pipeline falla aquí.
4. **Descargar Checkstyle:** crea la carpeta `lib` y baja con `curl` el JAR `checkstyle-all` desde GitHub. No se sube al repo (`lib/` está en `.gitignore`), así que se descarga en cada ejecución.
5. **Ejecutar Checkstyle:** lanza el linter con `herramientas/checkstyle.xml` sobre el código fuente. Si encuentra incumplimientos de las normas de estilo, devuelve un código de error distinto de cero y el pipeline se marca en rojo.

## Qué aprendí al verlo fallar

- **Un fallo es información, no un desastre.** Los primeros intentos del workflow salieron en rojo, y leyendo el log de Actions pude localizar el paso y la línea exacta del problema.
- **El YAML es muy estricto.** Un `run:` duplicado en un mismo paso (error "'run' is already defined") invalida todo el workflow antes de ejecutar nada. También hay que usar espacios y no tabuladores.
- **El linter detecta lo que el compilador no ve.** El código compilaba bien, pero con la regla `LineLength` a 50 caracteres Checkstyle encontró 57 incumplimientos. El código funciona, pero no cumple las normas del equipo.
- **El JAR correcto importa.** El JAR de Maven no incluye sus dependencias y da el error "no hay ningún atributo manifiesto principal". Al compilar y ejecutar a mano hace falta el `-all.jar`.
- **El pipeline debe ser reproducible.** Todo lo que se necesita (JDK, Checkstyle, configuración) se instala o se descarga en cada ejecución, así que no depende de mi ordenador.
- **Probar en local ahorra tiempo.** Comprobar el comando de Checkstyle en mi equipo antes de subirlo evita muchos ciclos de commit, push y espera.

Este informe cubre hasta el punto 4. Cuando hagas SpotBugs, los tests y javadoc, añade un paso a la lista y una frase en el apartado de aprendizaje, para no pasarte de una página.

Si quieres, te lo dejo en un documento para copiarlo o descargarlo como Word o PDF.