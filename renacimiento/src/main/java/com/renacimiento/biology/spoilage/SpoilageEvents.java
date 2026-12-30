package com.renacimiento.biology.spoilage;

import com.renacimiento.core.RenacimientoConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SpoilageEvents {
    private static final int INTERVAL = 100;

    public static void register() {
        NeoForge.EVENT_BUS.addListener(SpoilageEvents::onTick);
        NeoForge.EVENT_BUS.addListener(SpoilageEvents::onOpenContainer);
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % INTERVAL == 0 && affects(player)) {
            ServerLevel level = player.serverLevel();
            Spoilage.ageInventory(player.getInventory(), Spoilage.today(level),
                    Spoilage.climate(level, player.blockPosition()));
        }
    }

    /** Lo guardado se pone al día al abrirlo: así no hay que recorrer el mundo. */
    private static void onOpenContainer(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer player && affects(player)) {
            ServerLevel level = player.serverLevel();
            Spoilage.ageContainers(event.getContainer(), Spoilage.today(level),
                    Spoilage.climate(level, player.blockPosition()));
        }
    }

    private static boolean affects(ServerPlayer player) {
        return RenacimientoConfig.FOOD_SPOILAGE.get() && !player.isCreative() && !player.isSpectator()
                && player.isAlive();
    }

    private SpoilageEvents() {}
}
