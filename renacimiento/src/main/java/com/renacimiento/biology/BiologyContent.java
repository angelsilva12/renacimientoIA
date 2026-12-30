package com.renacimiento.biology;

import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.culture.PlateBlock;
import com.renacimiento.biology.culture.PlateBlockEntity;
import com.renacimiento.biology.culture.PlateItem;
import com.renacimiento.biology.fermentation.Brew;
import com.renacimiento.biology.fermentation.FermentationEvents;
import com.renacimiento.biology.fermentation.FermenterBlock;
import com.renacimiento.biology.fermentation.FermenterBlockEntity;
import com.renacimiento.biology.fermentation.FermenterItem;
import com.renacimiento.biology.fermentation.LiquorItem;
import com.renacimiento.biology.microscope.MicroscopeBlock;
import com.renacimiento.biology.microscope.MicroscopeEvents;
import com.renacimiento.biology.microscope.ObservationLog;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleItem;
import com.renacimiento.biology.sample.SwabItem;
import com.renacimiento.biology.spoilage.Freshness;
import com.renacimiento.biology.spoilage.SpoilageEvents;
import com.renacimiento.core.ModContent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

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

    public static final DeferredBlock<MicroscopeBlock> MICROSCOPE = BLOCKS.register("microscopio",
            () -> new MicroscopeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.5f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredItem<BlockItem> MICROSCOPE_ITEM = ITEMS.registerSimpleBlockItem(MICROSCOPE);

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModContent.MODID);
    /** El cuaderno es conocimiento: se conserva al morir. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ObservationLog>> OBSERVATIONS =
            ATTACHMENTS.register("observaciones", () -> AttachmentType.builder(() -> ObservationLog.EMPTY)
                    .serialize(ObservationLog.CODEC).copyOnDeath().build());

    // Fase D: tinaja de fermentación y pan que se echa a perder.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Brew>> BREW =
            COMPONENTS.registerComponentType("fermento", builder -> builder.persistent(Brew.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(Brew.CODEC)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Freshness>> FRESHNESS =
            COMPONENTS.registerComponentType("frescura", builder -> builder.persistent(Freshness.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(Freshness.CODEC)));

    public static final DeferredBlock<FermenterBlock> FERMENTER = BLOCKS.register("tinaja",
            () -> new FermenterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.0f).sound(SoundType.STONE).noOcclusion()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FermenterBlockEntity>> FERMENTER_ENTITY =
            BLOCK_ENTITIES.register("tinaja",
                    () -> BlockEntityType.Builder.of(FermenterBlockEntity::new, FERMENTER.get()).build(null));
    public static final DeferredItem<FermenterItem> FERMENTER_ITEM = ITEMS.register("tinaja",
            () -> new FermenterItem(FERMENTER.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<LiquorItem> FERMENTED_DRINK = ITEMS.register("cuenco_bebida_fermentada",
            () -> new LiquorItem(new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL)));
    public static final DeferredItem<LiquorItem> VINEGAR = ITEMS.register("cuenco_vinagre",
            () -> new LiquorItem(new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL)));

    public static final DeferredItem<Item> STALE_BREAD = ITEMS.register("pan_pasado",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(3).saturationModifier(0.3f)
                    .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 300), 0.1f)
                    .build())));
    public static final DeferredItem<Item> MOLDY_BREAD = ITEMS.register("pan_mohoso",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(2).saturationModifier(0.1f)
                    .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600), 0.8f)
                    .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 200), 0.8f)
                    .build())));

    private static void fillTab(BuildCreativeModeTabContentsEvent event) {
        var tab = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "principal");
        if (!event.getTabKey().location().equals(tab)) return;
        event.accept(SWAB.get());
        event.accept(BONE_BROTH.get());
        event.accept(BONE_GELATIN.get());
        event.accept(EMPTY_PLATE.get());
        event.accept(PLATE_ITEM.get());
        event.accept(MICROSCOPE_ITEM.get());
        event.accept(FERMENTER_ITEM.get());
        event.accept(FERMENTED_DRINK.get());
        event.accept(VINEGAR.get());
        event.accept(STALE_BREAD.get());
        event.accept(MOLDY_BREAD.get());
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ATTACHMENTS.register(modBus);
        MicroscopeEvents.register(modBus);
        FermentationEvents.register();
        SpoilageEvents.register();
        ITEMS.register(modBus);
        modBus.addListener(BiologyContent::fillTab);
    }

    private BiologyContent() {}
}
