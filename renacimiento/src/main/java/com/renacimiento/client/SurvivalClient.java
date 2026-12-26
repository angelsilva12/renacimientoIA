package com.renacimiento.client;

import com.renacimiento.core.ModContent;
import com.renacimiento.survival.DrinkPayload;
import com.renacimiento.survival.SyncNeedsPayload;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Barras en pantalla y gesto de beber con la mano. */
final class SurvivalClient {
    static SyncNeedsPayload state = new SyncNeedsPayload(20, 0, 0);

    static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
                ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "necesidades"), SurvivalClient::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) return;
        int x = graphics.guiWidth() - 90;
        int y = graphics.guiHeight() - 34;
        bar(graphics, x, y, "hud.renacimiento.agua", state.hydration() / 20,
                state.hydration() <= 6 ? 0xFFD9534F : 0xFF3FA9F5);
        bar(graphics, x, y + 16, "hud.renacimiento.fatiga", state.fatigue() / 100,
                state.fatigue() >= 70 ? 0xFFD9534F : 0xFFE0A458);
    }

    private static void bar(GuiGraphics graphics, int x, int y, String key, float value, int color) {
        graphics.drawString(Minecraft.getInstance().font, Component.translatable(key), x, y, 0xFFFFFF);
        graphics.fill(x, y + 10, x + 80, y + 14, 0x90000000);
        graphics.fill(x, y + 10, x + (int) (80 * value), y + 14, color);
    }

    static void onEmptyClick(PlayerInteractEvent.RightClickEmpty event) {
        tryDrink(event.getEntity(), event.getHand());
    }

    static void onBlockClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) tryDrink(event.getEntity(), event.getHand());
    }

    private static void tryDrink(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
            PacketDistributor.sendToServer(new DrinkPayload());
        }
    }

    private SurvivalClient() {}
}
