package com.renacimiento.test;

import com.renacimiento.core.ModContent;
import com.renacimiento.core.PlayerData;
import com.renacimiento.survival.SurvivalContent;
import com.renacimiento.survival.SurvivalData;
import com.renacimiento.survival.SurvivalItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class BaseGameTests {
    private static final String[] RECIPES = {"tablilla_registro", "filtro_agua", "tina", "ceniza_horno",
            "ceniza_fogata", "cuenco_lejia", "sebo", "mezcla_jabon", "jabon_horno", "jabon_fogata",
            "agua_potable_horno", "agua_potable_fogata", "ramita_masticar"};

    @GameTest(template = "empty")
    public static void recetasYBotin(GameTestHelper helper) {
        for (String name : RECIPES) {
            var id = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, name);
            if (helper.getLevel().getRecipeManager().byKey(id).isEmpty()) {
                throw new GameTestAssertException("No se cargó la receta " + name);
            }
        }
        var registries = helper.getLevel().getServer().reloadableRegistries();
        for (Block block : new Block[] {SurvivalItems.FILTER.get(), SurvivalItems.BATHTUB.get()}) {
            if (registries.getLootTable(block.getLootTable()) == LootTable.EMPTY) {
                throw new GameTestAssertException("Falta el botín de " + block);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void guardado(GameTestHelper helper) {
        var types = helper.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        if (!types.containsKey(SurvivalContent.DEHYDRATION)) {
            throw new GameTestAssertException("No se cargó el daño por deshidratación");
        }
        var player = new PlayerData(3, 7);
        var playerNbt = PlayerData.CODEC.encodeStart(NbtOps.INSTANCE, player).getOrThrow();
        if (!player.equals(PlayerData.CODEC.parse(NbtOps.INSTANCE, playerNbt).getOrThrow())) {
            throw new GameTestAssertException("Los datos de la tablilla cambian al guardarse");
        }
        var needs = new SurvivalData(4.5f, 72, 1300, 25, 60);
        var needsNbt = SurvivalData.CODEC.encodeStart(NbtOps.INSTANCE, needs).getOrThrow();
        if (!needs.equals(SurvivalData.CODEC.parse(NbtOps.INSTANCE, needsNbt).getOrThrow())) {
            throw new GameTestAssertException("Las necesidades cambian al guardarse");
        }
        var old = new CompoundTag(); // formato guardado por 0.2
        old.putFloat("hidratacion", 8);
        old.putFloat("fatiga", 10);
        old.putInt("segundos_despierto", 100);
        if (SurvivalData.CODEC.parse(NbtOps.INSTANCE, old).getOrThrow().body() != 100) {
            throw new GameTestAssertException("Una partida de 0.2 no carga bien");
        }
        helper.succeed();
    }
}
