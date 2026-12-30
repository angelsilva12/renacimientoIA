package com.renacimiento.client;

import com.renacimiento.biology.microscope.OpenMicroscopePayload;
import com.renacimiento.biology.microscope.SyncObservationsPayload;
import com.renacimiento.core.ModContent;
import com.renacimiento.core.OpenTabletPayload;
import com.renacimiento.survival.SyncNeedsPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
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
        NeoForge.EVENT_BUS.addListener(BiologyClient::onTooltip);
        SyncNeedsPayload.clientHandler = SurvivalClient::onSync;
        SyncObservationsPayload.clientHandler = payload -> BiologyClient.log = payload.log();
        OpenMicroscopePayload.clientHandler = payload -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.setScreen(new MicroscopeScreen(payload.observation()));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SPYGLASS_USE, 1.0f));
        };
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        OpenTabletPayload.clientHandler = data -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.setScreen(new TabletScreen(data));
            // Golpe suave de cerámica; solo lo oye quien consulta.
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.DECORATED_POT_HIT, 1.1f));
        };
    }
}
