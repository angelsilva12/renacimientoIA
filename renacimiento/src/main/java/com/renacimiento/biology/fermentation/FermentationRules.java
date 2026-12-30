package com.renacimiento.biology.fermentation;

/**
 * Reglas deterministas: mismos datos y temperatura dan el mismo resultado. Unidades de juego, no un
 * protocolo real.
 * Sin aire las levaduras convierten azúcar en alcohol; con aire las bacterias acéticas convierten el
 * alcohol en vinagre. Mientras no haya alcohol o ácido suficientes, lo demás puede echarlo a perder.
 */
public final class FermentationRules {
    public static final int MAX_WATER = 3;
    public static final float MAX_SUGAR = 24;
    public static final float DEGREES_PER_SUGAR = 1.5f;
    public static final float MAX_ALCOHOL = 14;
    public static final float DRINKABLE = 2.5f;
    public static final float VINEGAR = 2.5f;
    public static final float DIRTY_WATER_SPOIL = 60;
    public static final float FILTERED_WATER_SPOIL = 18;
    public static final float BOILED_WATER_SPOIL = 0;
    /** Los avances largos se parten para que el resultado no dependa del ritmo configurado. */
    private static final float STEP = 10;

    public static Brew advance(Brew brew, int temperature, float seconds) {
        while (seconds > 0 && brew.isActive()) {
            float step = Math.min(STEP, seconds);
            brew = step(brew, temperature, step);
            seconds -= step;
        }
        return brew;
    }

    private static Brew step(Brew brew, int t, float s) {
        float sugar = brew.sugar();
        float alcohol = brew.alcohol();
        float acid = brew.acid();
        float yeast = brew.yeast();
        float acetic = brew.acetic();
        float spoil = brew.spoil();
        if (t > 40) {
            yeast = Math.max(0, yeast - s);
            acetic = Math.max(0, acetic - s);
        }

        // Levaduras. Con aire casi solo respiran: dan poco alcohol.
        float warmth = yeastWarmth(t);
        if (yeast > 0 && sugar > 0 && warmth > 0) {
            float activity = warmth * (0.25f + 0.75f * yeast / 100) * (brew.closed() ? 1 : 0.25f);
            float possible = sugar * DEGREES_PER_SUGAR / brew.water();
            float gain = Math.max(0, Math.min(activity * s * 0.025f, Math.min(possible, MAX_ALCOHOL - alcohol)));
            alcohol += gain;
            sugar = zeroIfTiny(sugar - gain * brew.water() / DEGREES_PER_SUGAR);
            yeast = Math.min(100, yeast + warmth * s * 0.4f);
        }

        // Bacterias acéticas: llegan con el aire y sin él no trabajan.
        if (!brew.closed()) {
            float heat = aceticWarmth(t);
            acetic = Math.min(100, acetic + heat * s * (alcohol > 0 ? 0.4f : 0.15f));
            float turned = Math.min(alcohol, heat * (acetic / 100) * s * 0.015f);
            alcohol = zeroIfTiny(alcohol - turned);
            acid = Math.min(MAX_ALCOHOL, acid + turned);
        }

        // Contaminación: se multiplica según cuánta hay; el alcohol y el ácido la frenan.
        if (alcohol >= 4 || acid >= 1) {
            spoil = Math.max(0, spoil - s * 0.2f);
        } else {
            float growth = spoil * 0.006f;
            if (!brew.closed() && sugar > 0) growth += 0.05f; // lo que cae del aire
            spoil = Math.min(100, spoil + germWarmth(t) * growth * s);
        }

        boolean changed = alcohol != brew.alcohol() || acid != brew.acid();
        float seconds = changed ? brew.seconds() + s : brew.seconds();
        return new Brew(brew.water(), sugar, alcohol, acid, yeast, acetic, spoil, seconds, brew.closed());
    }

    public static float yeastWarmth(int t) {
        return t < 4 || t > 38 ? 0 : t < 12 ? 0.35f : t < 18 ? 0.7f : t <= 30 ? 1 : 0.5f;
    }

    public static float aceticWarmth(int t) {
        return t < 8 || t > 40 ? 0 : t < 15 ? 0.3f : t < 20 ? 0.7f : t <= 32 ? 1 : 0.5f;
    }

    /** Con frío se frena igual que las levaduras; con calor sigue igual de rápida y por eso gana. */
    private static float germWarmth(int t) {
        return t < 4 ? 0 : t < 12 ? 0.35f : t < 18 ? 0.7f : 1;
    }

    private static float zeroIfTiny(float value) {
        return value < 0.01f ? 0 : value;
    }

    private FermentationRules() {}
}
