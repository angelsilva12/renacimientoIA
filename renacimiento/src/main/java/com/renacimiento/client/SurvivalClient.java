package com.renacimiento.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.renacimiento.core.ModContent;
import com.renacimiento.survival.DrinkPayload;
import com.renacimiento.survival.Hygiene;
import com.renacimiento.survival.SyncNeedsPayload;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Placa de necesidades en pantalla, avisos y gesto de beber. Solo presentación. */
final class SurvivalClient {
    private static final ResourceLocation HUD =
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "textures/gui/hud.png");
    static SyncNeedsPayload state = new SyncNeedsPayload(20, 0, 0, 100, 100, false);

    static void onSync(SyncNeedsPayload next) {
        SyncNeedsPayload previous = state;
        state = next;
        if (next.resting() && !previous.resting() && next.fatigue() > 0) {
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.WOOL_STEP, 0.8f));
        }
        // Un solo aviso al cruzar cada umbral que ya existía.
        if (previous.hydration() > 6 && next.hydration() <= 6) warn("sed");
        else if (previous.fatigue() < 70 && next.fatigue() >= 70) warn("sueno");
        else if (previous.body() >= 30 && next.body() < 30) warn("sucio");
        else if (previous.mouth() >= 30 && next.mouth() < 30) warn("muela_umbral");
    }

    private static void warn(String key) {
        Minecraft.getInstance().gui.setOverlayMessage(Component.translatable("message.renacimiento." + key), false);
    }

    static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
                ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "necesidades"), SurvivalClient::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()
                || minecraft.player == null) return;
        int x = graphics.guiWidth() - 68;
        int y = graphics.guiHeight() - 46;
        // Para zurdos, el hueco de la otra mano queda a la derecha de la barra.
        if (graphics.guiWidth() < 400 && minecraft.player.getMainArm() == HumanoidArm.LEFT
                && !minecraft.player.getOffhandItem().isEmpty()) y -= 24;

        RenderSystem.enableBlend();
        graphics.blit(HUD, x, y, 0, 0, 67, 45, 67, 45);
        RenderSystem.disableBlend();

        long time = Util.getMillis();
        boolean pulse = time / 500 % 2 == 0;
        bar(graphics, x, y + 4, state.hydration() / 20, state.hydration() <= 6, pulse, 0xFF3A74B4);
        bar(graphics, x, y + 14, state.fatigue() / 100, state.fatigue() >= 70, pulse, 0xFF7A649A);
        // La fatiga es una carga: se dibuja rayada para no leerse como una reserva.
        for (int stripe = x + 16; stripe < x + 15 + (int) (45 * state.fatigue() / 100); stripe += 3) {
            graphics.fill(stripe, y + 15, stripe + 1, y + 19, 0x90000000);
        }
        bar(graphics, x, y + 24, state.body() / 100, state.body() < 30, pulse, 0xFF528046);
        bar(graphics, x, y + 34, state.mouth() / 100, state.mouth() < 30, pulse, 0xFFF4ECD6);

        if (state.resting()) {
            // El icono de fatiga "respira" mientras descansas.
            int alpha = (int) ((Math.sin(time / 300.0) + 1) * 60);
            graphics.fill(x + 3, y + 13, x + 13, y + 22, alpha << 24 | 0xF4E8C0);
            Component text = Component.translatable("hud.renacimiento.descansando");
            graphics.drawString(minecraft.font, text, x + 66 - minecraft.font.width(text), y - 10, 0xF4E8C0, true);
        }
    }

    private static void bar(GuiGraphics graphics, int x, int y, float value, boolean bad, boolean pulse, int color) {
        if (bad) graphics.fill(x + 13, y - 1, x + 63, y + 7, pulse ? 0xFFC44632 : 0xFF7A2A1E);
        graphics.fill(x + 14, y, x + 62, y + 6, 0xFF5C3A28);
        graphics.fill(x + 15, y + 1, x + 15 + (int) (46 * Math.max(0, Math.min(1, value))), y + 5,
                bad ? 0xFFC43C2C : color);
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
