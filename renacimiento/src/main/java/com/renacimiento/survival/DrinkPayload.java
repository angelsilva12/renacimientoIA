package com.renacimiento.survival;

import com.renacimiento.core.ModContent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Cliente -> servidor: intento de beber con la mano. El servidor lo valida. */
public record DrinkPayload() implements CustomPacketPayload {
    public static final Type<DrinkPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "beber"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DrinkPayload> CODEC = StreamCodec.unit(new DrinkPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
