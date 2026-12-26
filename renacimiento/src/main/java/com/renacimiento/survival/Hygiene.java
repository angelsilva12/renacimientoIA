package com.renacimiento.survival;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

/** Consecuencias de la mala higiene. */
public final class Hygiene {
    static void register(IEventBus bus) {
        bus.addListener(Hygiene::onStartEating);
        bus.addListener(Hygiene::onHeal);
    }

    /** Con dolor de muelas se come a la mitad de velocidad. */
    public static void slowChewing(LivingEntityUseItemEvent.Start event) {
        ItemStack item = event.getItem();
        if (item.getUseAnimation() == UseAnim.EAT && !(item.getItem() instanceof ChewStickItem)) {
            event.setDuration(event.getDuration() * 2);
        }
    }

    private static void onStartEating(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.getData(SurvivalContent.DATA).mouth() < 30) slowChewing(event);
    }

    private static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        float body = player.getData(SurvivalContent.DATA).body();
        if (body < 30) event.setAmount(event.getAmount() * (body < 10 ? 0.25f : 0.5f));
    }

    private Hygiene() {}
}
