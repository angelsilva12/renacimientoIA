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
                .bounds(width / 2 - 50, height / 2 + 80, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        var needs = SurvivalClient.state;
        String status = needs.hydration() <= 0 ? "deshidratado" : needs.fatigue() >= 90 ? "agotado"
                : needs.hydration() <= 6 ? "sediento" : needs.fatigue() >= 70 ? "cansado"
                : needs.body() < 30 ? "sucio" : needs.mouth() < 30 ? "muela" : "bien";
        Component[] lines = {
                title,
                Component.translatable("screen.renacimiento.inicio", data.startDay()),
                Component.translatable("screen.renacimiento.dias", data.daysElapsed()),
                Component.translatable("screen.renacimiento.lecturas", data.reads()),
                Component.translatable("screen.renacimiento.agua", Math.round(needs.hydration())),
                Component.translatable("screen.renacimiento.fatiga", Math.round(needs.fatigue())),
                Component.translatable("screen.renacimiento.sin_dormir", needs.daysAwake()),
                Component.translatable("screen.renacimiento.higiene", Math.round(needs.body())),
                Component.translatable("screen.renacimiento.boca", Math.round(needs.mouth())),
                Component.translatable("screen.renacimiento.estado." + status),
                Component.translatable("screen.renacimiento.lema")};
        for (int i = 0; i < lines.length; i++) {
            int color = i == 0 || i == 9 ? 0xE0A458 : i == 10 ? 0xAAAAAA : 0xFFFFFF;
            graphics.drawCenteredString(font, lines[i], width / 2, height / 2 - 88 + i * 14, color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
