package com.renacimiento.survival;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tina de madera: se llena con un cubo de agua y sirve para un baño. */
public class BathtubBlock extends Block {
    public static final BooleanProperty FULL = BooleanProperty.create("llena");
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 10, 16);

    public BathtubBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FULL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FULL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.WATER_BUCKET) && !state.getValue(FULL)) {
            if (player instanceof ServerPlayer server) {
                level.setBlock(pos, state.setValue(FULL, true), 3);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                Drinking.sound(server, SoundEvents.BUCKET_EMPTY);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (stack.is(SurvivalItems.SOAP.get()) && state.getValue(FULL)) {
            if (player instanceof ServerPlayer server) {
                bathe(server, state, level, pos, 100);
                stack.hurtAndBreak(1, server, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!state.getValue(FULL) || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer server) bathe(server, state, level, pos, 40);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static void bathe(ServerPlayer player, BlockState state, Level level, BlockPos pos, float amount) {
        SurvivalContent.update(player, data -> data.addBody(amount));
        level.setBlock(pos, state.setValue(FULL, false), 3);
        Drinking.sound(player, SoundEvents.PLAYER_SPLASH);
        // Solo el baño con jabón (100) hace espuma.
        Immersion.wash(player.serverLevel(), pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, amount >= 100);
        Drinking.message(player, "message.renacimiento.lavado");
    }
}
