package com.renacimiento.survival;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Hidratación 0-20, fatiga 0-100 y segundos de juego sin dormir. Se reinicia al morir. */
public record SurvivalData(float hydration, float fatigue, int awake) {
    public static final SurvivalData FULL = new SurvivalData(20, 0, 0);

    public static final Codec<SurvivalData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("hidratacion").forGetter(SurvivalData::hydration),
            Codec.FLOAT.fieldOf("fatiga").forGetter(SurvivalData::fatigue),
            Codec.INT.fieldOf("segundos_despierto").forGetter(SurvivalData::awake)
    ).apply(i, SurvivalData::new));
}
