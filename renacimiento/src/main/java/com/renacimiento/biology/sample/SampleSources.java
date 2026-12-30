package com.renacimiento.biology.sample;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.fermentation.Brew;
import com.renacimiento.biology.fermentation.BrewSamples;
import com.renacimiento.core.ModContent;
import com.renacimiento.survival.SurvivalItems;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;

/** Reglas deterministas: qué muestra sale de cada material y con cuántos microbios viables. */
public final class SampleSources {
    public static final ResourceLocation DIRTY_WATER = id("agua_sucia");
    public static final ResourceLocation FILTERED_WATER = id("agua_filtrada");
    public static final ResourceLocation BOILED_WATER = id("agua_hervida");
    public static final ResourceLocation SOIL = id("tierra");
    public static final ResourceLocation FRESH_FOOD = id("alimento_fresco");
    public static final ResourceLocation SPOILED_FOOD = id("alimento_deteriorado");
    public static final ResourceLocation MOLDY_FOOD = id("alimento_mohoso");

    private static final TagKey<Item> SPOILED = TagKey.create(Registries.ITEM, id("alimentos_deteriorados"));
    public static final TagKey<Item> FRUITS = TagKey.create(Registries.ITEM, id("frutas"));

    /** Agua tomada directamente de una fuente. */
    public static Sample fromWater(Level level, BlockPos pos) {
        var biome = level.getBiome(pos);
        boolean swamp = biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP);
        return swamp
                ? sample(level, DIRTY_WATER, biomeId(level, pos), 45, 80, 8, 15)
                : sample(level, DIRTY_WATER, biomeId(level, pos), 30, 55, 5, 10);
    }

    /** Tierra; null si el bloque no es de tipo tierra. */
    public static Sample fromBlock(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(BlockTags.DIRT)) return null;
        return sample(level, SOIL, biomeId(level, pos), 30, 70, 15, 50);
    }

    /** Cuencos de agua, alimentos y fermentos; null si el objeto no se puede muestrear. */
    public static Sample fromItem(Level level, ItemStack stack) {
        if (stack.isEmpty()) return null;
        ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (stack.is(SurvivalItems.DIRTY_WATER.get())) return sample(level, DIRTY_WATER, item, 30, 55, 5, 10);
        if (stack.is(SurvivalItems.FILTERED_WATER.get())) return sample(level, FILTERED_WATER, item, 9, 17, 2, 3);
        // Hervir no esteriliza: algunas esporas de bacilos sobreviven.
        if (stack.is(SurvivalItems.SAFE_WATER.get())) return sample(level, BOILED_WATER, item, 0, 2, 0, 0);
        Brew brew = stack.get(BiologyContent.BREW.get());
        if (brew != null) return BrewSamples.of(level, brew, item);
        // El pan con moho trae sobre todo hongos (va antes que la etiqueta de deteriorados).
        if (stack.is(BiologyContent.MOLDY_BREAD.get())) return sample(level, MOLDY_FOOD, item, 15, 20, 5, 90);
        if (stack.is(SPOILED)) return sample(level, SPOILED_FOOD, item, 50, 70, 20, 40);
        if (!stack.has(DataComponents.FOOD)) return null;
        // La piel de la fruta trae levaduras silvestres.
        return sample(level, FRESH_FOOD, item, 8, 8, stack.is(FRUITS) ? 45 : 10, 5);
    }

    private static Sample sample(Level level, ResourceLocation type, ResourceLocation origin,
            int cocci, int bacilli, int yeast, int mold) {
        return new Sample(type, origin, (int) (level.getDayTime() / 24000L), Map.of(
                Microbes.COCCI, cocci, Microbes.BACILLI, bacilli,
                Microbes.YEAST, yeast, Microbes.MOLD, mold));
    }

    private static ResourceLocation biomeId(Level level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().map(ResourceKey::location).orElse(id("desconocido"));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModContent.MODID, path);
    }

    private SampleSources() {}
}
