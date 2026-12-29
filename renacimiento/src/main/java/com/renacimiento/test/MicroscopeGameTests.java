package com.renacimiento.test;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.culture.CultureRules;
import com.renacimiento.biology.culture.Environment;
import com.renacimiento.biology.microscope.Observation;
import com.renacimiento.biology.microscope.ObservationLog;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleSources;
import com.renacimiento.core.ModContent;
import com.renacimiento.survival.SurvivalItems;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class MicroscopeGameTests {
    private static void check(boolean ok, String message) {
        if (!ok) throw new GameTestAssertException(message);
    }

    private static Sample water(GameTestHelper helper, Item bowl) {
        return SampleSources.fromItem(helper.getLevel(), new ItemStack(bowl));
    }

    private static int visible(Observation observation) {
        return observation.levels().values().stream().mapToInt(Integer::intValue).sum();
    }

    private static CultureData grow(Sample sample, int temperature) {
        CultureData data = CultureData.FRESH.inoculate(sample).cover();
        for (int i = 0; i < 30; i++) {
            data = CultureRules.advance(data, new Environment(temperature, false, false), 10);
        }
        return data;
    }

    @GameTest(template = "empty")
    public static void recetaMicroscopio(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "microscopio");
        check(helper.getLevel().getRecipeManager().byKey(id).isPresent(), "No se cargó la receta del microscopio");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aguasSeVenDistintas(GameTestHelper helper) {
        int dirty = visible(Observation.of(water(helper, SurvivalItems.DIRTY_WATER.get())));
        int filtered = visible(Observation.of(water(helper, SurvivalItems.FILTERED_WATER.get())));
        int boiled = visible(Observation.of(water(helper, SurvivalItems.SAFE_WATER.get())));
        check(dirty > filtered && filtered > boiled, "Las tres aguas deben verse distintas");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void cultivosAlMicroscopio(GameTestHelper helper) {
        Sample dirty = water(helper, SurvivalItems.DIRTY_WATER.get());
        check(Observation.of(CultureData.FRESH) == null, "Una placa sin incubar no se puede leer");
        Observation grown = Observation.of(grow(dirty, 22));
        check(grown.culture() && grown.level(Microbes.BACILLI) == 3, "El cultivo debe mostrar muchos bastones");
        Observation melted = Observation.of(grow(dirty, 36));
        check(melted.ruined() && visible(melted) == 0, "Una placa derretida no se puede interpretar");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void cuadernoSeConserva(GameTestHelper helper) {
        ResourceLocation type = SampleSources.DIRTY_WATER;
        ObservationLog log = ObservationLog.EMPTY;
        Observation first = new Observation(false, type, type, 0, Map.of(Microbes.COCCI, 1), false, false);
        log = log.add(first).add(first);
        check(log.entries().size() == 1, "Repetir no debe duplicar");
        for (int day = 1; day <= 12; day++) {
            log = log.add(new Observation(false, type, type, day, Map.of(), false, false));
        }
        check(log.entries().size() == ObservationLog.MAX, "El cuaderno tiene un límite");
        check(log.entries().get(0).day() == 12, "Lo último debe ir primero");
        var nbt = ObservationLog.CODEC.encodeStart(NbtOps.INSTANCE, log).getOrThrow();
        check(log.equals(ObservationLog.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow()),
                "El cuaderno cambia al guardarse");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mirarNoGastaLaMuestra(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, BiologyContent.MICROSCOPE.get());
        BlockPos abs = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sample = new ItemStack(BiologyContent.SAMPLE_ITEM.get());
        sample.set(BiologyContent.SAMPLE.get(), water(helper, SurvivalItems.DIRTY_WATER.get()));
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);
        var result = helper.getBlockState(pos).useItemOn(sample, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit);
        check(result.consumesAction(), "El microscopio no acepta la muestra");
        check(player.getMainHandItem().getCount() == 1, "La muestra no debe gastarse");
        helper.succeed();
    }
}
