package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.culture.CultureReport;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/** Lo que se nota en una tinaja sin instrumentos: vista, olor y burbujas. */
public final class BrewReport {
    public static Component content(Brew brew) {
        Content content = brew.content();
        return switch (content) {
            case BEBIDA -> text("contenido.bebida", Math.round(brew.alcohol()));
            case VINAGRE -> text("contenido.vinagre", strength(brew));
            default -> text("contenido." + content.getSerializedName());
        };
    }

    static Component strength(Brew brew) {
        return text(brew.acid() >= 5 ? "fuerte" : "suave");
    }

    public static List<Component> status(Brew brew, int temperature) {
        List<Component> lines = new ArrayList<>();
        lines.add(text("cabecera", brew.water(), FermentationRules.MAX_WATER,
                text(brew.closed() ? "tapada" : "destapada")));
        lines.add(text("contenido", content(brew)));
        if (brew.content() == Content.ECHADA) {
            lines.add(text("podrido"));
        } else if (brew.water() > 0) {
            signs(lines, brew, temperature);
        }
        lines.add(text("ayuda"));
        return lines;
    }

    private static void signs(List<Component> lines, Brew brew, int t) {
        if (brew.sugar() > 0) {
            if (brew.yeast() == 0) {
                lines.add(text("sin_levaduras"));
            } else if (brew.closed() && FermentationRules.yeastWarmth(t) > 0
                    && brew.alcohol() < FermentationRules.MAX_ALCOHOL) {
                lines.add(text("burbujea"));
            }
        } else if (brew.alcohol() > 0) {
            lines.add(text("sin_azucar"));
        }
        if (!brew.closed() && brew.alcohol() > 0 && brew.acetic() >= 30) lines.add(text("telilla"));
        if (brew.acid() >= 1) lines.add(text("huele_vinagre"));
        else if (brew.alcohol() >= 1) lines.add(text("huele_alcohol"));
        if (brew.spoil() >= 40) lines.add(text("manchas"));
        if (brew.seconds() > 0) lines.add(text("tiempo", CultureReport.time(brew.seconds())));
        String key = t > 40 ? "calor" : t > 30 ? "calido" : t < 4 ? "helado" : t < 18 ? "frio" : "buenas";
        lines.add(text("condiciones", t, text("condiciones." + key)));
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("brew.renacimiento." + key, args);
    }

    private BrewReport() {}
}
