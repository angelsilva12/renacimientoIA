package com.renacimiento.biology.sample;

import com.renacimiento.core.ModContent;
import net.minecraft.resources.ResourceLocation;

/** Grupos microbianos. Para añadir uno nuevo basta otro identificador: los datos no cambian de formato. */
public final class Microbes {
    public static final ResourceLocation COCCI = id("cocos");
    public static final ResourceLocation BACILLI = id("bacilos");
    public static final ResourceLocation YEAST = id("levaduras");
    public static final ResourceLocation MOLD = id("mohos");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModContent.MODID, path);
    }

    private Microbes() {}
}
