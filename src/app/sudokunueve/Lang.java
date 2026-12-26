package app.sudokunueve;

import android.content.Context;

import app.sudokunueve.engine.Tr;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Idioma de los textos, común a la app y al widget. */
final class Lang {
    private static String loaded = "es";

    private Lang() {}

    /** Carga el idioma elegido o, en automático, el del sistema: español (también con catalán, gallego o euskera) o inglés. */
    static synchronized String load(Context c, Store store) {
        String lang = store.p.getString("lang", "");
        if (lang.isEmpty()) lang = c.getResources().getConfiguration().getLocales().get(0).getLanguage().matches("es|ca|gl|eu") ? "es" : "en";
        if (lang.equals(loaded)) return lang;
        Tr.clear();
        if (!lang.equals("es")) try (InputStreamReader r = new InputStreamReader(c.getAssets().open("en.txt"), StandardCharsets.UTF_8)) {
            Tr.load(r);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return loaded = lang;
    }
}
