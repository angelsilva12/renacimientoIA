package com.renacimiento.biology.sample;

import com.renacimiento.biology.BiologyContent;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class SampleItem extends Item {
    public SampleItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Sample sample = stack.get(BiologyContent.SAMPLE.get());
        return sample == null ? super.getName(stack) : Component.translatable(sample.nameKey());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Sample sample = stack.get(BiologyContent.SAMPLE.get());
        if (sample == null) return;
        lines.add(Component.translatable("sample.renacimiento.origen", originName(sample.origin()))
                .withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("sample.renacimiento.dia", sample.day()).withStyle(ChatFormatting.GRAY));
    }

    private static Component originName(ResourceLocation origin) {
        return BuiltInRegistries.ITEM.containsKey(origin)
                ? BuiltInRegistries.ITEM.get(origin).getDescription()
                : Component.translatable(Util.makeDescriptionId("biome", origin));
    }
}
