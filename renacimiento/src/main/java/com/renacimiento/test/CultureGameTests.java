package com.renacimiento.test;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.culture.CultureRules;
import com.renacimiento.biology.culture.Environment;
import com.renacimiento.biology.culture.PlateBlock;
import com.renacimiento.biology.culture.PlateBlockEntity;
import com.renacimiento.biology.culture.Stage;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleSources;
import com.renacimiento.core.ModContent;
import com.renacimiento.survival.SurvivalItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class CultureGameTests {
    private static final BlockPos POS = new BlockPos(0, 1, 0);
    private static final Environment IDEAL = new Environment(22, false, false);

    private static void check(boolean ok, String message) {
        if (!ok) throw new GameTestAssertException(message);
    }

    private static Sample water(GameTestHelper helper, Item bowl) {
        return SampleSources.fromItem(helper.getLevel(), new ItemStack(bowl));
    }

    private static CultureData run(CultureData data, Environment env, int seconds) {
        for (int s = 0; s < seconds; s += 10) data = CultureRules.advance(data, env, 10);
        return data;
    }

    private static CultureData grow(Sample sample, Environment env) {
        return run(CultureData.FRESH.inoculate(sample).cover(), env, 300);
    }

    private static float total(CultureData data) {
        return data.growth().values().stream().reduce(0f, Float::sum);
    }

    private static PlateBlockEntity place(GameTestHelper helper) {
        helper.setBlock(POS, BiologyContent.PLATE.get());
        return (PlateBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS));
    }

    @GameTest(template = "empty")
    public static void fabricacion(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipes = level.getRecipeManager();

        var broth = CraftingInput.of(3, 1, List.of(new ItemStack(Items.BONE), new ItemStack(Items.BONE),
                new ItemStack(SurvivalItems.SAFE_WATER.get())));
        var brothRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, broth, level);
        check(brothRecipe.isPresent(), "No se puede preparar el caldo de huesos");

        var cooking = new SingleRecipeInput(new ItemStack(BiologyContent.BONE_BROTH.get()));
        var gelatin = recipes.getRecipeFor(RecipeType.CAMPFIRE_COOKING, cooking, level);
        check(gelatin.isPresent() && gelatin.get().value().assemble(cooking, level.registryAccess())
                .is(BiologyContent.BONE_GELATIN.get()), "El caldo no cuaja en la fogata");

        var panes = CraftingInput.of(3, 1, List.of(new ItemStack(Items.GLASS_PANE),
                new ItemStack(Items.GLASS_PANE), new ItemStack(Items.GLASS_PANE)));
        var empty = recipes.getRecipeFor(RecipeType.CRAFTING, panes, level);
        check(empty.isPresent() && empty.get().value().assemble(panes, level.registryAccess()).getCount() == 3,
                "Tres cristales no dan tres placas");

        var pour = CraftingInput.of(3, 1, List.of(new ItemStack(BiologyContent.BONE_GELATIN.get()),
                new ItemStack(BiologyContent.EMPTY_PLATE.get()), new ItemStack(BiologyContent.EMPTY_PLATE.get())));
        var prepare = recipes.getRecipeFor(RecipeType.CRAFTING, pour, level);
        check(prepare.isPresent(), "No se pueden preparar las placas");
        ItemStack plates = prepare.get().value().assemble(pour, level.registryAccess());
        check(plates.is(BiologyContent.PLATE_ITEM.get()) && plates.getCount() == 2, "Deben salir dos placas");
        check(prepare.get().value().getRemainingItems(pour).stream().anyMatch(s -> s.is(Items.BOWL)),
                "No se devuelve el cuenco");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void resultadosSegunMuestraYAmbiente(GameTestHelper helper) {
        Sample dirty = water(helper, SurvivalItems.DIRTY_WATER.get());
        CultureData ideal = grow(dirty, IDEAL);
        CultureData filtered = grow(water(helper, SurvivalItems.FILTERED_WATER.get()), IDEAL);
        CultureData boiled = grow(water(helper, SurvivalItems.SAFE_WATER.get()), IDEAL);
        check(ideal.stage() == Stage.DESARROLLADA, "No termina de desarrollarse");
        check(CultureRules.overall(ideal) == 3, "El agua sucia debe dar crecimiento abundante");
        check(CultureRules.overall(filtered) == 2, "El agua filtrada debe dar crecimiento moderado");
        check(CultureRules.overall(boiled) == 0, "El agua hervida no debe mostrar crecimiento");

        CultureData cold = grow(dirty, new Environment(8, false, false));
        CultureData sunny = grow(dirty, new Environment(22, true, false));
        check(total(cold) < total(ideal), "El frío debe frenar el crecimiento");
        check(total(sunny) < total(ideal), "El sol debe frenar el crecimiento");

        CultureData hot = grow(dirty, new Environment(36, false, false));
        check(hot.stage() == Stage.ARRUINADA, "Con 36 °C la gelatina debe derretirse");
        check(grow(dirty, IDEAL).equals(ideal), "El resultado debe ser determinista");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void contaminacionDelAire(GameTestHelper helper) {
        CultureData control = run(CultureData.FRESH.cover(), IDEAL, 300);
        check(!control.contaminated() && CultureRules.overall(control) == 0, "El control limpio no debe crecer");

        CultureData exposed = run(run(CultureData.FRESH, IDEAL, 180).cover(), IDEAL, 300);
        check(exposed.contaminated(), "No se marca la contaminación");
        check(CultureRules.level(exposed.growth(Microbes.MOLD)) >= 1, "Del aire debe entrar moho");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void usoDeLaPlaca(GameTestHelper helper) {
        PlateBlockEntity plate = place(helper);
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        var hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sample = new ItemStack(BiologyContent.SAMPLE_ITEM.get());
        sample.set(BiologyContent.SAMPLE.get(), water(helper, SurvivalItems.DIRTY_WATER.get()));
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);

        helper.getBlockState(POS).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        check(plate.culture().stage() == Stage.INOCULADA, "No se inocula");
        check(player.getMainHandItem().isEmpty(), "La muestra no se gasta");

        helper.getBlockState(POS).useWithoutItem(level, player, hit);
        check(plate.culture().stage() == Stage.INCUBANDO, "No se tapa");
        check(helper.getBlockState(POS).getValue(PlateBlock.STAGE) == Stage.INCUBANDO, "El bloque no cambia");

        plate.advance(IDEAL, 150);
        check(plate.culture().stage() == Stage.INCUBANDO, "El crecimiento no debe ser instantáneo");
        plate.advance(IDEAL, 150);
        check(plate.culture().stage() == Stage.DESARROLLADA, "No llega a desarrollarse");
        check(helper.getBlockState(POS).getValue(PlateBlock.GROWTH) == 3, "No se ve el crecimiento");
        helper.succeed();
    }

    /** Comprueba el tick programado real, sin llamar a la lógica a mano. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void incubaConElTiempo(GameTestHelper helper) {
        PlateBlockEntity plate = place(helper);
        plate.setCulture(CultureData.FRESH.inoculate(water(helper, SurvivalItems.DIRTY_WATER.get())).cover());
        helper.runAfterDelay(230, () -> {
            check(plate.culture().seconds() > 0, "La placa no avanza sola");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void conservaSusDatos(GameTestHelper helper) {
        PlateBlockEntity plate = place(helper);
        plate.setCulture(grow(water(helper, SurvivalItems.DIRTY_WATER.get()), IDEAL));
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        var state = level.getBlockState(abs);

        List<ItemStack> drops = Block.getDrops(state, level, abs, plate);
        check(drops.size() == 1 && drops.get(0).is(BiologyContent.PLATE_ITEM.get()), "No suelta la placa");
        check(plate.culture().equals(drops.get(0).get(BiologyContent.CULTURE.get())),
                "El objeto pierde el cultivo");

        var copy = new PlateBlockEntity(abs, state);
        copy.applyComponentsFromItemStack(drops.get(0));
        check(copy.culture().equals(plate.culture()), "Al recolocarla se pierde el cultivo");

        var tag = plate.saveWithFullMetadata(level.registryAccess());
        var loaded = BlockEntity.loadStatic(abs, state, tag, level.registryAccess());
        check(loaded instanceof PlateBlockEntity other && other.culture().equals(plate.culture()),
                "Al guardar y cargar el mundo se pierde el cultivo");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void temperatura(GameTestHelper helper) {
        place(helper);
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        int base = Environment.at(level, abs).temperature();
        helper.setBlock(POS.east(), Blocks.CAMPFIRE);
        check(Environment.at(level, abs).temperature() > base, "La fogata debe calentar");
        helper.setBlock(POS.east(), Blocks.ICE);
        check(Environment.at(level, abs).temperature() < base, "El hielo debe enfriar");
        helper.setBlock(POS.east(), Blocks.AIR);
        helper.succeed();
    }
}
