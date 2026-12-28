package com.renacimiento.biology.culture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Condiciones alrededor de una placa. La temperatura es una aproximación jugable en °C. */
public record Environment(int temperature, boolean sunlight, boolean rain) {
    public static Environment at(ServerLevel level, BlockPos pos) {
        int t = 60;
        if (!level.dimensionType().ultraWarm()) {
            var biome = level.getBiome(pos).value();
            t = Math.max(-10, Math.min(42, Math.round(biome.getBaseTemperature() * 22 + 4)));
            if (biome.coldEnoughToSnow(pos)) t = Math.min(t, 0);
            // Bajo tierra la temperatura es más estable.
            if (pos.getY() < 50 && !level.canSeeSky(pos)) t = Math.round((t + 14) / 2f);
        }
        // Solo cuentan la fuente más caliente y la más fría en un radio de 2.
        int heat = 0;
        int cold = 0;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            int effect = effect(level.getBlockState(near));
            if (effect == 0) continue;
            int distance = Math.max(Math.abs(near.getX() - pos.getX()), Math.abs(near.getZ() - pos.getZ()));
            if (distance > 1) effect /= 2;
            heat = Math.max(heat, effect);
            cold = Math.min(cold, effect);
        }
        boolean sunlight = level.isDay() && !level.isRaining() && level.canSeeSky(pos);
        return new Environment(t + heat + cold, sunlight, level.isRainingAt(pos));
    }

    private static int effect(BlockState state) {
        if (state.is(Blocks.LAVA)) return 18;
        if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) return 10;
        if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) return 10;
        if (state.getBlock() instanceof AbstractFurnaceBlock && state.getValue(AbstractFurnaceBlock.LIT)) return 8;
        if (state.is(BlockTags.ICE)) return -10;
        if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)) return -6;
        return 0;
    }
}
