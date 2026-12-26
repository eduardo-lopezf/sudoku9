package app.sudokunueve.engine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Traducción de los textos. El texto en español es la clave; lo que no está en el diccionario se queda en español. */
public final class Tr {
    private static volatile Map<String, String> words = Collections.emptyMap();

    private Tr() {}

    /** Vuelve al español. */
    public static void clear() { words = Collections.emptyMap(); }

    /** Diccionario: una línea en español, otra traducida; las vacías y las que empiezan por # se ignoran. */
    public static void load(Reader in) throws IOException {
        Map<String, String> m = new HashMap<>();
        BufferedReader r = new BufferedReader(in);
        String key = null;
        for (String s; (s = r.readLine()) != null; ) {
            if (s.isEmpty() || s.startsWith("#")) continue;
            s = s.replace("\\n", "\n");
            if (key == null) key = s;
            else {
                if (m.put(key, s) != null) throw new IOException("Texto repetido: " + key);
                key = null;
            }
        }
        if (key != null) throw new IOException("Sin traducir: " + key);
        words = m;
    }

    /** Texto en el idioma activo. {0}, {1}... se sustituyen por los argumentos. */
    public static String t(String es, Object... args) {
        if (es == null) return null;
        String s = words.getOrDefault(es, es);
        if (args.length == 0) return s;
        StringBuilder b = new StringBuilder(s.length() + 32);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '{' && i + 2 < s.length() && s.charAt(i + 2) == '}') {
                b.append(args[s.charAt(i + 1) - '0']);
                i += 2;
            } else b.append(c);
        }
        return b.toString();
    }
}
