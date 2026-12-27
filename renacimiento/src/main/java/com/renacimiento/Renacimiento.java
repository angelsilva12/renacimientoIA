package com.renacimiento;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.core.CoreEvents;
import com.renacimiento.core.ModContent;
import com.renacimiento.core.OpenTabletPayload;
import com.renacimiento.core.RenacimientoConfig;
import com.renacimiento.survival.SurvivalContent;
import com.renacimiento.survival.SurvivalEvents;
import com.renacimiento.survival.SurvivalItems;
import com.renacimiento.survival.SurvivalNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(ModContent.MODID)
public class Renacimiento {
    public Renacimiento(IEventBus modBus, ModContainer container) {
        ModContent.register(modBus);
        modBus.addListener(OpenTabletPayload::register);
        container.registerConfig(ModConfig.Type.COMMON, RenacimientoConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(CoreEvents::onLogin);
        SurvivalContent.register(modBus);
        SurvivalItems.register(modBus);
        BiologyContent.register(modBus);
        modBus.addListener(SurvivalNetwork::register);
        SurvivalEvents.register(NeoForge.EVENT_BUS);
    }
}
