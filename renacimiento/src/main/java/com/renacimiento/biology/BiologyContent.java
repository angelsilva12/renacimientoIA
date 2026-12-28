package com.renacimiento.biology;

import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.culture.PlateBlock;
import com.renacimiento.biology.culture.PlateBlockEntity;
import com.renacimiento.biology.culture.PlateItem;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleItem;
import com.renacimiento.biology.sample.SwabItem;
import com.renacimiento.core.ModContent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registro del contenido biológico. */
public final class BiologyContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModContent.MODID);
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ModContent.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Sample>> SAMPLE =
            COMPONENTS.registerComponentType("muestra",
                    builder -> builder.persistent(Sample.CODEC).networkSynchronized(Sample.STREAM_CODEC));

    public static final DeferredItem<SwabItem> SWAB =
            ITEMS.register("hisopo", () -> new SwabItem(new Item.Properties()));
    public static final DeferredItem<SampleItem> SAMPLE_ITEM =
            ITEMS.register("muestra", () -> new SampleItem(new Item.Properties().stacksTo(16)));

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ModContent.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ModContent.MODID);

    public static final DeferredBlock<PlateBlock> PLATE = BLOCKS.register("placa_cultivo",
            () -> new PlateBlock(BlockBehaviour.Properties.of().strength(0.2f).sound(SoundType.GLASS).noOcclusion()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlateBlockEntity>> PLATE_ENTITY =
            BLOCK_ENTITIES.register("placa_cultivo",
                    () -> BlockEntityType.Builder.of(PlateBlockEntity::new, PLATE.get()).build(null));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CultureData>> CULTURE =
            COMPONENTS.registerComponentType("cultivo", builder -> builder.persistent(CultureData.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(CultureData.CODEC)));

    public static final DeferredItem<Item> BONE_BROTH =
            ITEMS.register("caldo_huesos", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> BONE_GELATIN = ITEMS.register("gelatina_hueso",
            () -> new Item(new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL)));
    public static final DeferredItem<Item> EMPTY_PLATE =
            ITEMS.register("placa_vacia", () -> new Item(new Item.Properties()));
    public static final DeferredItem<PlateItem> PLATE_ITEM = ITEMS.register("placa_cultivo",
            () -> new PlateItem(PLATE.get(), new Item.Properties().stacksTo(16)));

    private static void fillTab(BuildCreativeModeTabContentsEvent event) {
        var tab = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "principal");
        if (!event.getTabKey().location().equals(tab)) return;
        event.accept(SWAB.get());
        event.accept(BONE_BROTH.get());
        event.accept(BONE_GELATIN.get());
        event.accept(EMPTY_PLATE.get());
        event.accept(PLATE_ITEM.get());
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(BiologyContent::fillTab);
    }

    private BiologyContent() {}
}
