package com.renacimiento.core;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RenacimientoConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue GIVE_TABLET = BUILDER
            .comment("Entregar la Tablilla de registro al entrar por primera vez a un mundo")
            .define("entregarTablillaAlEntrar", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private RenacimientoConfig() {}
}
