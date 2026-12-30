package com.renacimiento.biology.fermentation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Lo que hay dentro de una tinaja (o de un cuenco sacado de ella).
 * water: cuencos de líquido; sugar: azúcar sin fermentar; alcohol y acid: grados aproximados;
 * yeast y acetic: población 0-100; spoil: contaminación 0-100 (100 = echado a perder);
 * seconds: tiempo fermentando.
 */
public record Brew(int water, float sugar, float alcohol, float acid, float yeast, float acetic, float spoil,
        float seconds, boolean closed) {
    public static final Brew EMPTY = new Brew(0, 0, 0, 0, 0, 0, 0, 0, false);

    public static final Codec<Brew> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("agua", 0).forGetter(Brew::water),
            Codec.FLOAT.optionalFieldOf("azucar", 0f).forGetter(Brew::sugar),
            Codec.FLOAT.optionalFieldOf("alcohol", 0f).forGetter(Brew::alcohol),
            Codec.FLOAT.optionalFieldOf("acido", 0f).forGetter(Brew::acid),
            Codec.FLOAT.optionalFieldOf("levaduras", 0f).forGetter(Brew::yeast),
            Codec.FLOAT.optionalFieldOf("aceticas", 0f).forGetter(Brew::acetic),
            Codec.FLOAT.optionalFieldOf("contaminacion", 0f).forGetter(Brew::spoil),
            Codec.FLOAT.optionalFieldOf("segundos", 0f).forGetter(Brew::seconds),
            Codec.BOOL.optionalFieldOf("tapada", false).forGetter(Brew::closed)
    ).apply(i, Brew::new));

    public Content content() {
        if (water == 0) return Content.VACIA;
        if (spoil >= 100) return Content.ECHADA;
        if (acid >= FermentationRules.VINEGAR) return Content.VINAGRE;
        if (acid >= 1) return Content.AGRIO;
        if (alcohol >= FermentationRules.DRINKABLE) return Content.BEBIDA;
        return sugar > 0 || alcohol >= 0.5f || acid >= 0.5f ? Content.MOSTO : Content.AGUA;
    }

    /** Vacía o echada a perder ya no cambia sola. */
    public boolean isActive() {
        return water > 0 && spoil < 100;
    }

    /** Solo antes de que empiece a fermentar: después aguaría lo ya hecho. */
    public boolean canAddWater() {
        return water < FermentationRules.MAX_WATER && alcohol < 0.5f && acid < 0.5f && spoil < 100;
    }

    public Brew addWater(float waterSpoil) {
        float mixed = (spoil * water + waterSpoil) / (water + 1);
        return new Brew(water + 1, sugar, alcohol, acid, yeast, acetic, mixed, seconds, closed);
    }

    /** Ingrediente o muestra: nada se echa a perder de golpe, por eso el tope de 99. */
    public Brew add(float moreSugar, float moreYeast, float moreAcetic, float moreSpoil) {
        return new Brew(water, Math.min(FermentationRules.MAX_SUGAR, sugar + moreSugar), alcohol, acid,
                Math.min(100, yeast + moreYeast), Math.min(100, acetic + moreAcetic),
                Math.min(99, spoil + moreSpoil), seconds, closed);
    }

    public Brew withClosed(boolean value) {
        return new Brew(water, sugar, alcohol, acid, yeast, acetic, spoil, seconds, value);
    }

    /** Un cuenco de lo que hay. Se redondea para que cuencos parecidos se apilen. */
    public Brew portion() {
        return new Brew(1, half(sugar / water), half(alcohol), half(acid), tens(yeast), tens(acetic),
                Math.min(90, tens(spoil)), 0, true);
    }

    /** La tinaja tras sacar un cuenco. */
    public Brew removePortion() {
        if (water <= 1) return EMPTY.withClosed(closed);
        return new Brew(water - 1, sugar * (water - 1) / water, alcohol, acid, yeast, acetic, spoil, seconds,
                closed);
    }

    private static float half(float value) {
        return (float) Math.floor(value * 2) / 2;
    }

    private static float tens(float value) {
        return (float) Math.ceil(value / 10) * 10;
    }
}
