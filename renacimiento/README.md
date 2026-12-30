# Renacimiento 0.4.0-d (Punto 4, fase D: fermentación y pan)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

## Nuevo en la fase D
**Fabricación**
- **Tinaja de fermentación:** 7 ladrillos (objeto) en forma de U.
- Productos: **cuenco de bebida fermentada** y **cuenco de vinagre**.

**Usar la tinaja**
1. Échale de 1 a 3 cuencos de agua y luego algo dulce. La fruta trae levaduras; el azúcar no.
2. Agáchate + clic con la mano vacía: se tapa. Sin aire, las levaduras hacen alcohol.
3. Destapada entra aire: el alcohol se vuelve vinagre.
4. Clic con un cuenco vacío: saca una ración (o tira lo echado a perder).
5. Clic con la mano vacía: estado, señales y temperatura.
- Con un hisopo tomas una muestra para el microscopio. Con una muestra de otra cosa siembras sus microbios.

| Ingrediente | Azúcar | Levaduras |
|---|---|---|
| Manzana | 3 | 25 |
| Sandía (rodaja) | 2 | 10 |
| Bayas | 1 | 15 |
| Botella de miel | 4 | 10 |
| Azúcar | 4 | 0 |

**Reglas**
- Grados posibles = azúcar × 1,5 / cuencos de agua (máximo 14). Más tiempo, más alcohol hasta agotar el azúcar.
- Bebida desde 2,5°; vinagre desde acidez 2,5.
- Agua hervida: no se daña estando tapada. Filtrada: aguanta si llega pronto a 4°; con más de 30 °C se daña. Sucia: se daña.
- Destapada mucho rato antes de tener alcohol: entran cosas del aire.
- Menos de 4 °C no fermenta; menos de 18 °C va lento; más de 40 °C mueren las levaduras.
- Tapada se puede recoger con su contenido; destapada se derrama al romperla.
- `ritmoFermentacion` acelera solo la tinaja (para probar).

**Pan**
- A los 4 días de juego se vuelve **pan pasado**. Con 6 puntos de moho se vuelve **pan con moho**.
- Puntos por día: templado 1, húmedo (selva, pantano, lluvia) 2, seco o por debajo de 15 °C 0.
- Aplica al inventario (supervivencia y aventura) y a cofres, barriles y demás al abrirlos.
- El hisopo distingue pan fresco, pasado y con moho. El microscopio muestra hifas y esporas, sin decir cuál moho es.
- Se puede desactivar con `deterioroAlimentos`.

## Arquitectura
`biology/fermentation` (`FermentationRules`: reglas sin Minecraft; `FermenterBlock` y su block entity) y `biology/spoilage` (`SpoilageRules` y `Spoilage`). Datos nuevos: componentes `fermento` y `frescura`. No cambia ningún identificador ni dato anterior.

## Pruebas automáticas
`test/FermentationGameTests` y `test/SpoilageGameTests`; corren con `runGameTestServer` en GitHub Actions.

## Pruebas pendientes (a mano)
- [ ] Aspecto de la tinaja (abierta, tapada y cada contenido), texturas y burbujas.
- [ ] Tapar agachado con escudo o antorcha en la otra mano.
- [ ] Pan en inventario y cofres tras `/time add 6d` (en llanura y en desierto).
- [ ] Microscopio con pan con moho, bebida y vinagre.
- [ ] Servidor con dos jugadores y un mundo guardado con 0.4.0-c.

## Limitaciones
- La tinaja solo avanza colocada y con su zona cargada.
- El pan de un cofre se actualiza al abrirlo, con el clima de donde está el jugador. Las tolvas no lo revisan.
- Panes guardados en días distintos quedan en montones separados.
- La bebida y el vinagre todavía no se beben ni se usan: llegan con química y medicina.
- Valores jugables, no un protocolo real de fermentación.

Pendiente: fase E (cierre de la integración con el agua, persistencia, pruebas y documentación).

---
# Renacimiento 0.4.0-c (Punto 4, fase C: microscopio)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

- **Microscopio sencillo:** cristal (panel) arriba, lingote de cobre en el centro, y abajo palo, cobre, palo.
- Clic con una muestra o una placa incubada: vista de lo que hay. No gasta nada.
- Se ven formas (esferas, bastones, óvalos, filamentos) y su abundancia, no especies.
- En muestras no se distingue lo vivo de lo muerto: para eso está el cultivo.
- **Cuaderno:** las 10 últimas observaciones, en la tablilla (botón «Observaciones»). Se conserva al morir.
- Filtro: el objeto y su mensaje explican ahora cómo usarlo.

Pendiente: fermentación y moho (fase D).

---
# Renacimiento 0.4.0-b2 (revisión de inmersión 0.1-0.3)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

Solo presentación: recetas, valores, probabilidades, tiempos y datos guardados no cambian.

- **Tablilla:** textura y pantalla de barro, aparición breve, golpe de cerámica.
- **HUD:** placa de barro con iconos que ya no tapa el hambre; la fatiga va rayada; aviso de «Descansando…».
- **Avisos:** uno al cruzar cada umbral (agua ≤ 6, fatiga ≥ 70, higiene o dientes < 30).
- **Agua:** texturas y descripciones por tipo, salpicadura al beber y llenar, goteo en el filtro, siseo y vapor en la fogata.
- **Higiene:** espuma con jabón (agua y tina), agua animada en la tina, sonido al fabricar lejía y jabón.

Pendiente de revisar en el juego: todo lo visual y sonoro.

---
# Renacimiento 0.4.0-b (Punto 4, fase B: cultivos)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

## Nuevo en la fase B
**Fabricación**
- Caldo: 2 huesos + cuenco de agua potable. Fogata u horno → **gelatina de hueso**.
- **Placa vacía:** 3 paneles de cristal en fila (da 3).
- **Placa preparada:** gelatina + 2 placas vacías (da 2; devuelve el cuenco).

**Uso**
1. Coloca la placa.
2. Clic con una muestra: inoculada. Sin muestra sirve de control.
3. Clic con la mano vacía: se tapa e incuba durante 5 minutos (`ritmoIncubacion` acelera solo la incubación).
4. Clic con la mano vacía: estado, temperatura y resultado. Romperla conserva el cultivo.

**Reglas**
- Ideal: 15-25 °C y sin sol directo. Menos de 15 °C crece lento; menos de 4 °C no crece.
- A 31-32 °C la gelatina se arruina en unos 2 minutos; a 33 °C o más, en unos 20 s.
- En desierto o sabana, incuba bajo tierra.
- La temperatura sale del bioma, la altura y la fogata, fuego, lava, horno, hielo o nieve a 2 bloques.
- Más de 20-30 s destapada: entra moho y bacterias del aire.
- Resultado: sin crecimiento, escaso, moderado o abundante. A simple vista no se identifican especies.

## Limitaciones
- Solo incuba mientras la placa está colocada y su zona cargada; en el inventario se pausa.
- Temperaturas y tiempos son aproximaciones jugables, no un protocolo real.
- El microscopio llega en la fase C.

---
# Renacimiento 0.4.0-a (Punto 4, fase A: muestras)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

## Nuevo en la fase A
- **Hisopo** (palo + hilo, da 2). Un solo uso.
- **Muestras:** con un cuenco de agua o un alimento en la otra mano; mirando una fuente de agua; o sobre un bloque de tierra.
- Cada muestra guarda tipo, procedencia, día y carga microbiana viable (cocos, bacilos, levaduras, mohos). La carga aún no se ve: la mostrará el microscopio (fase C).
- Pruebas automáticas en `test/BiologyGameTests`.

## Arquitectura
`biology/BiologyContent` (registro) y `biology/sample` (datos y reglas). `biology` usa `survival` (cuencos); nunca al revés.

## Plan de 0.4
B: gelatina, placas e incubación · C: microscopio · D: fermentación y moho · E: cierre. Nada de esto existe todavía.

---
# Renacimiento 0.3.0 (Punto 3: higiene y agua)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

## Cadenas de fabricación
- **Agua potable:** cuenco sobre agua dulce → agua sucia → clic en el filtro → filtrada → fogata u horno → potable.
- **Filtro:** tablones a los lados; en la columna central, arena, carbón vegetal y grava. Filtra 8 cuencos; se recarga con carbón vegetal.
- **Jabón:** palo en horno o fogata → ceniza. Cuenco con agua + 2 cenizas → lejía. Cerdo, res o cordero crudo → sebo. Lejía + sebo → mezcla → horno o fogata → jabón (8 usos).
- **Ramita para masticar:** 2 palos + carbón vegetal (da 2).
- **Tina:** 7 tablones en forma de U. Se llena con un cubo de agua.

## Cómo funciona
- Higiene corporal (0-100): baja con el tiempo, el doble al correr. Agua sin jabón: hasta 60. Jabón dentro del agua: +50. Tina: +40 con la mano vacía, +100 con jabón.
- Higiene bucal (0-100): baja con el tiempo y al comer (más con dulces). Ramita: +50.
- Higiene corporal < 30: curas la mitad (< 10, un cuarto). Bucal < 30: comes a la mitad de velocidad.
- Riesgo de malestar (hambre y náuseas): agua sucia 35 %, filtrada 9 %, potable 0 %. Sorbo con la mano 14 % (pantano 28 %). El agua de mar deshidrata.
- Las botellas de agua cuentan como agua sucia.
- Comandos (operadores): `/renacimiento necesidades <agua> <fatiga>` y `/renacimiento higiene <cuerpo> <boca>`.
- Configuración: `ritmoHigiene`, `riesgoAguaSucia`.

## Cambio respecto a 0.2
El cuenco ya no bebe directo del agua: primero se llena y luego se bebe.

## Pruebas pendientes
- [ ] Cadena completa de agua potable y de jabón.
- [ ] El filtro se satura tras 8 cuencos y se recarga.
- [ ] Tina: llenar, bañarse con y sin jabón.
- [ ] `/renacimiento higiene 5 5`: barras rojas, curación lenta y comer lento.
- [ ] Beber en el mar resta agua.
- [ ] Una partida de 0.2 conserva sus datos.
- [ ] Lo de 0.1 y 0.2 sigue funcionando. Servidor dedicado.

## Limitaciones
- Las enfermedades reales llegan en 0.4 y 0.5; el malestar es provisional.
- Filtrar y hervir está simplificado; el agua de la tina se ve como un color plano.
- Si mueres, las necesidades vuelven al máximo.

## Próximo punto
Biología (0.4), tras tu aprobación.
