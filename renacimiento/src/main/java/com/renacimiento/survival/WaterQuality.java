package com.renacimiento.survival;

/** Cuánto hidrata un cuenco y qué parte del riesgo del agua sucia conserva. */
public enum WaterQuality {
    DIRTY(5, 1.0f), FILTERED(5, 0.25f), SAFE(6, 0);

    final float hydration;
    final float risk;

    WaterQuality(float hydration, float risk) {
        this.hydration = hydration;
        this.risk = risk;
    }
}
