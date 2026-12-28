package com.renacimiento.biology.culture;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.renacimiento.biology.sample.Sample;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * Todo lo que una placa recuerda, colocada o en el inventario.
 * seconds: incubación; exposure: tiempo destapada; heat: daño por calor; growth: crecimiento por grupo.
 */
public record CultureData(Stage stage, Optional<Sample> sample, float seconds, float exposure, float heat,
        int temperature, Map<ResourceLocation, Float> growth) {
    public static final CultureData FRESH =
            new CultureData(Stage.PREPARADA, Optional.empty(), 0, 0, 0, 20, Map.of());

    public static final Codec<CultureData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Stage.CODEC.fieldOf("estado").forGetter(CultureData::stage),
            Sample.CODEC.optionalFieldOf("muestra").forGetter(CultureData::sample),
            Codec.FLOAT.optionalFieldOf("segundos", 0f).forGetter(CultureData::seconds),
            Codec.FLOAT.optionalFieldOf("exposicion", 0f).forGetter(CultureData::exposure),
            Codec.FLOAT.optionalFieldOf("calor", 0f).forGetter(CultureData::heat),
            Codec.INT.optionalFieldOf("temperatura", 20).forGetter(CultureData::temperature),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.FLOAT)
                    .optionalFieldOf("crecimiento", Map.of()).forGetter(CultureData::growth)
    ).apply(i, CultureData::new));

    public CultureData {
        growth = Map.copyOf(growth);
    }

    public float growth(ResourceLocation group) {
        return growth.getOrDefault(group, 0f);
    }

    public CultureData inoculate(Sample newSample) {
        return new CultureData(Stage.INOCULADA, Optional.of(newSample), 0, exposure, heat, temperature, growth);
    }

    public CultureData cover() {
        return new CultureData(Stage.INCUBANDO, sample, 0, exposure, heat, temperature, Map.of());
    }

    /** Estuvo destapada lo suficiente como para que entren microbios del aire. */
    public boolean contaminated() {
        return exposure > 30;
    }

    /** Igual que recién fabricada: no hace falta guardar nada en el objeto. */
    public boolean isFresh() {
        return stage == Stage.PREPARADA && exposure <= 20 && heat == 0;
    }
}
