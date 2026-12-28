package com.renacimiento.biology.culture;

import com.renacimiento.biology.sample.Microbes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/** Convierte los datos de una placa en texto. A simple vista no se identifican especies. */
public final class CultureReport {
    public static List<Component> describe(CultureData culture) {
        List<Component> lines = new ArrayList<>();
        lines.add(text("medio"));
        Component sample = culture.sample()
                .<Component>map(value -> Component.translatable(value.nameKey()))
                .orElse(text("sin_muestra"));
        lines.add(text("muestra", sample));
        Stage stage = culture.stage();
        if (stage == Stage.ARRUINADA) {
            lines.add(text("derretida"));
            return lines;
        }
        if (stage == Stage.INCUBANDO) {
            lines.add(text("tiempo", time(culture.seconds()), time(CultureRules.REQUIRED_SECONDS)));
        }
        if (stage == Stage.INCUBANDO || stage == Stage.DESARROLLADA) {
            lines.add(text("resultado." + CultureRules.overall(culture)));
            float creamy = Math.max(culture.growth(Microbes.YEAST),
                    Math.max(culture.growth(Microbes.COCCI), culture.growth(Microbes.BACILLI)));
            if (CultureRules.level(creamy) > 0) lines.add(text("colonias"));
            if (CultureRules.level(culture.growth(Microbes.MOLD)) > 0) lines.add(text("moho"));
        }
        if (culture.contaminated()) lines.add(text("contaminada"));
        return lines;
    }

    /** Lo anterior más la temperatura y si las condiciones son adecuadas. */
    public static List<Component> status(CultureData culture, Environment env) {
        List<Component> lines = describe(culture);
        if (culture.stage() == Stage.INCUBANDO) {
            int t = env.temperature();
            String key = t > 30 ? "calor" : t < 4 ? "helado" : t < 15 ? "frio" : env.sunlight() ? "luz" : "buenas";
            lines.add(text("condiciones", t, text("condiciones." + key)));
        }
        return lines;
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("culture.renacimiento." + key, args);
    }

    private static String time(float seconds) {
        int total = (int) seconds;
        return total / 60 + ":" + (total % 60 < 10 ? "0" : "") + total % 60;
    }

    private CultureReport() {}
}
