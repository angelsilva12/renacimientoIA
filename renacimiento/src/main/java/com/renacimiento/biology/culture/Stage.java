package com.renacimiento.biology.culture;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/** Estados de una placa. La placa vacía es un objeto aparte. */
public enum Stage implements StringRepresentable {
    PREPARADA("preparada"), INOCULADA("inoculada"), INCUBANDO("incubando"),
    DESARROLLADA("desarrollada"), ARRUINADA("arruinada");

    public static final Codec<Stage> CODEC = StringRepresentable.fromEnum(Stage::values);
    private final String name;

    Stage(String name) {
        this.name = name;
    }

    /** Una placa terminada o arruinada ya no cambia. */
    public boolean isActive() {
        return this != DESARROLLADA && this != ARRUINADA;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
