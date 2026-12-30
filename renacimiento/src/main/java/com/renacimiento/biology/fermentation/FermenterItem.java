package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.BiologyContent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

public class FermenterItem extends BlockItem {
    public FermenterItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Brew brew = stack.get(BiologyContent.BREW.get());
        Component line = brew == null
                ? Component.translatable("block.renacimiento.tinaja.desc")
                : Component.translatable("tooltip.renacimiento.tinaja", brew.water(), BrewReport.content(brew));
        lines.add(line.copy().withStyle(ChatFormatting.GRAY));
    }
}
