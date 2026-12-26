package com.renacimiento.survival;

import com.renacimiento.core.ModContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SurvivalItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModContent.MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ModContent.MODID);
    private static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "principal"));

    public static final DeferredBlock<FilterBlock> FILTER =
            BLOCKS.register("filtro_agua", () -> new FilterBlock(wood()));
    public static final DeferredBlock<BathtubBlock> BATHTUB =
            BLOCKS.register("tina", () -> new BathtubBlock(wood().noOcclusion()));

    static {
        ITEMS.registerSimpleBlockItem(FILTER);
        ITEMS.registerSimpleBlockItem(BATHTUB);
    }

    public static final DeferredItem<WaterBowlItem> DIRTY_WATER = water("cuenco_agua_sucia", WaterQuality.DIRTY);
    public static final DeferredItem<WaterBowlItem> FILTERED_WATER = water("cuenco_agua_filtrada", WaterQuality.FILTERED);
    public static final DeferredItem<WaterBowlItem> SAFE_WATER = water("cuenco_agua_potable", WaterQuality.SAFE);
    public static final DeferredItem<Item> ASH = ITEMS.registerSimpleItem("ceniza");
    public static final DeferredItem<Item> LYE = ITEMS.register("cuenco_lejia",
            () -> new Item(new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL)));
    public static final DeferredItem<Item> TALLOW = ITEMS.registerSimpleItem("sebo");
    public static final DeferredItem<Item> SOAP_MIX = ITEMS.registerSimpleItem("mezcla_jabon");
    public static final DeferredItem<SoapItem> SOAP =
            ITEMS.register("jabon", () -> new SoapItem(new Item.Properties().durability(8)));
    public static final DeferredItem<ChewStickItem> CHEW_STICK =
            ITEMS.register("ramita_masticar", () -> new ChewStickItem(new Item.Properties()));

    private static DeferredItem<WaterBowlItem> water(String name, WaterQuality quality) {
        return ITEMS.register(name, () -> new WaterBowlItem(quality, new Item.Properties().stacksTo(16)));
    }

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD);
    }

    private static void fillTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == TAB) ITEMS.getEntries().forEach(entry -> event.accept(entry.get()));
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(SurvivalItems::fillTab);
    }

    private SurvivalItems() {}
}
