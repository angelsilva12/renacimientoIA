package com.renacimiento.test;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.fermentation.Addition;
import com.renacimiento.biology.fermentation.Brew;
import com.renacimiento.biology.fermentation.BrewSamples;
import com.renacimiento.biology.fermentation.Content;
import com.renacimiento.biology.fermentation.FermentationRules;
import com.renacimiento.biology.fermentation.FermenterBlock;
import com.renacimiento.biology.fermentation.FermenterBlockEntity;
import com.renacimiento.biology.microscope.Observation;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleSources;
import com.renacimiento.core.ModContent;
import com.renacimiento.survival.SurvivalItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class FermentationGameTests {
    private static final BlockPos POS = new BlockPos(0, 1, 0);

    private static void check(boolean ok, String message) {
        if (!ok) throw new GameTestAssertException(message);
    }

    /** Tinaja tapada con un cuenco de agua y manzanas. */
    private static Brew must(float waterSpoil, int apples) {
        Brew brew = Brew.EMPTY.addWater(waterSpoil);
        Addition apple = Addition.of(new ItemStack(Items.APPLE));
        for (int i = 0; i < apples; i++) brew = brew.add(apple.sugar(), apple.yeast(), 0, 0);
        return brew.withClosed(true);
    }

    private static Brew boiled(int apples) {
        return must(FermentationRules.BOILED_WATER_SPOIL, apples);
    }

    private static Brew ferment(Brew brew, int temperature, int seconds) {
        return FermentationRules.advance(brew, temperature, seconds);
    }

    private static FermenterBlockEntity place(GameTestHelper helper) {
        helper.setBlock(POS, BiologyContent.FERMENTER.get());
        return (FermenterBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS));
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.getBlockState(POS).useItemOn(player.getMainHandItem(), helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit(helper));
    }

    @GameTest(template = "empty")
    public static void recetaTinaja(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "tinaja");
        check(helper.getLevel().getRecipeManager().byKey(id).isPresent(), "No se cargó la receta de la tinaja");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void alcoholSegunIngredientesYTiempo(GameTestHelper helper) {
        Brew one = ferment(boiled(1), 22, 900);
        Brew two = ferment(boiled(2), 22, 900);
        check(one.content() == Content.BEBIDA && two.content() == Content.BEBIDA,
                "Agua hervida y fruta deben dar bebida");
        check(two.alcohol() > one.alcohol(), "Más fruta debe dar más alcohol");
        check(ferment(boiled(2), 22, 200).alcohol() < two.alcohol(), "La fermentación no debe ser instantánea");
        Brew plain = Brew.EMPTY.addWater(0).add(4, 0, 0, 0).withClosed(true);
        check(ferment(plain, 22, 900).alcohol() == 0, "Sin levaduras no debe haber alcohol");
        check(ferment(boiled(2), 22, 900).equals(two), "El resultado debe ser determinista");
        check(ferment(boiled(2), 2, 900).alcohol() == 0, "Con 2 °C no debe fermentar");
        check(ferment(boiled(2), 45, 900).yeast() == 0, "El calor debe matar las levaduras");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vinagreNecesitaAire(GameTestHelper helper) {
        Brew drink = ferment(boiled(2), 22, 900);
        Brew covered = ferment(drink, 28, 900);
        check(covered.acid() == 0 && covered.content() == Content.BEBIDA, "Tapada no debe avinagrarse");
        Brew vinegar = ferment(drink.withClosed(false), 28, 900);
        check(vinegar.content() == Content.VINAGRE, "Destapada debe volverse vinagre");
        check(vinegar.alcohol() < drink.alcohol(), "El vinagre se hace a costa del alcohol");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void elAguaImporta(GameTestHelper helper) {
        Brew dirty = must(FermentationRules.DIRTY_WATER_SPOIL, 2);
        Brew filtered = must(FermentationRules.FILTERED_WATER_SPOIL, 2);
        check(ferment(dirty, 22, 900).content() == Content.ECHADA, "El agua sucia debe echarlo a perder");
        check(ferment(filtered, 22, 900).content() == Content.BEBIDA, "El agua filtrada debe servir");
        check(ferment(filtered, 34, 900).content() == Content.ECHADA, "Con calor el agua filtrada no basta");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void usoDeLaTinaja(GameTestHelper helper) {
        FermenterBlockEntity vessel = place(helper);
        var level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        use(helper, player, new ItemStack(SurvivalItems.SAFE_WATER.get()));
        check(vessel.brew().water() == 1, "No entra el agua");
        check(player.getMainHandItem().is(Items.BOWL), "No se devuelve el cuenco");
        use(helper, player, new ItemStack(Items.APPLE, 2));
        check(vessel.brew().sugar() == 3 && player.getMainHandItem().getCount() == 1, "No se añade una manzana");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        helper.getBlockState(POS).useWithoutItem(level, player, hit(helper));
        check(vessel.brew().closed() && helper.getBlockState(POS).getValue(FermenterBlock.CLOSED),
                "Agachado no se tapa");
        player.setShiftKeyDown(false);

        vessel.advance(22, 900);
        check(helper.getBlockState(POS).getValue(FermenterBlock.CONTENT) == Content.BEBIDA,
                "El bloque no muestra la bebida");

        use(helper, player, new ItemStack(Items.BOWL));
        ItemStack drink = player.getMainHandItem();
        check(drink.is(BiologyContent.FERMENTED_DRINK.get()) && drink.has(BiologyContent.BREW.get()),
                "No se saca la bebida");
        check(vessel.brew().water() == 0, "La tinaja debe quedar vacía");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void muestrasDeLaTinaja(GameTestHelper helper) {
        FermenterBlockEntity vessel = place(helper);
        vessel.setBrew(ferment(boiled(2), 22, 900));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(BiologyContent.SWAB.get()));
        Sample sample = player.getInventory().items.stream()
                .map(stack -> stack.get(BiologyContent.SAMPLE.get()))
                .filter(found -> found != null).findFirst().orElse(null);
        check(sample != null && sample.type().equals(BrewSamples.DRINK), "El hisopo no toma muestra de la bebida");
        check(Observation.of(sample).level(Microbes.YEAST) == 3, "Al microscopio deben verse levaduras");

        // Azúcar sin levaduras: una muestra de fruta las siembra.
        vessel.setBrew(Brew.EMPTY.addWater(0).add(4, 0, 0, 0));
        ItemStack fruit = new ItemStack(BiologyContent.SAMPLE_ITEM.get());
        fruit.set(BiologyContent.SAMPLE.get(), SampleSources.fromItem(helper.getLevel(), new ItemStack(Items.APPLE)));
        use(helper, player, fruit);
        check(vessel.brew().yeast() > 0, "La muestra no siembra levaduras");
        check(player.getMainHandItem().isEmpty(), "La muestra no se gasta");

        Brew sour = ferment(ferment(boiled(2), 22, 900).withClosed(false), 28, 900);
        Sample vinegar = BrewSamples.of(helper.getLevel(), sour,
                BuiltInRegistries.ITEM.getKey(BiologyContent.VINEGAR.get()));
        check(vinegar.type().equals(BrewSamples.VINEGAR) && Observation.of(vinegar).level(Microbes.BACILLI) == 3,
                "En el vinagre deben verse bastones");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void tapadaConservaDestapadaDerrama(GameTestHelper helper) {
        FermenterBlockEntity vessel = place(helper);
        vessel.setBrew(ferment(boiled(2), 22, 900));
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        var state = level.getBlockState(abs);

        List<ItemStack> drops = Block.getDrops(state, level, abs, vessel);
        check(drops.size() == 1 && drops.get(0).is(BiologyContent.FERMENTER_ITEM.get()), "No suelta la tinaja");
        check(vessel.brew().equals(drops.get(0).get(BiologyContent.BREW.get())), "Tapada debe conservar lo de dentro");

        var copy = new FermenterBlockEntity(abs, state);
        copy.applyComponentsFromItemStack(drops.get(0));
        check(copy.brew().equals(vessel.brew()), "Al recolocarla se pierde el contenido");

        var tag = vessel.saveWithFullMetadata(level.registryAccess());
        var loaded = BlockEntity.loadStatic(abs, state, tag, level.registryAccess());
        check(loaded instanceof FermenterBlockEntity other && other.brew().equals(vessel.brew()),
                "Al guardar y cargar el mundo se pierde el contenido");

        vessel.setBrew(vessel.brew().withClosed(false));
        List<ItemStack> spilled = Block.getDrops(level.getBlockState(abs), level, abs, vessel);
        check(spilled.size() == 1 && !spilled.get(0).has(BiologyContent.BREW.get()), "Destapada debe derramarse");
        helper.succeed();
    }

    /** Comprueba el tick programado real, sin llamar a la lógica a mano. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void fermentaConElTiempo(GameTestHelper helper) {
        FermenterBlockEntity vessel = place(helper);
        vessel.setBrew(boiled(2));
        helper.runAfterDelay(230, () -> {
            check(vessel.brew().alcohol() > 0, "La tinaja no fermenta sola");
            helper.succeed();
        });
    }
}
