package com.renacimiento.survival;

import com.renacimiento.core.ModContent;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Servidor -> cliente: estado de las necesidades. */
public record SyncNeedsPayload(float hydration, float fatigue, int daysAwake, float body, float mouth,
        boolean resting) implements CustomPacketPayload {
    public static final Type<SyncNeedsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "necesidades"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncNeedsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SyncNeedsPayload::hydration,
            ByteBufCodecs.FLOAT, SyncNeedsPayload::fatigue,
            ByteBufCodecs.VAR_INT, SyncNeedsPayload::daysAwake,
            ByteBufCodecs.FLOAT, SyncNeedsPayload::body,
            ByteBufCodecs.FLOAT, SyncNeedsPayload::mouth,
            ByteBufCodecs.BOOL, SyncNeedsPayload::resting,
            SyncNeedsPayload::new);

    public static Consumer<SyncNeedsPayload> clientHandler = payload -> {};

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
