package com.renacimiento.survival;

import com.renacimiento.core.ModContent;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class SurvivalContent {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModContent.MODID);

    public static final Supplier<AttachmentType<SurvivalData>> DATA = ATTACHMENTS.register("supervivencia",
            () -> AttachmentType.builder(() -> SurvivalData.FULL).serialize(SurvivalData.CODEC).build());

    public static final ResourceKey<DamageType> DEHYDRATION = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "deshidratacion"));

    public static void update(Player player, UnaryOperator<SurvivalData> change) {
        player.setData(DATA, change.apply(player.getData(DATA)));
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    private SurvivalContent() {}
}
