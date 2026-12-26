package com.renacimiento.survival;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.renacimiento.core.ModContent;
import com.renacimiento.core.RenacimientoConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class SurvivalEvents {
    private static final Map<UUID, Vec3> LAST_POS = new HashMap<>();
    private static final ResourceLocation FATIGUE_ID =
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "fatiga");

    public static void register(IEventBus bus) {
        bus.addListener(SurvivalEvents::onTick);
        bus.addListener(SurvivalEvents::onSleepFinished);
        bus.addListener(SurvivalEvents::onBreak);
        bus.addListener(SurvivalEvents::onFinishUsing);
        bus.addListener(SurvivalEvents::onUseItem);
        bus.addListener(SurvivalEvents::onCommands);
    }

    /** Se ejecuta una vez por segundo. */
    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        if (player.isCreative() || player.isSpectator()) {
            setPenalty(player, 0, 0);
            return;
        }
        if (!player.isAlive()) return;

        SurvivalData data = player.getData(SurvivalContent.DATA);
        ServerLevel level = player.serverLevel();
        Vec3 last = LAST_POS.put(player.getUUID(), player.position());
        boolean still = last != null && last.distanceToSqr(player.position()) < 0.01;
        boolean effort = player.isSprinting() || player.isSwimming();

        float loss = 0.012f;
        if (effort) loss *= 2.5f;
        if (level.dimensionType().ultraWarm()) loss *= 2.5f;
        else if (level.getBiome(player.blockPosition()).value().getBaseTemperature() > 0.9f) loss *= 1.75f;
        float water = level.getDifficulty() == Difficulty.PEACEFUL
                ? data.hydration() + 1
                : data.hydration() - loss * RenacimientoConfig.THIRST_RATE.get().floatValue();
        water = Math.max(0, Math.min(20, water));

        int awake = data.awake() + 1;
        int days = awake / 1200;
        float fatigue = data.fatigue();
        if (player.isSleeping()) {
            fatigue -= 2;
        } else {
            if (player.isCrouching() && still) fatigue -= 0.3f;
            else fatigue += (0.03f * (1 + days) + (effort ? 0.2f : 0))
                    * RenacimientoConfig.FATIGUE_RATE.get().floatValue();
            // Sin dormir hay un mínimo de fatiga que el descanso no quita.
            fatigue = Math.max(fatigue, Math.min(60, days * 20));
        }
        fatigue = Math.max(0, Math.min(100, fatigue));
        player.setData(SurvivalContent.DATA, new SurvivalData(water, fatigue, awake));

        if (player.isSprinting()) player.causeFoodExhaustion(0.2f);
        if (fatigue >= 70) player.causeFoodExhaustion(0.05f);
        if (fatigue >= 90) setPenalty(player, -0.25, -0.40);
        else if (fatigue >= 70) setPenalty(player, -0.10, -0.20);
        else setPenalty(player, 0, 0);

        if (water <= 0 && player.tickCount % 80 == 0) dehydrate(player, level);
        PacketDistributor.sendToPlayer(player, new SyncNeedsPayload(water, fatigue, days));
    }

    /** Mismos límites que el hambre vanilla según la dificultad. */
    private static void dehydrate(ServerPlayer player, ServerLevel level) {
        Difficulty difficulty = level.getDifficulty();
        float health = player.getHealth();
        if (health > 10 || difficulty == Difficulty.HARD || (health > 1 && difficulty == Difficulty.NORMAL)) {
            var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(SurvivalContent.DEHYDRATION);
            player.hurt(new DamageSource(type), 1.0f);
        }
    }

    private static void setPenalty(ServerPlayer player, double speed, double mining) {
        modify(player.getAttribute(Attributes.MOVEMENT_SPEED), speed);
        modify(player.getAttribute(Attributes.BLOCK_BREAK_SPEED), mining);
    }

    private static void modify(AttributeInstance attribute, double amount) {
        if (attribute == null) return;
        attribute.removeModifier(FATIGUE_ID);
        if (amount != 0) attribute.addTransientModifier(new AttributeModifier(
                FATIGUE_ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (ServerPlayer player : level.players()) {
            if (!player.isSleepingLongEnough()) continue;
            SurvivalData data = player.getData(SurvivalContent.DATA);
            player.setData(SurvivalContent.DATA,
                    new SurvivalData(data.hydration(), Math.max(0, data.fatigue() - 70), 0));
        }
    }

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) return;
        SurvivalData data = player.getData(SurvivalContent.DATA);
        player.setData(SurvivalContent.DATA,
                new SurvivalData(data.hydration(), Math.min(100, data.fatigue() + 0.1f), data.awake()));
        player.causeFoodExhaustion(0.02f);
    }

    private static void onFinishUsing(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getItem();
        float water = 0;
        if (stack.is(Items.POTION) || stack.is(Items.MILK_BUCKET)) water = 6;
        else if (stack.is(Items.MUSHROOM_STEW) || stack.is(Items.RABBIT_STEW)
                || stack.is(Items.BEETROOT_SOUP) || stack.is(Items.SUSPICIOUS_STEW)) water = 4;
        else if (stack.is(Items.MELON_SLICE)) water = 2;
        else if (stack.is(Items.APPLE) || stack.is(Items.SWEET_BERRIES)) water = 1;
        if (water > 0) Drinking.add(player, water);
    }

    private static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getItemStack().is(Items.BOWL)
                && Drinking.fromWater(player, 5)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("renacimiento")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("necesidades")
                        .then(Commands.argument("hidratacion", IntegerArgumentType.integer(0, 20))
                                .then(Commands.argument("fatiga", IntegerArgumentType.integer(0, 100))
                                        .executes(context -> {
                                            ServerPlayer player = context.getSource().getPlayerOrException();
                                            SurvivalData data = player.getData(SurvivalContent.DATA);
                                            player.setData(SurvivalContent.DATA, new SurvivalData(
                                                    IntegerArgumentType.getInteger(context, "hidratacion"),
                                                    IntegerArgumentType.getInteger(context, "fatiga"),
                                                    data.awake()));
                                            return 1;
                                        })))));
    }

    private SurvivalEvents() {}
}
