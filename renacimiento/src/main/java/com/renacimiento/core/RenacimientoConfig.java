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

    public static final ModConfigSpec SPEC = BUILDER.build();

    private RenacimientoConfig() {}
}
