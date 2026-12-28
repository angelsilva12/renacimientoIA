package com.renacimiento.biology.culture;

import com.renacimiento.biology.BiologyContent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

public class PlateItem extends BlockItem {
    public PlateItem(Block block, Properties properties) {
        super(block, properties);
    }

    private static CultureData culture(ItemStack stack) {
        return stack.getOrDefault(BiologyContent.CULTURE.get(), CultureData.FRESH);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.renacimiento.placa_cultivo." + culture(stack).stage().getSerializedName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        CultureReport.describe(culture(stack))
                .forEach(line -> lines.add(line.copy().withStyle(ChatFormatting.GRAY)));
    }
}
