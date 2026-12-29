package com.renacimiento.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.renacimiento.biology.microscope.Observation;
import com.renacimiento.core.ModContent;
import com.renacimiento.core.OpenTabletPayload;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** La tablilla como objeto: muestra los mismos datos, grabados en barro. */
public class TabletScreen extends Screen {
    private static final ResourceLocation PANEL =
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "textures/gui/tablilla.png");
    private static final ResourceLocation PLAIN_PANEL =
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "textures/gui/tablilla_lisa.png");
    private static final int PANEL_WIDTH = 255;
    private static final int PANEL_HEIGHT = 187;
    private static final int INK = 0x422414;
    private static final int SOFT = 0x70482E;
    private static final int LIGHT = 0xECCCA4;

    private final OpenTabletPayload data;
    private final long openedAt = Util.getMillis();
    private ClayButton close;
    private ClayButton page;
    private boolean observationsPage;

    public TabletScreen(OpenTabletPayload data) {
        super(Component.translatable("screen.renacimiento.tablilla"));
        this.data = data;
    }

    private int left() {
        return (width - PANEL_WIDTH) / 2 + 1;
    }

    private int top() {
        return (height - PANEL_HEIGHT) / 2 + 1;
    }

    /** Aparición breve: la tablilla sube unos píxeles al abrirse. */
    private int slide() {
        float t = Math.min(1f, (Util.getMillis() - openedAt) / 180f);
        return Math.round((1 - t) * (1 - t) * 14);
    }

    @Override
    protected void init() {
        page = addRenderableWidget(new ClayButton(left() + 46, top() + 164, 84, 14,
                Component.translatable(observationsPage
                        ? "screen.renacimiento.volver" : "screen.renacimiento.observaciones"),
                button -> {
                    observationsPage = !observationsPage;
                    rebuildWidgets();
                }));
        close = addRenderableWidget(new ClayButton(left() + 140, top() + 164, 72, 14,
                Component.translatable("screen.renacimiento.cerrar"), button -> onClose()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        close.setY(top() + 164 + slide());
        page.setY(top() + 164 + slide());
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top() + slide();
        RenderSystem.enableBlend();
        graphics.blit(observationsPage ? PLAIN_PANEL : PANEL, x - 1, y - 1, 0, 0,
                PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
        RenderSystem.disableBlend();
        if (observationsPage) {
            drawObservations(graphics, x, y);
            return;
        }

        center(graphics, title, x + 126, y + 10, INK);
        engrave(graphics, Component.translatable("screen.renacimiento.registro"), x + 16, y + 30, SOFT);
        engrave(graphics, Component.translatable("screen.renacimiento.cuerpo"), x + 138, y + 30, SOFT);
        stat(graphics, x + 34, y + 43, data.startDay(), "screen.renacimiento.inicio");
        stat(graphics, x + 34, y + 73, data.daysElapsed(), "screen.renacimiento.dias");
        stat(graphics, x + 34, y + 103, data.reads(), "screen.renacimiento.lecturas");

        var needs = SurvivalClient.state;
        need(graphics, x + 136, y + 45, "agua", needs.hydration() / 20,
                Math.round(needs.hydration()) + "/20", 0xFF3A74A0);
        need(graphics, x + 136, y + 63, "fatiga", needs.fatigue() / 100,
                String.valueOf(Math.round(needs.fatigue())), 0xFF6A5270);
        need(graphics, x + 136, y + 81, "higiene", needs.body() / 100,
                String.valueOf(Math.round(needs.body())), 0xFF528046);
        need(graphics, x + 136, y + 99, "boca", needs.mouth() / 100,
                String.valueOf(Math.round(needs.mouth())), 0xFF968468);
        engrave(graphics, Component.translatable("screen.renacimiento.sin_dormir", needs.daysAwake()),
                x + 136, y + 118, INK);

        String status = needs.hydration() <= 0 ? "deshidratado" : needs.fatigue() >= 90 ? "agotado"
                : needs.hydration() <= 6 ? "sediento" : needs.fatigue() >= 70 ? "cansado"
                : needs.body() < 30 ? "sucio" : needs.mouth() < 30 ? "muela" : "bien";
        center(graphics, Component.translatable("screen.renacimiento.estado." + status), x + 126, y + 139,
                status.equals("bien") ? 0x465C28 : 0x9A2F1E);
        Component motto = Component.translatable("screen.renacimiento.lema");
        graphics.drawString(font, motto, x + 126 - font.width(motto) / 2, y + 151, SOFT, false);
    }

    /** Segunda página: lo visto al microscopio, para comparar muestras. */
    private void drawObservations(GuiGraphics graphics, int x, int y) {
        center(graphics, Component.translatable("screen.renacimiento.observaciones_titulo"), x + 126, y + 10, INK);
        var entries = BiologyClient.log.entries();
        if (entries.isEmpty()) {
            center(graphics, Component.translatable("screen.renacimiento.sin_observaciones"), x + 126, y + 80, SOFT);
            return;
        }
        engrave(graphics, Component.translatable("screen.renacimiento.muestra"), x + 16, y + 28, SOFT);
        for (int kind = 0; kind < Observation.GROUPS.size(); kind++) {
            MicroscopeScreen.shape(graphics, Math.min(kind, 2), x + 146 + kind * 24, y + 28, 0);
        }
        // El cuarto grupo (moho) no es una célula: se dibuja como una ramita.
        graphics.fill(x + 214, y + 27, x + 232, y + 38, 0xFFD4AA7C);
        graphics.fill(x + 218, y + 32, x + 228, y + 34, 0xFF5A7A54);
        graphics.fill(x + 222, y + 28, x + 224, y + 37, 0xFF5A7A54);
        graphics.fill(x + 14, y + 39, x + 238, y + 40, 0xFF825638);
        int row = y + 43;
        for (Observation entry : entries) {
            Component name = Component.translatable("obs.renacimiento." + entry.type().getPath());
            if (entry.culture()) name = Component.translatable("obs.renacimiento.cultivo_de", name);
            graphics.drawString(font, name, x + 16, row, INK, false);
            for (int kind = 0; kind < Observation.GROUPS.size(); kind++) {
                for (int pip = 0; pip < entry.level(Observation.GROUPS.get(kind)); pip++) {
                    graphics.fill(x + 144 + kind * 24 + pip * 5, row + 2, x + 148 + kind * 24 + pip * 5, row + 6,
                            0xFF6E3E22);
                }
            }
            row += 11;
        }
        graphics.drawString(font, Component.translatable("screen.renacimiento.leyenda_cultivo"),
                x + 16, y + 154, SOFT, false);
    }

    private void engrave(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x + 1, y + 1, LIGHT, false);
        graphics.drawString(font, text, x, y, color, false);
    }

    private void center(GuiGraphics graphics, Component text, int x, int y, int color) {
        engrave(graphics, text, x - font.width(text) / 2, y, color);
    }

    private void stat(GuiGraphics graphics, int x, int y, int value, String key) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(2, 2, 1);
        engrave(graphics, Component.literal(String.valueOf(value)), 0, 0, INK);
        graphics.pose().popPose();
        graphics.drawString(font, Component.translatable(key), x, y + 19, SOFT, false);
    }

    private void need(GuiGraphics graphics, int x, int y, String key, float value, String number, int color) {
        engrave(graphics, Component.translatable("hud.renacimiento." + key), x, y, INK);
        graphics.fill(x + 41, y + 1, x + 76, y + 7, 0xFF845838);
        graphics.fill(x + 42, y + 2, x + 42 + (int) (33 * value), y + 6, color);
        graphics.drawString(font, number, x + 79, y, INK, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
