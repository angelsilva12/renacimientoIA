package com.renacimiento.test;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleSources;
import com.renacimiento.core.ModContent;
import com.renacimiento.survival.SurvivalItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class BiologyGameTests {
    private static void check(boolean ok, String message) {
        if (!ok) throw new GameTestAssertException(message);
    }

    @GameTest(template = "empty")
    public static void aguaSegunTratamiento(GameTestHelper helper) {
        var level = helper.getLevel();
        int dirty = SampleSources.fromItem(level, new ItemStack(SurvivalItems.DIRTY_WATER.get())).totalLoad();
        int filtered = SampleSources.fromItem(level, new ItemStack(SurvivalItems.FILTERED_WATER.get())).totalLoad();
        int boiled = SampleSources.fromItem(level, new ItemStack(SurvivalItems.SAFE_WATER.get())).totalLoad();
        check(dirty > filtered && filtered > boiled, "Filtrar y hervir no reducen la carga en orden");
        check(boiled <= 5, "El agua hervida conserva demasiados microbios");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void muestraSegunMaterial(GameTestHelper helper) {
        var level = helper.getLevel();
        Sample bread = SampleSources.fromItem(level, new ItemStack(Items.BREAD));
        Sample rotten = SampleSources.fromItem(level, new ItemStack(Items.ROTTEN_FLESH));
        check(bread.type().equals(SampleSources.FRESH_FOOD), "El pan no cuenta como alimento fresco");
        check(rotten.type().equals(SampleSources.SPOILED_FOOD), "La carne podrida no cuenta como deteriorada");
        check(rotten.totalLoad() > bread.totalLoad(), "Lo deteriorado debe tener más microbios");
        check(SampleSources.fromItem(level, new ItemStack(Items.STICK)) == null, "Un palo no es muestreable");

        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, Blocks.DIRT);
        Sample soil = SampleSources.fromBlock(level, helper.absolutePos(pos));
        check(soil != null && soil.type().equals(SampleSources.SOIL), "La tierra no da muestra de tierra");
        helper.setBlock(pos, Blocks.STONE);
        check(SampleSources.fromBlock(level, helper.absolutePos(pos)) == null, "La piedra no debe dar muestra");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recogerYConservar(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BiologyContent.SWAB.get(), 2));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.APPLE));
        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);

        check(player.getMainHandItem().getCount() == 1, "El hisopo no se consumió");
        check(player.getOffhandItem().getCount() == 1, "La manzana no debe gastarse");
        ItemStack taken = player.getInventory().items.stream()
                .filter(stack -> stack.is(BiologyContent.SAMPLE_ITEM.get()))
                .findFirst().orElse(ItemStack.EMPTY);
        Sample sample = taken.get(BiologyContent.SAMPLE.get());
        check(sample != null, "No se creó la muestra");
        check(sample.load(Microbes.YEAST) > sample.load(Microbes.BACILLI), "La fruta debe traer levaduras");

        var registries = helper.getLevel().registryAccess();
        ItemStack reloaded = ItemStack.parse(registries, taken.save(registries)).orElseThrow();
        check(ItemStack.isSameItemSameComponents(taken, reloaded), "La muestra cambia al guardarse");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recetaHisopo(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "hisopo");
        check(helper.getLevel().getRecipeManager().byKey(id).isPresent(), "No se cargó la receta del hisopo");
        helper.succeed();
    }
}
