package com.renacimiento.client;

import com.renacimiento.core.OpenTabletPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class TabletScreen extends Screen {
    private final OpenTabletPayload data;

    public TabletScreen(OpenTabletPayload data) {
        super(Component.translatable("screen.renacimiento.tablilla"));
        this.data = data;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 50, height / 2 + 75, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = width / 2;
        int y = height / 2 - 90;
        graphics.drawCenteredString(font, title, x, y, 0xE0A458);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.inicio", data.startDay()), x, y + 24, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.dias", data.daysElapsed()), x, y + 38, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.lecturas", data.reads()), x, y + 52, 0xFFFFFF);
        var needs = SurvivalClient.state;
        String status = needs.hydration() <= 0 ? "deshidratado" : needs.fatigue() >= 90 ? "agotado"
                : needs.hydration() <= 6 ? "sediento" : needs.fatigue() >= 70 ? "cansado" : "bien";
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.agua", Math.round(needs.hydration())), x, y + 72, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.fatiga", Math.round(needs.fatigue())), x, y + 86, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.sin_dormir", needs.daysAwake()), x, y + 100, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.estado." + status), x, y + 118, 0xE0A458);
        graphics.drawCenteredString(font, Component.translatable("screen.renacimiento.lema"), x, y + 142, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
