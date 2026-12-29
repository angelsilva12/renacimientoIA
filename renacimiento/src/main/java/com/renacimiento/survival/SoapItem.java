package com.renacimiento.survival;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Se usa estando dentro del agua (en la tina lo gestiona el bloque). */
public class SoapItem extends Item {
    public SoapItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isInWater()) {
            if (player instanceof ServerPlayer server) Drinking.message(server, "message.renacimiento.falta_agua");
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer server) {
            SurvivalContent.update(server, data -> data.addBody(50));
            server.getCooldowns().addCooldown(this, 40);
            stack.hurtAndBreak(1, server, LivingEntity.getSlotForHand(hand));
            Drinking.sound(server, SoundEvents.PLAYER_SPLASH);
            Immersion.wash(server.serverLevel(), server.getX(), server.getY() + 1.0, server.getZ(), true);
            Drinking.message(server, "message.renacimiento.lavado");
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
