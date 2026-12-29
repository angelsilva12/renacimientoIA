package com.renacimiento.biology.microscope;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** Cuaderno de observaciones de un jugador, la más reciente primero. */
public record ObservationLog(List<Observation> entries) {
    public static final int MAX = 10;
    public static final ObservationLog EMPTY = new ObservationLog(List.of());

    public static final Codec<ObservationLog> CODEC = RecordCodecBuilder.create(i -> i.group(
            Observation.CODEC.listOf().fieldOf("entradas").forGetter(ObservationLog::entries)
    ).apply(i, ObservationLog::new));

    public ObservationLog {
        entries = List.copyOf(entries);
    }

    /** Repetir una observación la sube al principio en vez de duplicarla. */
    public ObservationLog add(Observation observation) {
        List<Observation> list = new ArrayList<>(entries);
        list.remove(observation);
        list.add(0, observation);
        return new ObservationLog(list.size() > MAX ? list.subList(0, MAX) : list);
    }
}
