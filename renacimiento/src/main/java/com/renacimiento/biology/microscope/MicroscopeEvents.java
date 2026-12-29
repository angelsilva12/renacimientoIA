package com.renacimiento.biology.microscope;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.sample.Sample;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class MicroscopeEvents {
    public static void register(IEventBus modBus) {
        modBus.addListener(MicroscopeEvents::registerPayloads);
        NeoForge.EVENT_BUS.addListener(MicroscopeEvents::onLogin);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(OpenMicroscopePayload.TYPE, OpenMicroscopePayload.CODEC,
                (payload, context) -> OpenMicroscopePayload.clientHandler.accept(payload));
        registrar.playToClient(SyncObservationsPayload.TYPE, SyncObservationsPayload.CODEC,
                (payload, context) -> SyncObservationsPayload.clientHandler.accept(payload));
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    /** Mira una muestra o una placa sin gastarla y lo apunta en el cuaderno. */
    static void observe(ServerPlayer player, ItemStack stack) {
        Sample sample = stack.get(BiologyContent.SAMPLE.get());
        Observation observation = sample != null
                ? Observation.of(sample)
                : Observation.of(stack.getOrDefault(BiologyContent.CULTURE.get(), CultureData.FRESH));
        if (observation == null) {
            player.displayClientMessage(Component.translatable("message.renacimiento.sin_incubar"), true);
            return;
        }
        player.setData(BiologyContent.OBSERVATIONS, player.getData(BiologyContent.OBSERVATIONS).add(observation));
        sync(player);
        PacketDistributor.sendToPlayer(player, new OpenMicroscopePayload(observation));
    }

    private static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
                new SyncObservationsPayload(player.getData(BiologyContent.OBSERVATIONS)));
    }

    private MicroscopeEvents() {}
}
