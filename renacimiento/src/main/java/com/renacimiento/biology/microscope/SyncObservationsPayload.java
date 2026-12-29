package com.renacimiento.biology.microscope;

import com.renacimiento.core.ModContent;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Servidor -> cliente: el cuaderno, para la segunda página de la tablilla. */
public record SyncObservationsPayload(ObservationLog log) implements CustomPacketPayload {
    public static final Type<SyncObservationsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "observaciones"));

    public static final StreamCodec<ByteBuf, SyncObservationsPayload> CODEC = ByteBufCodecs
            .fromCodec(ObservationLog.CODEC)
            .map(SyncObservationsPayload::new, SyncObservationsPayload::log);

    public static Consumer<SyncObservationsPayload> clientHandler = payload -> {};

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
