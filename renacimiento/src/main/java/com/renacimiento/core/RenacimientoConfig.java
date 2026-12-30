package com.renacimiento.core;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RenacimientoConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue GIVE_TABLET = BUILDER
            .comment("Entregar la Tablilla de registro al entrar por primera vez a un mundo")
            .define("entregarTablillaAlEntrar", true);

    public static final ModConfigSpec.DoubleValue THIRST_RATE = BUILDER
            .comment("Multiplicador de la sed")
            .defineInRange("ritmoSed", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue FATIGUE_RATE = BUILDER
            .comment("Multiplicador de la fatiga")
            .defineInRange("ritmoFatiga", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue HYGIENE_RATE = BUILDER
            .comment("Multiplicador de la pérdida de higiene")
            .defineInRange("ritmoHigiene", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue WATER_RISK = BUILDER
            .comment("Probabilidad de malestar al beber un cuenco de agua sucia")
            .defineInRange("riesgoAguaSucia", 0.35, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue INCUBATION_RATE = BUILDER
            .comment("Velocidad de la incubación (10 = diez veces más rápida, para probar)")
            .defineInRange("ritmoIncubacion", 1.0, 0.1, 100.0);

    public static final ModConfigSpec.DoubleValue FERMENTATION_RATE = BUILDER
            .comment("Velocidad de la fermentación (10 = diez veces más rápida, para probar)")
            .defineInRange("ritmoFermentacion", 1.0, 0.1, 100.0);

    public static final ModConfigSpec.BooleanValue FOOD_SPOILAGE = BUILDER
            .comment("El pan guardado se pone pasado y puede criar moho")
            .define("deterioroAlimentos", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private RenacimientoConfig() {}
}
