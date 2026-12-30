package com.renacimiento.client;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.microscope.ObservationLog;
import com.renacimiento.biology.spoilage.Freshness;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Copia local del cuaderno de observaciones. */
final class BiologyClient {
    static ObservationLog log = ObservationLog.EMPTY;

    /** Cuánto lleva guardado un pan, y aviso si tiene moho. */
    static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Freshness freshness = stack.get(BiologyContent.FRESHNESS.get());
        if (freshness != null) {
            event.getToolTip().add(Component.translatable("tooltip.renacimiento.pan_dias", freshness.days())
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(BiologyContent.MOLDY_BREAD.get())) {
            event.getToolTip().add(Component.translatable("tooltip.renacimiento.pan_moho")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private BiologyClient() {}
}
