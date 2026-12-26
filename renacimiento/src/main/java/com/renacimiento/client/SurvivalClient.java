package com.renacimiento.client;

import com.renacimiento.core.ModContent;
import com.renacimiento.survival.DrinkPayload;
import com.renacimiento.survival.Hygiene;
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
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Barras en pantalla y gesto de beber con la mano. */
final class SurvivalClient {
    static SyncNeedsPayload state = new SyncNeedsPayload(20, 0, 0, 100, 100);

    static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
                ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "necesidades"), SurvivalClient::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) return;
        int x = graphics.guiWidth() - 112;
        int y = graphics.guiHeight() - 44;
        bar(graphics, x, y, "agua", state.hydration() / 20, state.hydration() <= 6, 0xFF3FA9F5);
        bar(graphics, x, y + 10, "fatiga", state.fatigue() / 100, state.fatigue() >= 70, 0xFFE0A458);
        bar(graphics, x, y + 20, "higiene", state.body() / 100, state.body() < 30, 0xFF7BC47F);
        bar(graphics, x, y + 30, "boca", state.mouth() / 100, state.mouth() < 30, 0xFFE8E8E8);
    }

    private static void bar(GuiGraphics graphics, int x, int y, String key, float value, boolean bad, int color) {
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("hud.renacimiento." + key),
                x, y, bad ? 0xFF7066 : 0xFFFFFF);
        graphics.fill(x + 50, y + 2, x + 110, y + 6, 0x90000000);
        graphics.fill(x + 50, y + 2, x + 50 + (int) (60 * value), y + 6, bad ? 0xFFD9534F : color);
    }

    static void onStartEating(LivingEntityUseItemEvent.Start event) {
        // El cliente replica la lentitud para que la animación coincida con el servidor.
        if (event.getEntity().level().isClientSide() && state.mouth() < 30) Hygiene.slowChewing(event);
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
