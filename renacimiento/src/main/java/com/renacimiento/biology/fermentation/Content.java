package com.renacimiento.biology.fermentation;

import net.minecraft.util.StringRepresentable;

/** Lo que hay en una tinaja, a grandes rasgos. Decide su aspecto y qué se puede sacar. */
public enum Content implements StringRepresentable {
    VACIA("vacia"), AGUA("agua"), MOSTO("mosto"), BEBIDA("bebida"), AGRIO("agrio"),
    VINAGRE("vinagre"), ECHADA("echada");

    private final String name;

    Content(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
