package com.renacimiento.core;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

public class TabletItem extends Item {
    public TabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerData old = serverPlayer.getData(ModContent.PLAYER_DATA);
            int today = CoreEvents.currentDay(serverPlayer);
            int start = old.startDay() < 0 ? today : old.startDay();
            PlayerData data = new PlayerData(start, old.reads() + 1);
            serverPlayer.setData(ModContent.PLAYER_DATA, data);
            PacketDistributor.sendToPlayer(serverPlayer,
                    new OpenTabletPayload(start, Math.max(0, today - start), data.reads()));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.renacimiento.tablilla_registro.desc").withStyle(ChatFormatting.GRAY));
    }
}
