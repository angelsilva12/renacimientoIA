package com.renacimiento.biology.microscope;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.renacimiento.biology.culture.CultureData;
import com.renacimiento.biology.culture.CultureRules;
import com.renacimiento.biology.culture.Stage;
import com.renacimiento.biology.sample.Microbes;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.core.ModContent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** Lo que se ve con poco aumento: formas y abundancia de 0 a 3, sin especies. */
public record Observation(boolean culture, ResourceLocation type, ResourceLocation origin, int day,
        Map<ResourceLocation, Integer> levels, boolean contaminated, boolean ruined) {
    public static final List<ResourceLocation> GROUPS =
            List.of(Microbes.COCCI, Microbes.BACILLI, Microbes.YEAST, Microbes.MOLD);
    public static final ResourceLocation CONTROL =
            ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "control");

    public static final Codec<Observation> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("cultivo").forGetter(Observation::culture),
            ResourceLocation.CODEC.fieldOf("tipo").forGetter(Observation::type),
            ResourceLocation.CODEC.fieldOf("origen").forGetter(Observation::origin),
            Codec.INT.fieldOf("dia").forGetter(Observation::day),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).fieldOf("formas").forGetter(Observation::levels),
            Codec.BOOL.optionalFieldOf("contaminada", false).forGetter(Observation::contaminated),
            Codec.BOOL.optionalFieldOf("arruinada", false).forGetter(Observation::ruined)
    ).apply(i, Observation::new));

    public Observation {
        levels = Map.copyOf(levels);
    }

    public int level(ResourceLocation group) {
        return levels.getOrDefault(group, 0);
    }

    /** Carga 0-100 convertida en nada, pocos, bastantes o muchos. */
    private static int loadLevel(int load) {
        return load >= 30 ? 3 : load >= 10 ? 2 : load >= 1 ? 1 : 0;
    }

    public static Observation of(Sample sample) {
        Map<ResourceLocation, Integer> levels = new HashMap<>();
        for (ResourceLocation group : GROUPS) levels.put(group, loadLevel(sample.load(group)));
        return new Observation(false, sample.type(), sample.origin(), sample.day(), levels, false, false);
    }

    /** Devuelve null si la placa todavía no se ha incubado. */
    public static Observation of(CultureData data) {
        Stage stage = data.stage();
        if (stage == Stage.PREPARADA || stage == Stage.INOCULADA) return null;
        boolean ruined = stage == Stage.ARRUINADA;
        Map<ResourceLocation, Integer> levels = new HashMap<>();
        for (ResourceLocation group : GROUPS) {
            levels.put(group, ruined ? 0 : CultureRules.level(data.growth(group)));
        }
        return new Observation(true,
                data.sample().map(Sample::type).orElse(CONTROL),
                data.sample().map(Sample::origin).orElse(CONTROL),
                data.sample().map(Sample::day).orElse(0),
                levels, data.contaminated(), ruined);
    }
}
