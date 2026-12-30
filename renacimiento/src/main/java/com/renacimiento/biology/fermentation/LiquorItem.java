package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.BiologyContent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Cuenco de bebida fermentada o de vinagre. Se usará en química y medicina más adelante. */
public class LiquorItem extends Item {
    public LiquorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Brew brew = stack.get(BiologyContent.BREW.get());
        if (brew == null) return;
        Component line = brew.acid() >= FermentationRules.VINEGAR
                ? Component.translatable("tooltip.renacimiento.acidez", BrewReport.strength(brew))
                : Component.translatable("tooltip.renacimiento.alcohol", Math.round(brew.alcohol()));
        lines.add(line.copy().withStyle(ChatFormatting.GRAY));
    }
}
