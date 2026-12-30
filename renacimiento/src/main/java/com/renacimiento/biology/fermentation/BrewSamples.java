package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.biology.sample.SampleSources;
import com.renacimiento.core.ModContent;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** La muestra que sale de una tinaja o de un cuenco: lo que luego enseña el microscopio. */
public final class BrewSamples {
    public static final ResourceLocation MUST = id("mosto");
    public static final ResourceLocation DRINK = id("bebida_fermentada");
    public static final ResourceLocation VINEGAR = id("vinagre");
    public static final ResourceLocation SPOILED = id("brebaje_echado");

    public static Sample of(Level level, Brew brew, ResourceLocation origin) {
        float spoil = brew.spoil();
        ResourceLocation type = switch (brew.content()) {
            case BEBIDA -> DRINK;
            case AGRIO, VINAGRE -> VINEGAR;
            case ECHADA -> SPOILED;
            case MOSTO -> MUST;
            // Solo agua: según lo sucia que esté.
            case AGUA, VACIA -> spoil >= 30 ? SampleSources.DIRTY_WATER
                    : spoil > 0 ? SampleSources.FILTERED_WATER : SampleSources.BOILED_WATER;
        };
        // El ácido apaga las levaduras; las bacterias acéticas se ven como bastones.
        float yeast = brew.acid() >= FermentationRules.VINEGAR ? brew.yeast() * 0.2f : brew.yeast();
        return new Sample(type, origin, (int) (level.getDayTime() / 24000L), Map.of(
                Microbes.COCCI, Math.round(spoil * 0.5f),
                Microbes.BACILLI, Math.round(Math.max(brew.acetic(), spoil * 0.7f)),
                Microbes.YEAST, Math.round(yeast),
                Microbes.MOLD, Math.round(spoil * 0.3f)));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModContent.MODID, path);
    }

    private BrewSamples() {}
}
