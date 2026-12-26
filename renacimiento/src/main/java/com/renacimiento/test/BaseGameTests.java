package com.renacimiento.test;

import com.renacimiento.core.ModContent;
import com.renacimiento.core.PlayerData;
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
}
