# Renacimiento 0.2.0 (Punto 2: supervivencia)
Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21

## Funcionalidades nuevas
- Hidratación (0-20): baja más al correr, nadar, en zonas cálidas y en el Nether. En 0 hace daño según la dificultad.
- Fatiga (0-100): sube con el tiempo, al correr, nadar y picar. Desde 70 reduce velocidad y minado; desde 90, más.
- Descanso: agacharte quieto o dormir. Cada 20 minutos de juego sin dormir sube el mínimo de fatiga.
- Beber: agachado con la mano vacía (+2) o usando un cuenco (+5) sobre una fuente de agua. Pociones y leche +6, sopas +4, sandía +2, manzana y bayas +1.
- El esfuerzo y la fatiga alta gastan más comida.
- Barras en pantalla, estado en la tablilla, comando `/renacimiento necesidades <agua> <fatiga>` (operadores).
- Configuración: `ritmoSed`, `ritmoFatiga`.

## Pruebas pendientes
- [ ] Aparecen las barras en supervivencia y no en creativo.
- [ ] `/renacimiento necesidades 5 0`: barra roja y estado sediento.
- [ ] Beber con la mano y con cuenco sube el agua.
- [ ] `/renacimiento necesidades 0 0`: recibes daño.
- [ ] `/renacimiento necesidades 20 95`: caminas y picas más lento.
- [ ] Agachado y quieto baja la fatiga; dormir la baja 70.
- [ ] Salir y entrar conserva los valores; morir los reinicia.
- [ ] Lo de 0.1 sigue funcionando.
- [ ] Servidor dedicado.

## Limitaciones
- Toda agua es potable (la contaminada llega en 0.3).
- En multijugador, el gran descanso solo se aplica cuando la noche se salta.
- El equilibrio de los ritmos es provisional.

## Decisiones
- Necesidades en el paquete `survival`, con datos separados de 0.1 para no romper partidas.
- El servidor calcula; el cliente solo dibuja y pide beber.

## Próximo punto
Higiene y agua (0.3), tras tu aprobación.
