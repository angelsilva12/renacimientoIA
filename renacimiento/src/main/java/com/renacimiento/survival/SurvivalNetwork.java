package com.renacimiento.survival;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class SurvivalNetwork {
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(SyncNeedsPayload.TYPE, SyncNeedsPayload.CODEC,
                (payload, context) -> SyncNeedsPayload.clientHandler.accept(payload));
        registrar.playToServer(DrinkPayload.TYPE, DrinkPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.getMainHandItem().isEmpty()) {
                Drinking.fromWater(player, 2);
            }
        });
    }

    private SurvivalNetwork() {}
}
