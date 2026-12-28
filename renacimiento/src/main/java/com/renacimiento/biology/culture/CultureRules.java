package com.renacimiento.biology.culture;

import com.renacimiento.biology.sample.Microbes;
import java.util.HashMap;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** Reglas deterministas de incubación: mismos datos y mismo ambiente dan el mismo resultado. */
public final class CultureRules {
    public static final int REQUIRED_SECONDS = 300;
    private static final List<ResourceLocation> GROUPS =
            List.of(Microbes.COCCI, Microbes.BACILLI, Microbes.YEAST, Microbes.MOLD);

    public static CultureData advance(CultureData data, Environment env, float seconds) {
        Stage stage = data.stage();
        if (!stage.isActive()) return data;
        int t = env.temperature();
        // La gelatina se ablanda por encima de 30 °C y se licúa; si vuelve a enfriar a tiempo, cuaja.
        float heat = t > 30 ? data.heat() + seconds * (t >= 33 ? 6 : 1) : Math.max(0, data.heat() - seconds);
        if (heat >= 120) {
            return new CultureData(Stage.ARRUINADA, data.sample(), data.seconds(), data.exposure(), heat, t,
                    data.growth());
        }
        if (stage != Stage.INCUBANDO) {
            float exposure = data.exposure() + seconds * (env.rain() ? 2 : 1);
            return new CultureData(stage, data.sample(), 0, exposure, heat, t, data.growth());
        }
        float step = Math.min(seconds, REQUIRED_SECONDS - data.seconds());
        var growth = new HashMap<>(data.growth());
        float light = env.sunlight() ? 0.4f : 1;
        for (ResourceLocation group : GROUPS) {
            float gain = step / 10 * medium(group) * affinity(group, t) * light * load(data, group) / 100;
            if (gain > 0) growth.merge(group, gain, Float::sum);
        }
        float elapsed = data.seconds() + step;
        Stage next = elapsed >= REQUIRED_SECONDS ? Stage.DESARROLLADA : Stage.INCUBANDO;
        return new CultureData(next, data.sample(), elapsed, data.exposure(), heat, t, growth);
    }

    /** La gelatina de hueso es rica en proteína: favorece a las bacterias sobre los hongos. */
    private static float medium(ResourceLocation group) {
        if (group.equals(Microbes.BACILLI)) return 1.2f;
        if (group.equals(Microbes.COCCI)) return 1.0f;
        return group.equals(Microbes.MOLD) ? 0.8f : 0.7f;
    }

    private static float affinity(ResourceLocation group, int t) {
        boolean fungus = group.equals(Microbes.YEAST) || group.equals(Microbes.MOLD);
        if (t < 4 || t > 35) return 0;
        if (t < 15) return fungus ? 0.45f : 0.3f;
        if (t <= 25) return 1;
        return fungus ? 0.5f : 1;
    }

    /** Lo que trae la muestra más lo que cayó del aire (hay 20 s de margen para tapar). */
    private static float load(CultureData data, ResourceLocation group) {
        float load = data.sample().map(sample -> (float) sample.load(group)).orElse(0f);
        float open = Math.max(0, data.exposure() - 20);
        if (group.equals(Microbes.MOLD)) load += Math.min(40, open / 3);
        if (group.equals(Microbes.COCCI)) load += Math.min(20, open / 6);
        return Math.min(100, load);
    }

    /** 0 sin crecimiento, 1 escaso, 2 moderado, 3 abundante. */
    public static int level(float score) {
        return score >= 12 ? 3 : score >= 5 ? 2 : score >= 1 ? 1 : 0;
    }

    public static int overall(CultureData data) {
        int max = 0;
        for (ResourceLocation group : GROUPS) max = Math.max(max, level(data.growth(group)));
        return max;
    }

    public static boolean moldy(CultureData data) {
        int mold = level(data.growth(Microbes.MOLD));
        float bacteria = Math.max(data.growth(Microbes.COCCI), data.growth(Microbes.BACILLI));
        return mold >= 2 || (mold >= 1 && data.growth(Microbes.MOLD) >= bacteria);
    }

    private CultureRules() {}
}
