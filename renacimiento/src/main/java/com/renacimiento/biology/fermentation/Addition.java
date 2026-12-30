package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.sample.SampleSources;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo que aporta un ingrediente dulce. La fruta trae levaduras en la piel; el azúcar, ninguna. */
public record Addition(float sugar, float yeast) {
    /** null si el objeto no sirve para endulzar. */
    public static Addition of(ItemStack stack) {
        if (stack.is(Items.SUGAR)) return new Addition(4, 0);
        if (stack.is(Items.HONEY_BOTTLE)) return new Addition(4, 10);
        if (stack.is(Items.APPLE)) return new Addition(3, 25);
        if (stack.is(Items.MELON_SLICE)) return new Addition(2, 10);
        // Bayas y cualquier otra fruta que se añada a la etiqueta.
        return stack.is(SampleSources.FRUITS) ? new Addition(1, 15) : null;
    }
}
