# Renacimiento 0.1.0 (Punto 1: base del mod)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

**Estado: código escrito, NO compilado ni probado en Minecraft.** El Punto 1 no está cerrado.

## Objetivo
Base instalable, con contenido visible y datos persistentes.

## Funcionalidades
- Tablilla de registro (bola de arcilla + palo, sin orden); se entrega al entrar por primera vez.
- Pantalla al usarla: día de inicio, días transcurridos y veces consultada.
- Pestaña creativa, textura, textos en español e inglés.
- Configuración `config/renacimiento-common.toml`: `entregarTablillaAlEntrar`.
- Datos por jugador que sobreviven a muerte y reinicio.
- Red servidor → cliente, con la parte gráfica separada para servidor dedicado.

## Archivos (todos nuevos; el código fuente está completo)
- `src/main/java/com/renacimiento/`: `Renacimiento`; `core/` (`ModContent`, `PlayerData`, `RenacimientoConfig`, `CoreEvents`, `TabletItem`, `OpenTabletPayload`); `client/` (`RenacimientoClient`, `TabletScreen`); `test/BaseGameTests`.
- `src/main/resources/`: idiomas, modelo, textura, receta, logro de la receta y estructura de prueba.
- `src/main/templates/`: metadatos del mod. Raíz: Gradle (de la plantilla oficial) y flujo de GitHub.

## Compilar
- Local (JDK 21 e internet): `gradlew.bat build` (Windows) o `./gradlew build`. JAR en `build/libs/`.
- Sin instalar nada: sube el contenido de esta carpeta (incluida `.github`) a un repositorio de GitHub. En Actions, descarga `renacimiento-jar`.
- Cliente de desarrollo: `gradlew.bat runClient`.

## Pruebas pendientes (instala el JAR en NeoForge 21.1.x)
- [ ] El mod aparece en la lista de mods.
- [ ] Mundo nuevo: recibes la tablilla una sola vez.
- [ ] Clic derecho: abre la pantalla y el contador sube.
- [ ] `/time add 48000`: suman 2 días transcurridos.
- [ ] Morir, y salir y entrar: se conservan los datos.
- [ ] La receta y la pestaña creativa funcionan.
- [ ] Con la opción en `false`, un mundo nuevo no entrega tablilla.
- [ ] Servidor dedicado: arranca, entras y la pantalla abre.

## Comprobaciones hechas
Sintaxis Java (10 archivos, 0 errores) y JSON válidos. No se han comprobado tipos ni firmas contra Minecraft.
Prueba automática incluida, sin ejecutar: receta cargada y guardado de datos (`gradlew runGameTestServer`).

## Limitaciones
- Los días dependen del reloj del mundo (`/time set` los altera).
- Si pierdes la tablilla, fabrica otra; los datos van en el jugador.

## Funcionalidades anteriores
No hay: es la primera versión.

## Decisiones técnicas
- Base: plantilla oficial MDK ModDevGradle 1.21.1.
- Persistencia con Data Attachments de NeoForge.
- `core` no depende de `client`.
- Solo los paquetes que ya tienen contenido (`core`, `client`, `test`).

## Próximo punto
Punto 2, supervivencia (0.2), cuando 0.1 pase las pruebas y lo apruebes.
