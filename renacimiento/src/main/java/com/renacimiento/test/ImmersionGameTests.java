package com.renacimiento.test;

import com.renacimiento.core.ModContent;
import com.renacimiento.survival.FilterBlock;
import com.renacimiento.survival.SurvivalItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** La ambientación no debe cambiar cómo funciona el filtro. */
@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class ImmersionGameTests {
    private static void check(boolean ok, String message) {
        if (!ok) throw new GameTestAssertException(message);
    }

    @GameTest(template = "empty")
    public static void filtroFuncionaIgual(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, SurvivalItems.FILTER.get());
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SurvivalItems.DIRTY_WATER.get()));
        helper.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        check(player.getMainHandItem().is(SurvivalItems.FILTERED_WATER.get()), "El filtro ya no filtra");
        check(helper.getBlockState(pos).getValue(FilterBlock.CHARGE) == 7, "El filtro ya no se gasta");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHARCOAL));
        helper.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        check(helper.getBlockState(pos).getValue(FilterBlock.CHARGE) == 8, "El filtro ya no se recarga");
        check(player.getMainHandItem().isEmpty(), "El carbón no se gasta");
        helper.succeed();
    }
}
