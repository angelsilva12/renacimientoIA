package com.renacimiento.biology.microscope;

import com.renacimiento.core.ModContent;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Servidor -> cliente: muestra la vista del microscopio. */
public record OpenMicroscopePayload(Observation observation) implements CustomPacketPayload {
    public static final Type<OpenMicroscopePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "abrir_microscopio"));

    public static final StreamCodec<ByteBuf, OpenMicroscopePayload> CODEC = ByteBufCodecs.fromCodec(Observation.CODEC)
            .map(OpenMicroscopePayload::new, OpenMicroscopePayload::observation);

    public static Consumer<OpenMicroscopePayload> clientHandler = payload -> {};

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
