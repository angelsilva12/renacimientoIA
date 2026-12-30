package com.renacimiento.biology.spoilage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Cuánto lleva guardado un pan: último día revisado, días de edad y puntos de moho. */
public record Freshness(int day, int days, int mold) {
    public static final Codec<Freshness> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("dia").forGetter(Freshness::day),
            Codec.INT.optionalFieldOf("dias", 0).forGetter(Freshness::days),
            Codec.INT.optionalFieldOf("moho", 0).forGetter(Freshness::mold)
    ).apply(i, Freshness::new));
}
