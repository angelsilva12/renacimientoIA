package com.renacimiento.client;

import com.renacimiento.core.ModContent;
import com.renacimiento.core.OpenTabletPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ModContent.MODID, dist = Dist.CLIENT)
public class RenacimientoClient {
    public RenacimientoClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        OpenTabletPayload.clientHandler = data -> Minecraft.getInstance().setScreen(new TabletScreen(data));
    }
}
