package com.renacimiento.test;

import com.renacimiento.core.ModContent;
import com.renacimiento.core.PlayerData;
import com.renacimiento.survival.SurvivalContent;
import com.renacimiento.survival.SurvivalData;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModContent.MODID)
@PrefixGameTestTemplate(false)
public class BaseGameTests {
    @GameTest(template = "empty")
    public static void recetaYGuardado(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "tablilla_registro");
        if (helper.getLevel().getRecipeManager().byKey(id).isEmpty()) {
            throw new GameTestAssertException("No se cargó la receta de la tablilla");
        }
        var data = new PlayerData(3, 7);
        var nbt = PlayerData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        if (!data.equals(PlayerData.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow())) {
            throw new GameTestAssertException("Los datos cambian al guardarse y leerse");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void supervivencia(GameTestHelper helper) {
        var types = helper.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        if (!types.containsKey(SurvivalContent.DEHYDRATION)) {
            throw new GameTestAssertException("No se cargó el daño por deshidratación");
        }
        var data = new SurvivalData(4.5f, 72, 1300);
        var nbt = SurvivalData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        if (!data.equals(SurvivalData.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow())) {
            throw new GameTestAssertException("Las necesidades cambian al guardarse y leerse");
        }
        helper.succeed();
    }
}
