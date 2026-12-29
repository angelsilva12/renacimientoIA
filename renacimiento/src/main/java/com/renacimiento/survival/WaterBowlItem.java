package com.renacimiento.survival;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class WaterBowlItem extends Item {
    private final WaterQuality quality;

    public WaterBowlItem(WaterQuality quality, Properties properties) {
        super(properties);
        this.quality = quality;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.renacimiento.agua." + quality.name().toLowerCase(Locale.ROOT))
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            SurvivalContent.update(player, data -> data.addWater(quality.hydration));
            if (quality.risk > 0) Drinking.risk(player, quality.risk);
        }
        if (!(entity instanceof Player player) || player.isCreative()) return stack;
        stack.shrink(1);
        ItemStack bowl = new ItemStack(Items.BOWL);
        if (stack.isEmpty()) return bowl;
        if (!player.getInventory().add(bowl)) player.drop(bowl, false);
        return stack;
    }
}
