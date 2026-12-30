package com.renacimiento.biology.spoilage;

/** Reglas deterministas del pan: se pasa con los días y cría moho según donde se guarde. */
public final class SpoilageRules {
    public static final int STALE_DAYS = 4;
    public static final int MOLDY_POINTS = 6;
    private static final int CAP = 99;

    public static Freshness start(int today) {
        return new Freshness(today, 0, 0);
    }

    /** moldPerDay: 0 en sitio seco o frío, 1 templado, 2 húmedo. Si el día retrocede no envejece. */
    public static Freshness advance(Freshness old, int today, int moldPerDay) {
        int passed = Math.max(0, today - old.day());
        if (passed == 0 && today == old.day()) return old;
        int capped = Math.min(passed, CAP);
        return new Freshness(today, Math.min(CAP, old.days() + capped),
                Math.min(CAP, old.mold() + capped * moldPerDay));
    }

    public static boolean isStale(Freshness freshness) {
        return freshness.days() >= STALE_DAYS;
    }

    public static boolean isMoldy(Freshness freshness) {
        return freshness.mold() >= MOLDY_POINTS;
    }

    private SpoilageRules() {}
}
