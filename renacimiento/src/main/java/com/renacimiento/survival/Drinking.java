package com.renacimiento.survival;

import com.renacimiento.core.RenacimientoConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Drinking {
    private static final Map<UUID, Integer> LAST_SIP = new HashMap<>();

    /** Fuente de agua que el jugador está mirando, o null. */
    static BlockPos waterInSight(ServerPlayer player) {
        if (player.isSpectator()) return null;
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1).scale(player.blockInteractionRange()));
        BlockHitResult hit = player.level().clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
        boolean water = hit.getType() == HitResult.Type.BLOCK
                && player.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
        return water ? hit.getBlockPos() : null;
    }

    static boolean isSalty(ServerPlayer player, BlockPos pos) {
        var biome = player.level().getBiome(pos);
        return biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH);
    }

    /** Sorbo con la mano: el agua del mundo está sin tratar. */
    static void sip(ServerPlayer player) {
        BlockPos pos = waterInSight(player);
        if (pos == null) return;
        Integer last = LAST_SIP.get(player.getUUID());
        if (last != null && player.tickCount >= last && player.tickCount - last < 15) return;
        LAST_SIP.put(player.getUUID(), player.tickCount);

        if (isSalty(player, pos)) {
            SurvivalContent.update(player, data -> data.addWater(-2));
            message(player, "message.renacimiento.agua_salada");
        } else {
            SurvivalContent.update(player, data -> data.addWater(2));
            var biome = player.level().getBiome(pos);
            boolean swamp = biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP);
            risk(player, swamp ? 0.8f : 0.4f);
        }
        sound(player, SoundEvents.GENERIC_DRINK);
        Immersion.sip(player, pos);
    }

    static void risk(ServerPlayer player, float factor) {
        if (player.isCreative()
                || player.getRandom().nextFloat() >= RenacimientoConfig.WATER_RISK.get().floatValue() * factor) return;
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
        message(player, "message.renacimiento.malestar");
    }

    static void message(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable(key), true);
    }

    static void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent sound) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.8f, 1.0f);
    }

    private Drinking() {}
}
