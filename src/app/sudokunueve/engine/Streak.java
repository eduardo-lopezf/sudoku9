package app.sudokunueve.engine;

import java.util.Collection;
import java.util.TreeSet;

/** Racha de retos diarios completados en fechas seguidas. Un día atrasado también cuenta cuando se completa. */
public final class Streak {
    /** Racha viva: termina hoy o, si el de hoy aún no se ha jugado, ayer. */
    public final int current;
    public final int best;

    /** Días completados y día de hoy, contados desde 1970. */
    public Streak(Collection<Long> days, long today) {
        TreeSet<Long> set = new TreeSet<>(days);
        int n = 0;
        for (long d = set.contains(today) ? today : today - 1; set.contains(d); d--) n++;
        current = n;
        int run = 0, max = 0;
        long last = Long.MIN_VALUE;
        for (long d : set) {
            run = d == last + 1 ? run + 1 : 1;
            max = Math.max(max, run);
            last = d;
        }
        best = max;
    }
}
