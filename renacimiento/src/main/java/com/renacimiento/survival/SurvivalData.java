package com.renacimiento.survival;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Necesidades del jugador. Se reinician al morir. Los valores se recortan solos a su rango. */
public record SurvivalData(float hydration, float fatigue, int awake, float body, float mouth) {
    public static final SurvivalData FULL = new SurvivalData(20, 0, 0, 100, 100);

    // La higiene es opcional para que las partidas de 0.2 sigan cargando.
    public static final Codec<SurvivalData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("hidratacion").forGetter(SurvivalData::hydration),
            Codec.FLOAT.fieldOf("fatiga").forGetter(SurvivalData::fatigue),
            Codec.INT.fieldOf("segundos_despierto").forGetter(SurvivalData::awake),
            Codec.FLOAT.optionalFieldOf("higiene", 100f).forGetter(SurvivalData::body),
            Codec.FLOAT.optionalFieldOf("higiene_bucal", 100f).forGetter(SurvivalData::mouth)
    ).apply(i, SurvivalData::new));

    public SurvivalData {
        hydration = clamp(hydration, 20);
        fatigue = clamp(fatigue, 100);
        body = clamp(body, 100);
        mouth = clamp(mouth, 100);
    }

    private static float clamp(float value, float max) {
        return Math.max(0, Math.min(max, value));
    }

    public SurvivalData addWater(float amount) {
        return new SurvivalData(hydration + amount, fatigue, awake, body, mouth);
    }

    public SurvivalData addFatigue(float amount) {
        return new SurvivalData(hydration, fatigue + amount, awake, body, mouth);
    }

    public SurvivalData addBody(float amount) {
        return new SurvivalData(hydration, fatigue, awake, body + amount, mouth);
    }

    public SurvivalData addMouth(float amount) {
        return new SurvivalData(hydration, fatigue, awake, body, mouth + amount);
    }
}
