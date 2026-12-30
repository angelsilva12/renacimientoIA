package com.renacimiento.biology.spoilage;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.culture.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Aplica las reglas del pan a objetos, inventarios y cofres. */
public final class Spoilage {
    /** Cuánto moho se acumula por día según dónde está el pan. */
    public enum Climate {
        SECO_O_FRIO(0), TEMPLADO(1), HUMEDO(2);

        final int moldPerDay;

        Climate(int moldPerDay) {
            this.moldPerDay = moldPerDay;
        }
    }

    public static Climate climate(ServerLevel level, BlockPos pos) {
        // Una despensa fría (hielo o nieve al lado, montaña, taiga) frena el moho.
        if (Environment.at(level, pos).temperature() < 15) return Climate.SECO_O_FRIO;
        var biome = level.getBiome(pos);
        if (!biome.value().hasPrecipitation()) return Climate.SECO_O_FRIO;
        boolean humid = biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP) || biome.is(BiomeTags.IS_JUNGLE)
                || level.isRainingAt(pos);
        return humid ? Climate.HUMEDO : Climate.TEMPLADO;
    }

    public static int today(Level level) {
        return (int) (level.getDayTime() / 24000L);
    }

    public static boolean ages(ItemStack stack) {
        return stack.is(Items.BREAD) || stack.is(BiologyContent.STALE_BREAD.get());
    }

    /** Devuelve el mismo montón puesto al día o, si cambió de estado, uno nuevo. */
    public static ItemStack age(ItemStack stack, int today, Climate climate) {
        if (!ages(stack)) return stack;
        Freshness old = stack.get(BiologyContent.FRESHNESS.get());
        Freshness now = old == null
                ? SpoilageRules.start(today) : SpoilageRules.advance(old, today, climate.moldPerDay);
        Item target = SpoilageRules.isMoldy(now) ? BiologyContent.MOLDY_BREAD.get()
                : SpoilageRules.isStale(now) ? BiologyContent.STALE_BREAD.get() : stack.getItem();
        if (target == stack.getItem()) {
            if (!now.equals(old)) stack.set(BiologyContent.FRESHNESS.get(), now);
            return stack;
        }
        ItemStack changed = stack.transmuteCopy(target, stack.getCount());
        // El pan con moho ya no cambia: sin fecha, todos se apilan.
        if (target == BiologyContent.MOLDY_BREAD.get()) changed.remove(BiologyContent.FRESHNESS.get());
        else changed.set(BiologyContent.FRESHNESS.get(), now);
        return changed;
    }

    public static void ageInventory(Inventory inventory, int today, Climate climate) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!ages(stack)) continue;
            boolean arrived = stack.get(BiologyContent.FRESHNESS.get()) == null;
            ItemStack aged = age(stack, today, climate);
            if (aged != stack) inventory.setItem(slot, aged);
            // Solo lo recién llegado o recién cambiado se junta: lo que repartiste tú se queda igual.
            if (arrived || aged != stack) merge(inventory, slot);
        }
    }

    /** Solo cofres, barriles y similares: no toca casillas de crafteo ni de comercio. */
    public static void ageContainers(AbstractContainerMenu menu, int today, Climate climate) {
        for (Slot slot : menu.slots) {
            Container container = slot.container;
            boolean storage = container instanceof BlockEntity || container instanceof CompoundContainer
                    || container instanceof PlayerEnderChestContainer;
            if (!storage || !ages(slot.getItem())) continue;
            ItemStack stack = slot.getItem();
            ItemStack aged = age(stack, today, climate);
            if (aged != stack) slot.set(aged);
            else slot.setChanged();
        }
    }

    private static void merge(Inventory inventory, int from) {
        ItemStack stack = inventory.getItem(from);
        for (int slot = 0; slot < inventory.getContainerSize() && !stack.isEmpty(); slot++) {
            ItemStack other = inventory.getItem(slot);
            if (slot == from || other.isEmpty() || !ItemStack.isSameItemSameComponents(stack, other)) continue;
            int moved = Math.min(stack.getCount(), other.getMaxStackSize() - other.getCount());
            if (moved > 0) {
                other.grow(moved);
                stack.shrink(moved);
            }
        }
        if (stack.isEmpty()) inventory.setItem(from, ItemStack.EMPTY);
        inventory.setChanged();
    }

    private Spoilage() {}
}
