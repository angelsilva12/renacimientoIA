package com.renacimiento.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.renacimiento.biology.microscope.Observation;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.core.ModContent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Campo de visión circular: formas dibujadas según lo observado, con un leve temblor. */
public class MicroscopeScreen extends Screen {
    private static final ResourceLocation PANEL =
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "textures/gui/tablilla_lisa.png");
    private static final int PANEL_WIDTH = 255;
    private static final int PANEL_HEIGHT = 187;
    private static final int RADIUS = 52;
    private static final int[] CELLS_PER_LEVEL = {0, 5, 14, 30};
    private static final int[] MOLDS_PER_LEVEL = {0, 1, 3, 5};
    private static final int INK = 0x422414;
    private static final int SOFT = 0x70482E;
    private static final int DEBRIS = 3;

    private final Observation observation;
    private final List<Cell> cells = new ArrayList<>();
    private final List<int[]> hyphae = new ArrayList<>();

    private record Cell(int kind, int x, int y, int variant, double phase) {}

    public MicroscopeScreen(Observation observation) {
        super(Component.translatable("screen.renacimiento.microscopio"));
        this.observation = observation;
        // La misma observación dibuja siempre el mismo campo.
        Random random = new Random(observation.hashCode());
        for (int kind = 0; kind < 3; kind++) {
            int count = CELLS_PER_LEVEL[observation.level(Observation.GROUPS.get(kind))];
            for (int i = 0; i < count; i++) cells.add(cell(random, kind));
        }
        for (int i = 0; i < MOLDS_PER_LEVEL[observation.level(Microbes.MOLD)]; i++) filament(random);
        if (!observation.culture()) {
            boolean treated = isTreatedWater();
            for (int i = 0; i < (treated ? 34 : 12); i++) cells.add(cell(random, DEBRIS));
        }
    }

    private boolean isTreatedWater() {
        String path = observation.type().getPath();
        return path.equals("agua_filtrada") || path.equals("agua_hervida");
    }

    private static Cell cell(Random random, int kind) {
        int x;
        int y;
        do {
            x = random.nextInt(2 * RADIUS) - RADIUS;
            y = random.nextInt(2 * RADIUS) - RADIUS;
        } while (x * x + y * y > (RADIUS - 9) * (RADIUS - 9));
        return new Cell(kind, x, y, random.nextInt(4), random.nextDouble() * 6.28);
    }

    private void filament(Random random) {
        Cell start = cell(random, DEBRIS);
        for (int branch = 0; branch < 3; branch++) {
            double x = start.x();
            double y = start.y();
            double angle = random.nextDouble() * 6.28;
            for (int step = 0; step < 16; step++) {
                x += Math.cos(angle);
                y += Math.sin(angle);
                angle += random.nextGaussian() * 0.35;
                hyphae.add(new int[] {(int) x, (int) y, step == 15 ? 1 : 0});
            }
        }
    }

    private int left() {
        return (width - PANEL_WIDTH) / 2 + 1;
    }

    private int top() {
        return (height - PANEL_HEIGHT) / 2 + 1;
    }

    @Override
    protected void init() {
        addRenderableWidget(new ClayButton(left() + 150, top() + 164, 72, 14,
                Component.translatable("screen.renacimiento.cerrar"), button -> onClose()));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        RenderSystem.enableBlend();
        graphics.blit(PANEL, x - 1, y - 1, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
        RenderSystem.disableBlend();
        center(graphics, title, x + 126, y + 9, INK);
        center(graphics, Component.translatable("screen.renacimiento.nota.especie"), x + 126, y + 22, SOFT);
        field(graphics, x + 66, y + 102);
        findings(graphics, x + 130, y + 38);
    }

    private void field(GuiGraphics graphics, int cx, int cy) {
        disk(graphics, cx, cy, RADIUS + 6, 0xFFB5713F);
        disk(graphics, cx, cy, RADIUS + 3, 0xFF5E3320);
        disk(graphics, cx, cy, RADIUS, 0xFFD8CDA8);
        disk(graphics, cx, cy, RADIUS - 3, 0xFFEDE6CC);
        for (int[] point : hyphae) {
            if (point[0] * point[0] + point[1] * point[1] >= (RADIUS - 2) * (RADIUS - 2)) continue;
            int px = cx + point[0];
            int py = cy + point[1];
            graphics.fill(px, py, px + 2, py + 2, 0xFF5A7A54);
            if (point[2] == 1) graphics.fill(px - 1, py - 1, px + 3, py + 3, 0xFF2C3E2A);
        }
        double time = Util.getMillis() / 180.0;
        for (Cell cell : cells) {
            int jitter = (int) Math.round(Math.sin(time + cell.phase()));
            shape(graphics, cell.kind(), cx + cell.x() + jitter, cy + cell.y(), cell.variant());
        }
    }

    /** 0 esfera, 1 bastón, 2 óvalo con brote, 3 resto inerte. */
    static void shape(GuiGraphics graphics, int kind, int x, int y, int variant) {
        switch (kind) {
            case 0 -> {
                graphics.fill(x + 1, y, x + 3, y + 4, 0xFF3E3A66);
                graphics.fill(x, y + 1, x + 4, y + 3, 0xFF3E3A66);
            }
            case 1 -> {
                if (variant == 0) {
                    graphics.fill(x + 1, y, x + 7, y + 3, 0xFF2F5A48);
                    graphics.fill(x, y + 1, x + 8, y + 2, 0xFF2F5A48);
                } else if (variant == 1) {
                    graphics.fill(x, y + 1, x + 3, y + 7, 0xFF2F5A48);
                    graphics.fill(x + 1, y, x + 2, y + 8, 0xFF2F5A48);
                } else {
                    for (int i = 0; i < 5; i++) {
                        int dx = variant == 2 ? i : 4 - i;
                        graphics.fill(x + dx, y + i, x + dx + 2, y + i + 2, 0xFF2F5A48);
                    }
                }
            }
            case 2 -> {
                graphics.fill(x + 2, y, x + 6, y + 1, 0xFF8A6428);
                graphics.fill(x + 1, y + 1, x + 7, y + 6, 0x508A6428);
                graphics.fill(x + 2, y + 6, x + 6, y + 7, 0xFF8A6428);
                graphics.fill(x, y + 2, x + 1, y + 5, 0xFF8A6428);
                graphics.fill(x + 7, y + 2, x + 8, y + 5, 0xFF8A6428);
                graphics.fill(x + 6, y, x + 9, y + 2, 0xFF8A6428);
            }
            default -> graphics.fill(x, y, x + 1 + variant % 2, y + 1, 0xFF9A9484);
        }
    }

    private void findings(GuiGraphics graphics, int x, int y) {
        engrave(graphics, Component.translatable("obs.renacimiento." + observation.type().getPath()), x, y, INK);
        graphics.drawString(font, source(), x, y + 12, SOFT, false);
        int row = y + 28;
        for (int kind = 0; kind < Observation.GROUPS.size(); kind++) {
            ResourceLocation group = Observation.GROUPS.get(kind);
            int level = observation.level(group);
            if (level == 0) continue;
            graphics.drawString(font, Component.translatable("screen.renacimiento.forma." + group.getPath()),
                    x, row, INK, false);
            for (int pip = 0; pip < level; pip++) {
                graphics.fill(x + 70 + pip * 7, row + 1, x + 75 + pip * 7, row + 6, 0xFF6E3E22);
            }
            row += 11;
        }
        if (row == y + 28) {
            graphics.drawString(font, Component.translatable("screen.renacimiento.vacio"), x, row, INK, false);
        }
        int line = y + 76;
        for (var text : font.split(Component.translatable("screen.renacimiento.nota." + note()), 114)) {
            graphics.drawString(font, text, x, line, SOFT, false);
            line += 9;
        }
    }

    private Component source() {
        if (observation.culture()) return Component.translatable("screen.renacimiento.cultivo");
        ResourceLocation origin = observation.origin();
        return BuiltInRegistries.ITEM.containsKey(origin)
                ? BuiltInRegistries.ITEM.get(origin).getDescription()
                : Component.translatable(Util.makeDescriptionId("biome", origin));
    }

    private String note() {
        if (observation.ruined()) return "derretida";
        if (observation.contaminated()) return "aire";
        if (fungus()) return "hongo";
        if (observation.culture()) {
            boolean grew = observation.levels().values().stream().anyMatch(level -> level > 0);
            return grew ? "crecio" : "sin_crecimiento";
        }
        return isTreatedWater() ? "viables" : "sucia";
    }

    /** Moho crecido (en un cultivo, pan o brebaje), no las pocas esporas de una muestra normal. */
    private boolean fungus() {
        String path = observation.type().getPath();
        return observation.level(Microbes.MOLD) >= 2 && (observation.culture()
                || path.equals("alimento_mohoso") || path.equals("brebaje_echado"));
    }

    private static void disk(GuiGraphics graphics, int cx, int cy, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int half = (int) Math.sqrt(radius * radius - dy * dy);
            graphics.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private void engrave(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x + 1, y + 1, 0xECCCA4, false);
        graphics.drawString(font, text, x, y, color, false);
    }

    private void center(GuiGraphics graphics, Component text, int x, int y, int color) {
        engrave(graphics, text, x - font.width(text) / 2, y, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
