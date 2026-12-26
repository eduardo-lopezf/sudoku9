package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Análisis de una partida terminada: qué técnicas pedía el sudoku y dónde se frenó el jugador. */
public final class Review {
    /** Un parón: cuánto duró y qué pedía el tablero en ese momento. */
    public static final class Stall {
        /** Segundo de la partida en que empezó y cuánto duró. */
        public int from, seconds;
        /** El paso más difícil hasta poder colocar otro número, y la posición en la que aparece. */
        public Step step;
        public Game board;
    }

    /** Técnica avanzada y veces que hace falta, de la más sencilla a la más difícil. */
    public static final class Need {
        public final String name;
        public final int level;
        public int times;

        Need(String name, int level) {
            this.name = name;
            this.level = level;
        }
    }

    /** Parones más cortos que esto no se cuentan. */
    private static final int MIN_STALL = 20, MAX_STALLS = 3;

    public final List<Need> needs = new ArrayList<>();
    /** Del más largo al más corto. */
    public final List<Stall> stalls = new ArrayList<>();
    /** Si la partida guardó el momento de las jugadas. */
    public final boolean timed;
    /** Lección recomendada (índice en Lesson.ALL), o -1. */
    public int lesson = -1;

    public Review(Game g) {
        needs(g.puzzle);
        timed = stalls(g);
        for (Stall s : stalls) {
            if (s.step.level < 2) continue;
            lesson = Lesson.index(s.step.name);
            if (lesson >= 0) return;
        }
        for (Need n : needs) if (Lesson.index(n.name) >= 0) lesson = Lesson.index(n.name);
    }

    private void needs(int[] puzzle) {
        int[] v = puzzle.clone(), c = Grid.candidates(v);
        for (Step s; (s = Logic.next(v, c)) != null; s.apply(v, c)) {
            if (s.level < 2) continue;
            Need n = null;
            for (Need x : needs) if (x.name.equals(s.name)) n = x;
            if (n == null) needs.add(n = new Need(s.name, s.level));
            n.times++;
        }
        Collections.sort(needs, (a, b) -> a.level - b.level);
    }

    private boolean stalls(Game g) {
        List<Integer> times = new ArrayList<>();
        for (int i = 0; i < 81; i++) if (!g.given(i) && g.when[i] > 0) times.add(g.when[i]);
        if (times.isEmpty()) return false;
        Collections.sort(times);
        int total = times.get(times.size() - 1) - g.loggedFrom, others = Math.max(1, times.size() - 1);
        int prev = g.loggedFrom;
        List<int[]> gaps = new ArrayList<>();
        for (int t : times) {
            // Se compara con el ritmo del resto, para que un parón enorme no se disimule a sí mismo.
            int gap = t - prev;
            if (gap >= Math.max(MIN_STALL, 2 * (total - gap) / others)) gaps.add(new int[]{prev, gap});
            prev = t;
        }
        Collections.sort(gaps, (a, b) -> b[1] - a[1]);
        for (int[] x : gaps.subList(0, Math.min(MAX_STALLS, gaps.size()))) stalls.add(stall(g, x[0], x[1]));
        return true;
    }

    private static Stall stall(Game g, int from, int seconds) {
        int[] v = placed(g, from);
        int[] c = Grid.candidates(v), at = c.clone();
        Stall r = new Stall();
        r.from = from;
        r.seconds = seconds;
        for (Step s; (s = Logic.next(v, c)) != null; s.apply(v, c)) {
            if (r.step == null || s.level > r.step.level) {
                r.step = s;
                at = c.clone();
            }
            if (s.places()) break;
        }
        r.board = new Game(placed(g, from), g.level, "");
        int[] all = Grid.candidates(r.board.val);
        for (int i = 0; i < 81; i++) r.board.elim[i] = all[i] & ~at[i];
        r.board.autoNotes = !r.step.places();
        return r;
    }

    /** Lo que ya estaba bien puesto en ese segundo. Sin hora: venía de una versión que no la guardaba. */
    private static int[] placed(Game g, int from) {
        int[] v = new int[81];
        for (int i = 0; i < 81; i++) if (g.given(i) || g.when[i] <= from) v[i] = g.solution[i];
        return v;
    }
}
