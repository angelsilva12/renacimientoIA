package com.renacimiento.biology.sample;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Datos de una muestra: tipo, procedencia (bioma u objeto), día y carga viable 0-100 por grupo.
 * La carga viaja con la muestra, así que cambiar las tablas no altera muestras ya tomadas.
 */
public record Sample(ResourceLocation type, ResourceLocation origin, int day, Map<ResourceLocation, Integer> microbes) {
    public static final Codec<Sample> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("tipo").forGetter(Sample::type),
            ResourceLocation.CODEC.fieldOf("origen").forGetter(Sample::origin),
            Codec.INT.fieldOf("dia").forGetter(Sample::day),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).fieldOf("microbios").forGetter(Sample::microbes)
    ).apply(i, Sample::new));

    private static final StreamCodec<ByteBuf, Map<ResourceLocation, Integer>> LOADS =
            ByteBufCodecs.map(HashMap::new, ResourceLocation.STREAM_CODEC, ByteBufCodecs.VAR_INT);

    public static final StreamCodec<ByteBuf, Sample> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, Sample::type,
            ResourceLocation.STREAM_CODEC, Sample::origin,
            ByteBufCodecs.VAR_INT, Sample::day,
            LOADS, Sample::microbes,
            Sample::new);

    public Sample {
        microbes = Map.copyOf(microbes);
    }

    public int load(ResourceLocation group) {
        return microbes.getOrDefault(group, 0);
    }

    public int totalLoad() {
        return microbes.values().stream().mapToInt(Integer::intValue).sum();
    }

    public String nameKey() {
        return "sample.renacimiento." + type.getPath();
    }
}
