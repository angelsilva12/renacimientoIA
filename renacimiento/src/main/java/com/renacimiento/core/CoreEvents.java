package com.renacimiento.core;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class CoreEvents {
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PlayerData data = player.getData(ModContent.PLAYER_DATA);
        if (data.startDay() >= 0) return;

        player.setData(ModContent.PLAYER_DATA, new PlayerData(currentDay(player), data.reads()));
        if (RenacimientoConfig.GIVE_TABLET.get()) {
            ItemStack tablet = new ItemStack(ModContent.TABLET.get());
            if (!player.getInventory().add(tablet)) player.drop(tablet, false);
        }
    }

    static int currentDay(ServerPlayer player) {
        return (int) (player.serverLevel().getDayTime() / 24000L);
    }

    private CoreEvents() {}
}
