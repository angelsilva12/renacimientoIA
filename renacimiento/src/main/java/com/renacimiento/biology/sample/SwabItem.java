package com.renacimiento.biology.sample;

import com.renacimiento.biology.BiologyContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Hisopo de un solo uso. Prioridad: objeto de la otra mano, agua a la vista, bloque de tierra. */
public class SwabItem extends Item {
    public SwabItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        boolean collected = tryCollect(level, player, context.getHand(), context.getClickedPos());
        return collected ? InteractionResult.sidedSuccess(level.isClientSide()) : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return tryCollect(level, player, hand, null)
                ? InteractionResultHolder.sidedSuccess(stack, level.isClientSide())
                : InteractionResultHolder.pass(stack);
    }

    private static boolean tryCollect(Level level, Player player, InteractionHand hand, BlockPos clicked) {
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        Sample sample = SampleSources.fromItem(level, player.getItemInHand(other));
        if (sample == null) {
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
                sample = SampleSources.fromWater(level, hit.getBlockPos());
            }
        }
        if (sample == null && clicked != null) sample = SampleSources.fromBlock(level, clicked);
        if (sample == null) return false;

        if (!level.isClientSide()) collect(player, player.getItemInHand(hand), sample);
        return true;
    }

    /** Gasta un hisopo y entrega la muestra. Solo en el servidor. */
    public static void collect(Player player, ItemStack swab, Sample sample) {
        swab.consume(1, player);
        ItemStack result = new ItemStack(BiologyContent.SAMPLE_ITEM.get());
        result.set(BiologyContent.SAMPLE.get(), sample);
        if (!player.getInventory().add(result)) player.drop(result, false);
        player.displayClientMessage(Component.translatable("message.renacimiento.muestra_tomada",
                Component.translatable(sample.nameKey())), true);
    }
}
