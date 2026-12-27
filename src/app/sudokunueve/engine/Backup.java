package app.sudokunueve.engine;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.CRC32;

/**
 * Copia de seguridad en texto: cabecera con la fecha, una línea por dato (clave, tipo y valor separados por tabuladores)
 * y un final con el número de datos y la suma de control, que delata los archivos cortados o alterados.
 */
public final class Backup {
    private static final String HEAD = "Sudoku Nueve\t1\t", END = "fin\t";
    private static final String DATE = "\\d{4}-\\d\\d-\\d\\d",
            INTS = "st\\d_(played|won|time|perfect|streak|beststreak|best|base|clean|after)|day_" + DATE + "|drill_.+|howto_\\d|last|grades|rules|wisdom(_[1-8])?|origins|guard|faces|shuhari|wall|wallrun|sakki|teach|elements|zanshin|theme(_day|_night)?",
            // «quick» ya no se usa, pero está en las copias de versiones anteriores.
            FLAGS = "timer|errors|peers|same|clean|haptic|lefty|quick|sound|anim|autotheme|helps",
            GAMES = "game_(n\\d|" + DATE + ")", HISTORY = "st\\d_history", SEEN = "seen_\\d", LANG = "lang";

    public final LocalDate date;
    /** Integer, Boolean o String por cada clave. */
    public final Map<String, Object> data;

    private Backup(LocalDate date, Map<String, Object> data) {
        this.date = date;
        this.data = data;
    }

    /** Partidas ganadas en todos los niveles. */
    public int wins() {
        int n = 0;
        for (Map.Entry<String, Object> e : data.entrySet()) if (e.getKey().endsWith("_won")) n += (Integer) e.getValue();
        return n;
    }

    private static boolean valid(String k, Object v) {
        if (k.matches(INTS)) return v instanceof Integer;
        if (k.matches(FLAGS)) return v instanceof Boolean;
        if (!(v instanceof String)) return false;
        String s = (String) v;
        if (k.matches(GAMES)) {
            Game g = Game.load(s);
            return g != null && g.level >= 0 && g.level < Logic.LEVELS.length;
        }
        if (k.matches(HISTORY)) return s.matches("(" + DATE + "=\\d{1,7}(,|$))*");
        if (k.matches(SEEN)) return s.matches("[0-9a-f]+");
        return s.matches("[a-z]{0,8}");
    }

    private static boolean known(String k) {
        return k.matches(INTS) || k.matches(FLAGS) || k.matches(GAMES) || k.matches(HISTORY) || k.matches(SEEN) || k.equals(LANG);
    }

    private static String sum(String s) {
        CRC32 c = new CRC32();
        c.update(s.getBytes(StandardCharsets.UTF_8));
        return Long.toHexString(c.getValue());
    }

    public static String write(Map<String, ?> data, LocalDate date) {
        StringBuilder sb = new StringBuilder(HEAD).append(date).append('\n');
        int n = 0;
        for (Map.Entry<String, ?> e : new TreeMap<String, Object>(data).entrySet()) {
            Object v = e.getValue();
            // Un dato suelto estropeado no debe dejar inservible la copia entera.
            if (!known(e.getKey()) || !valid(e.getKey(), v)) continue;
            sb.append(e.getKey()).append('\t').append(v instanceof Integer ? 'i' : v instanceof Boolean ? 'b' : 's')
                    .append('\t').append(v).append('\n');
            n++;
        }
        return sb + END + n + "\t" + sum(sb.toString()) + "\n";
    }

    /** Null si el texto no es una copia completa e intacta. */
    public static Backup read(String text) {
        try {
            int end = text.indexOf("\n" + END) + 1;
            if (!text.startsWith(HEAD) || end == 0) return null;
            String body = text.substring(0, end);
            String[] tail = text.substring(end).split("\n")[0].split("\t"), lines = body.split("\n");
            if (Integer.parseInt(tail[1]) != lines.length - 1 || !tail[2].equals(sum(body))) return null;
            Map<String, Object> m = new LinkedHashMap<>();
            for (int i = 1; i < lines.length; i++) {
                String[] p = lines[i].split("\t", -1);
                Object v = p[1].equals("i") ? (Object) Integer.valueOf(p[2]) : p[1].equals("b") ? (Object) p[2].equals("true") : p[2];
                // Una versión más nueva puede guardar datos que esta no conoce.
                if (!known(p[0])) continue;
                if (!valid(p[0], v)) return null;
                m.put(p[0], v);
            }
            return new Backup(LocalDate.parse(lines[0].substring(HEAD.length())), m);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
