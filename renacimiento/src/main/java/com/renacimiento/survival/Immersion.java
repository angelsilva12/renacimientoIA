package com.renacimiento.survival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Ambientación: solo sonidos, partículas y gestos. Ninguna regla del juego depende de esta clase. */
public final class Immersion {
    static void register(IEventBus bus) {
        bus.addListener(Immersion::onCampfireUse);
        bus.addListener(Immersion::onBoiledWater);
        bus.addListener(Immersion::onCrafted);
    }

    static void sip(ServerPlayer player, BlockPos water) {
        player.swing(InteractionHand.MAIN_HAND, true);
        splash(player.serverLevel(), water);
    }

    static void splash(ServerLevel level, BlockPos water) {
        level.sendParticles(ParticleTypes.SPLASH, water.getX() + 0.5, water.getY() + 1.0, water.getZ() + 0.5,
                10, 0.2, 0.02, 0.2, 0);
        play(level, water, SoundEvents.PLAYER_SPLASH, 0.12f, 1.5f);
    }

    static void drip(Level level, BlockPos filter) {
        if (!(level instanceof ServerLevel server)) return;
        server.sendParticles(ParticleTypes.FALLING_WATER, filter.getX() + 0.5, filter.getY() + 1.2,
                filter.getZ() + 0.5, 12, 0.3, 0.05, 0.3, 0);
        play(server, filter, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 1.0f, 1.0f);
    }

    static void refill(Level level, BlockPos filter) {
        if (!(level instanceof ServerLevel server)) return;
        server.sendParticles(ParticleTypes.SMOKE, filter.getX() + 0.5, filter.getY() + 1.05,
                filter.getZ() + 0.5, 10, 0.25, 0.02, 0.25, 0.005);
        play(server, filter, SoundEvents.GRAVEL_PLACE, 0.8f, 0.9f);
    }

    static void wash(ServerLevel level, double x, double y, double z, boolean soap) {
        level.sendParticles(ParticleTypes.SPLASH, x, y, z, 14, 0.3, 0.2, 0.3, 0);
        if (soap) {
            level.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 20, 0.35, 0.4, 0.35, 0.01);
            play(level, BlockPos.containing(x, y, z), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1.0f, 1.2f);
        }
    }

    private static void play(Level level, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Siseo al poner agua filtrada en una fogata encendida con sitio libre. */
    private static void onCampfireUse(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide() || !event.getItemStack().is(SurvivalItems.FILTERED_WATER.get())) return;
        var state = level.getBlockState(event.getPos());
        if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)
                && level.getBlockEntity(event.getPos()) instanceof CampfireBlockEntity campfire
                && campfire.getItems().stream().anyMatch(ItemStack::isEmpty)) {
            play(level, event.getPos(), SoundEvents.FIRE_EXTINGUISH, 0.25f, 1.4f);
        }
    }

    /** Vapor cuando el agua potable sale del fuego. */
    private static void onBoiledWater(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk()
                || !(event.getEntity() instanceof ItemEntity item)
                || !item.getItem().is(SurvivalItems.SAFE_WATER.get())) return;
        BlockPos pos = item.blockPosition();
        if (level.getBlockState(pos).getBlock() instanceof CampfireBlock
                || level.getBlockState(pos.below()).getBlock() instanceof CampfireBlock) {
            level.sendParticles(ParticleTypes.CLOUD, item.getX(), item.getY() + 0.3, item.getZ(),
                    8, 0.15, 0.2, 0.15, 0.01);
        }
    }

    private static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && (event.getCrafting().is(SurvivalItems.LYE.get())
                        || event.getCrafting().is(SurvivalItems.SOAP_MIX.get()))) {
            play(player.level(), player.blockPosition(), SoundEvents.BREWING_STAND_BREW, 0.6f, 1.0f);
        }
    }

    private Immersion() {}
}
