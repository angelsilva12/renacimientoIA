package com.renacimiento.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Botón con el aspecto de la tablilla. */
class ClayButton extends Button {
    ClayButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();
        graphics.fill(x, y, x + width, y + height, 0xFF3C2216);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, isHoveredOrFocused() ? 0xFFB0764A : 0xFF96603E);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, 0xFFCE9868);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, 0xFF683E28);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, getMessage(), x + (width - font.width(getMessage())) / 2,
                y + (height - 8) / 2, 0xFAE8CE, true);
    }
}
