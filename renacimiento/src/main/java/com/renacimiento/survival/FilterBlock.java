package com.renacimiento.survival;

import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Filtro de arena y carbón. Se satura tras 8 cuencos y se recarga con carbón vegetal. */
public class FilterBlock extends Block {
    public static final IntegerProperty CHARGE = IntegerProperty.create("carga", 0, 8);

    public FilterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CHARGE, 8));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("block.renacimiento.filtro_agua.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        int charge = state.getValue(CHARGE);
        if (stack.is(Items.CHARCOAL) && charge < 8) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(CHARGE, 8), 3);
                stack.consume(1, player);
                Immersion.refill(level, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (stack.is(SurvivalItems.DIRTY_WATER.get())) {
            if (!level.isClientSide()) {
                if (charge == 0) {
                    player.displayClientMessage(Component.translatable("message.renacimiento.filtro_saturado"), true);
                } else {
                    level.setBlock(pos, state.setValue(CHARGE, charge - 1), 3);
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player,
                            new ItemStack(SurvivalItems.FILTERED_WATER.get())));
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                    Immersion.drip(level, pos);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.displayClientMessage(
                    Component.translatable("message.renacimiento.filtro_carga", state.getValue(CHARGE)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
