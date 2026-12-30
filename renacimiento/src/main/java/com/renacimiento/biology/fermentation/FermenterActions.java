package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SwabItem;
import com.renacimiento.survival.SurvivalItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;

/** Qué hace cada objeto al usarlo sobre una tinaja. Solo se llama en el servidor. */
final class FermenterActions {
    static boolean handles(ItemStack stack) {
        return stack.is(Items.BOWL) || stack.is(BiologyContent.SWAB.get()) || stack.has(BiologyContent.SAMPLE.get())
                || waterSpoil(stack) >= 0 || Addition.of(stack) != null;
    }

    static void use(FermenterBlockEntity vessel, ItemStack stack, Player player, InteractionHand hand) {
        Brew brew = vessel.brew();
        if (stack.is(Items.BOWL)) draw(vessel, stack, player, hand);
        else if (stack.is(BiologyContent.SWAB.get())) swab(vessel, stack, player);
        else if (brew.content() == Content.ECHADA) message(player, "echada");
        else if (waterSpoil(stack) >= 0) pour(vessel, stack, player, hand);
        else if (brew.water() == 0) message(player, "sin_agua");
        else if (stack.has(BiologyContent.SAMPLE.get())) inoculate(vessel, stack, player);
        else sweeten(vessel, stack, player, hand);
    }

    /** Contaminación que trae un cuenco de agua, o -1 si no es un cuenco de agua. */
    private static float waterSpoil(ItemStack stack) {
        if (stack.is(SurvivalItems.DIRTY_WATER.get())) return FermentationRules.DIRTY_WATER_SPOIL;
        if (stack.is(SurvivalItems.FILTERED_WATER.get())) return FermentationRules.FILTERED_WATER_SPOIL;
        if (stack.is(SurvivalItems.SAFE_WATER.get())) return FermentationRules.BOILED_WATER_SPOIL;
        return -1;
    }

    private static void pour(FermenterBlockEntity vessel, ItemStack stack, Player player, InteractionHand hand) {
        Brew brew = vessel.brew();
        if (!brew.canAddWater()) {
            message(player, brew.water() >= FermentationRules.MAX_WATER ? "llena" : "fermentando");
            return;
        }
        vessel.setBrew(brew.addWater(waterSpoil(stack)));
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BOWL)));
        sound(vessel, SoundEvents.BUCKET_EMPTY);
        message(player, "agua", vessel.brew().water(), FermentationRules.MAX_WATER);
    }

    private static void sweeten(FermenterBlockEntity vessel, ItemStack stack, Player player, InteractionHand hand) {
        Brew brew = vessel.brew();
        if (brew.content() == Content.VINAGRE) {
            message(player, "ya_vinagre");
            return;
        }
        if (brew.sugar() >= FermentationRules.MAX_SUGAR) {
            message(player, "dulce");
            return;
        }
        Addition addition = Addition.of(stack);
        Component name = stack.getItem().getDescription();
        vessel.setBrew(brew.add(addition.sugar(), addition.yeast(), 0, 0));
        if (stack.is(Items.HONEY_BOTTLE)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
        } else {
            stack.consume(1, player);
        }
        sound(vessel, SoundEvents.DECORATED_POT_HIT);
        message(player, "ingrediente", name);
    }

    private static void inoculate(FermenterBlockEntity vessel, ItemStack stack, Player player) {
        Sample sample = stack.get(BiologyContent.SAMPLE.get());
        // En el vinagre los bastones son bacterias acéticas: ayudan, no ensucian.
        boolean vinegar = sample.type().equals(BrewSamples.VINEGAR);
        int rods = sample.load(Microbes.BACILLI);
        float dirt = (sample.load(Microbes.COCCI) + sample.load(Microbes.MOLD) + (vinegar ? 0 : rods)) / 6f;
        vessel.setBrew(vessel.brew().add(0, sample.load(Microbes.YEAST), vinegar ? rods : 0, dirt));
        stack.consume(1, player);
        sound(vessel, SoundEvents.DECORATED_POT_HIT);
        message(player, "inoculada");
    }

    private static void swab(FermenterBlockEntity vessel, ItemStack stack, Player player) {
        if (vessel.brew().water() == 0) {
            message(player, "vacia");
            return;
        }
        SwabItem.collect(player, stack, BrewSamples.of(vessel.getLevel(), vessel.brew(),
                BuiltInRegistries.ITEM.getKey(BiologyContent.FERMENTER_ITEM.get())));
    }

    /** Con un cuenco vacío: sacar la bebida o el vinagre, o tirar lo echado a perder. */
    private static void draw(FermenterBlockEntity vessel, ItemStack stack, Player player, InteractionHand hand) {
        Brew brew = vessel.brew();
        Content content = brew.content();
        if (content == Content.BEBIDA || content == Content.VINAGRE) {
            ItemStack result = new ItemStack(content == Content.VINAGRE
                    ? BiologyContent.VINEGAR.get() : BiologyContent.FERMENTED_DRINK.get());
            result.set(BiologyContent.BREW.get(), brew.portion());
            vessel.setBrew(brew.removePortion());
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result));
            sound(vessel, SoundEvents.BOTTLE_FILL);
        } else if (content == Content.ECHADA) {
            vessel.setBrew(Brew.EMPTY.withClosed(brew.closed()));
            sound(vessel, SoundEvents.BUCKET_EMPTY);
            message(player, "tirado");
        } else if (content == Content.AGRIO) {
            // Sin alcohol que convertir ya no sube la acidez: hay que añadir algo dulce.
            message(player, brew.alcohol() > 0 ? "agrio" : "flojo");
        } else {
            message(player, content == Content.VACIA ? "vacia" : content == Content.AGUA ? "solo_agua" : "mosto");
        }
    }

    private static void sound(FermenterBlockEntity vessel, SoundEvent sound) {
        vessel.getLevel().playSound(null, vessel.getBlockPos(), sound, SoundSource.BLOCKS, 0.8f, 1.0f);
    }

    private static void message(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message.renacimiento.tinaja_" + key, args), true);
    }

    private FermenterActions() {}
}
