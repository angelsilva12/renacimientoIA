package com.renacimiento.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Datos persistentes por jugador. startDay = -1 significa que aún no ha empezado. */
public record PlayerData(int startDay, int reads) {
    public static final PlayerData EMPTY = new PlayerData(-1, 0);

    public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("dia_inicio").forGetter(PlayerData::startDay),
            Codec.INT.fieldOf("lecturas").forGetter(PlayerData::reads)
    ).apply(i, PlayerData::new));
}
