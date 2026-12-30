package com.renacimiento.biology.fermentation;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FermentationEvents {
    public static void register() {
        NeoForge.EVENT_BUS.addListener(FermentationEvents::onRightClickBlock);
    }

    /** Agachado se tapa y destapa aunque la otra mano esté ocupada; si no, el juego se salta el bloque. */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()
                && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof FermenterBlock) {
            event.setUseBlock(TriState.TRUE);
        }
    }

    private FermentationEvents() {}
}
