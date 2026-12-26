package com.renacimiento.client;

import com.renacimiento.core.ModContent;
import com.renacimiento.core.OpenTabletPayload;
import com.renacimiento.survival.SyncNeedsPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ModContent.MODID, dist = Dist.CLIENT)
public class RenacimientoClient {
    public RenacimientoClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(SurvivalClient::registerHud);
        NeoForge.EVENT_BUS.addListener(SurvivalClient::onEmptyClick);
        NeoForge.EVENT_BUS.addListener(SurvivalClient::onBlockClick);
        NeoForge.EVENT_BUS.addListener(SurvivalClient::onStartEating);
        SyncNeedsPayload.clientHandler = data -> SurvivalClient.state = data;
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        OpenTabletPayload.clientHandler = data -> Minecraft.getInstance().setScreen(new TabletScreen(data));
    }
}
