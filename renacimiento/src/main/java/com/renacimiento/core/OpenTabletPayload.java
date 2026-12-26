package com.renacimiento.core;

import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Servidor -> cliente: abre la pantalla de la tablilla. */
public record OpenTabletPayload(int startDay, int daysElapsed, int reads) implements CustomPacketPayload {
    public static final Type<OpenTabletPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "abrir_tablilla"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenTabletPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenTabletPayload::startDay,
            ByteBufCodecs.VAR_INT, OpenTabletPayload::daysElapsed,
            ByteBufCodecs.VAR_INT, OpenTabletPayload::reads,
            OpenTabletPayload::new);

    /** Lo asigna el cliente; así el servidor nunca carga clases gráficas. */
    public static Consumer<OpenTabletPayload> clientHandler = payload -> {};

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC,
                (payload, context) -> clientHandler.accept(payload));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
