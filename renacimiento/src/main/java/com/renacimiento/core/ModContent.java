package com.renacimiento.core;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Registro central de contenido. */
public final class ModContent {
    public static final String MODID = "renacimiento";

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    public static final DeferredItem<Item> TABLET = ITEMS.register("tablilla_registro",
            () -> new TabletItem(new Item.Properties().stacksTo(1)));

    public static final Supplier<AttachmentType<PlayerData>> PLAYER_DATA = ATTACHMENTS.register("datos_jugador",
            () -> AttachmentType.builder(() -> PlayerData.EMPTY)
                    .serialize(PlayerData.CODEC)
                    .copyOnDeath()
                    .build());

    static {
        TABS.register("principal", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.renacimiento"))
                .icon(() -> new ItemStack(TABLET.get()))
                .displayItems((params, output) -> output.accept(TABLET.get()))
                .build());
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        ATTACHMENTS.register(modBus);
    }

    private ModContent() {}
}
