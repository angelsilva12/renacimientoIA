package com.renacimiento.survival;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Drinking {
    private static final Map<UUID, Integer> LAST_DRINK = new HashMap<>();

    /** Bebe si el jugador está mirando una fuente de agua a su alcance. */
    static boolean fromWater(ServerPlayer player, float amount) {
        if (player.isSpectator()) return false;
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1).scale(player.blockInteractionRange()));
        BlockHitResult hit = player.level().clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
        if (hit.getType() != HitResult.Type.BLOCK
                || !player.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return false;

        Integer last = LAST_DRINK.get(player.getUUID());
        if (last != null && player.tickCount >= last && player.tickCount - last < 15) return false;
        LAST_DRINK.put(player.getUUID(), player.tickCount);
        add(player, amount);
        player.level().playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK,
                SoundSource.PLAYERS, 0.6f, 1.0f);
        return true;
    }

    static void add(ServerPlayer player, float amount) {
        SurvivalData data = player.getData(SurvivalContent.DATA);
        player.setData(SurvivalContent.DATA,
                new SurvivalData(Math.min(20, data.hydration() + amount), data.fatigue(), data.awake()));
    }

    private Drinking() {}
}
