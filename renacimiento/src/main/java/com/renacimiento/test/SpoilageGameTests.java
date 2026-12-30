package com.renacimiento.test;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.culture.CultureRules;
import com.renacimiento.biology.culture.Environment;
import com.renacimiento.biology.microscope.Observation;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleSources;
import com.renacimiento.biology.spoilage.Spoilage;
import com.renacimiento.biology.spoilage.SpoilageRules;
import com.renacimiento.core.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class SpoilageGameTests {
    private static final BlockPos POS = new BlockPos(0, 1, 0);

    private static void check(boolean ok, String message) {
        if (!ok) throw new GameTestAssertException(message);
    }

    private static ItemStack bread(int count, int day) {
        ItemStack stack = new ItemStack(Items.BREAD, count);
        stack.set(BiologyContent.FRESHNESS.get(), SpoilageRules.start(day));
        return stack;
    }

    @GameTest(template = "empty")
    public static void sePasaYCriaMoho(GameTestHelper helper) {
        ItemStack fresh = Spoilage.age(new ItemStack(Items.BREAD, 5), 0, Spoilage.Climate.TEMPLADO);
        check(fresh.is(Items.BREAD) && fresh.has(BiologyContent.FRESHNESS.get()), "El pan nuevo debe quedar fechado");
        ItemStack stale = Spoilage.age(fresh, SpoilageRules.STALE_DAYS, Spoilage.Climate.TEMPLADO);
        check(stale.is(BiologyContent.STALE_BREAD.get()) && stale.getCount() == 5, "Debe estar pasado");
        ItemStack moldy = Spoilage.age(stale, SpoilageRules.MOLDY_POINTS, Spoilage.Climate.TEMPLADO);
        check(moldy.is(BiologyContent.MOLDY_BREAD.get()) && moldy.getCount() == 5, "Debe tener moho");

        ItemStack humid = Spoilage.age(bread(1, 0), 3, Spoilage.Climate.HUMEDO);
        check(humid.is(BiologyContent.MOLDY_BREAD.get()), "Con humedad el moho llega antes");
        ItemStack dry = Spoilage.age(bread(1, 0), 60, Spoilage.Climate.SECO_O_FRIO);
        check(dry.is(BiologyContent.STALE_BREAD.get()), "En seco o frío solo debe ponerse pasado");
        check(Spoilage.age(new ItemStack(Items.STICK), 60, Spoilage.Climate.HUMEDO).is(Items.STICK),
                "Solo se echa a perder el pan");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void inventarioYMontones(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var inventory = player.getInventory();
        inventory.setItem(0, bread(5, 10));
        inventory.setItem(1, new ItemStack(Items.BREAD, 3));
        Spoilage.ageInventory(inventory, 10, Spoilage.Climate.TEMPLADO);
        check(inventory.getItem(0).getCount() == 8 && inventory.getItem(1).isEmpty(),
                "El pan recién llegado no se junta con el del mismo día");
        Spoilage.ageInventory(inventory, 20, Spoilage.Climate.TEMPLADO);
        check(inventory.getItem(0).is(BiologyContent.MOLDY_BREAD.get()) && inventory.getItem(0).getCount() == 8,
                "El pan del inventario no cría moho");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void panGuardadoEnCofre(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS));
        chest.setItem(0, bread(2, 0));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, bread(2, 0));
        var menu = ChestMenu.threeRows(1, player.getInventory(), chest);
        Spoilage.ageContainers(menu, 30, Spoilage.Climate.TEMPLADO);
        check(chest.getItem(0).is(BiologyContent.MOLDY_BREAD.get()), "El pan guardado no cría moho");
        check(player.getInventory().getItem(0).is(Items.BREAD), "Abrir un cofre no debe tocar el inventario");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void panMohosoAlMicroscopio(GameTestHelper helper) {
        var level = helper.getLevel();
        Sample moldy = SampleSources.fromItem(level, new ItemStack(BiologyContent.MOLDY_BREAD.get()));
        Sample stale = SampleSources.fromItem(level, new ItemStack(BiologyContent.STALE_BREAD.get()));
        Sample fresh = SampleSources.fromItem(level, new ItemStack(Items.BREAD));
        check(moldy.type().equals(SampleSources.MOLDY_FOOD) && stale.type().equals(SampleSources.SPOILED_FOOD)
                && fresh.type().equals(SampleSources.FRESH_FOOD), "No se distinguen fresco, pasado y con moho");
        check(Observation.of(moldy).level(Microbes.MOLD) == 3, "No se ven los hilos del moho");

        CultureData culture = CultureData.FRESH.inoculate(moldy).cover();
        Environment ideal = new Environment(22, false, false);
        for (int i = 0; i < 30; i++) culture = CultureRules.advance(culture, ideal, 10);
        check(CultureRules.moldy(culture), "El cultivo del pan con moho debe criar moho");
        helper.succeed();
    }
}
