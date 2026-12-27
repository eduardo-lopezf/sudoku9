package app.sudokunueve.engine;

import static app.sudokunueve.engine.Tr.t;

import java.util.Arrays;
import java.util.Random;

/** Una jugada del alumno, en el examen final de jūdan: está bien o tiene un solo fallo, siempre en una celda. */
public final class Pupil {
    /** La jugada es buena, no ha visto un candidato que rompe el patrón, o el patrón es bueno pero descarta de más. */
    public static final int GOOD = 0, UNSEEN = 1, EXCESS = 2;

    public final Drill drill;
    public final int kind;
    /** Lo que cuenta el alumno, con sus descartes. */
    public final Step step;
    /** Dónde falla y con qué número, o -1 y 0 si está bien. */
    public final int cell, digit;
    /** Lo que se enseña después de responder: la jugada sin el fallo. */
    public final Step fixed;

    private Pupil(Drill drill, int kind, Step step, int cell, int digit, Step fixed) {
        this.drill = drill;
        this.kind = kind;
        this.step = step;
        this.cell = cell;
        this.digit = digit;
        this.fixed = fixed;
    }

    public static Pupil good(Drill d) {
        Step s = d.step();
        return new Pupil(d, GOOD, s, -1, 0, s);
    }

    /**
     * Una jugada con un fallo de la técnica de la lección, o null si este tablero no lo permite y hay que probar con otro.
     * Pocas técnicas admiten descartar de más: en ellas se prefiere, para que salgan los dos fallos.
     */
    public static Pupil bad(Drill d, Random r) {
        return d.step().ends.length > 0 && r.nextInt(4) > 0 ? excess(d, r) : unseen(d, r);
    }

    /**
     * El alumno pasa por alto un candidato y razona bien con los demás. Solo valen los casos en los que descartaría
     * el número que va en una celda: así el fallo es seguro, y el candidato que no ha visto es el bueno de la suya.
     */
    static Pupil unseen(Drill d, Random r) {
        String name = Lesson.ALL[d.lesson].name;
        int[] cand = d.notes(), sol = d.game.solution, target = new int[81];
        for (int c = 0; c < 81; c++) if (cand[c] != 0) target[c] = Grid.bit(sol[c]);
        for (int c : Grid.perm(81, r)) {
            if (!whole(name, c, target[c], cand)) continue;
            cand[c] &= ~target[c];
            Step s = Logic.find(name, d.game.val, cand, target);
            cand[c] |= target[c];
            if (s == null || !clear(s, c, sol[c], cand)) continue;
            Step f = copy(s);
            f.elim = new int[81];
            f.digits |= target[c];
            if (Arrays.stream(s.cells).noneMatch(x -> x == c)) {
                f.cells = Arrays.copyOf(s.cells, s.cells.length + 1);
                f.cells[s.cells.length] = c;
            }
            return new Pupil(d, UNSEEN, s, c, sol[c], f);
        }
        return null;
    }

    /** Si al pasarlo por alto el patrón no queda cojo: con una celda de una sola opción o un número con un solo sitio donde se cuentan. */
    private static boolean whole(String name, int cell, int bit, int[] cand) {
        if (Integer.bitCount(cand[cell]) < 3) return false;
        if (!name.contains("ocult") && !name.equals("X-Wing") && !name.equals("Pez espada")) return true;
        for (int u : new int[]{Grid.row(cell), 9 + Grid.col(cell), 18 + Grid.box(cell)}) {
            int n = 0;
            for (int c : Grid.UNITS[u]) if (c != cell && (cand[c] & bit) != 0) n++;
            if (n == 1) return false;
        }
        return true;
    }

    /** En una cadena de un número no se dice en qué fila, columna o bloque se apoya cada enlace: ninguna otra celda debe romperlo. */
    private static boolean clear(Step s, int cell, int d, int[] cand) {
        if (!s.name.equals("Cadena de un número")) return true;
        for (int i = 0; i + 1 < s.chain.length; i += 2) {
            int a = s.chain[i], b = s.chain[i + 1];
            boolean strong = false, other = false;
            for (int[] u : Grid.UNITS) {
                int in = 0, more = 0, others = 0;
                for (int c : u) {
                    if (c == a || c == b) in++;
                    else if ((cand[c] & Grid.bit(d)) != 0) { more++; if (c != cell) others++; }
                }
                if (in < 2) continue;
                strong |= more == 0;
                other |= others > 0;
            }
            if (!strong && other) return false;
        }
        return true;
    }

    /** El patrón es bueno, pero el alumno descarta también en una celda que no ve todas las que hacen falta. */
    static Pupil excess(Drill d, Random r) {
        Step s = d.step();
        int z = 0;
        for (int m : s.elim) z |= m;
        for (int c : Grid.perm(81, r)) {
            if (!d.candidate(c, Grid.digit(z)) || d.game.solution[c] != Grid.digit(z) || Arrays.stream(s.cells).anyMatch(x -> x == c)) continue;
            long seen = Arrays.stream(s.ends).filter(x -> Grid.sees(c, x)).count();
            if (seen == 0 || seen == s.ends.length) continue;
            Step e = copy(s);
            e.elim = s.elim.clone();
            e.elim[c] = z;
            return new Pupil(d, EXCESS, e, c, Grid.digit(z), s);
        }
        return null;
    }

    /** Lo que se le corrige al alumno, o por qué la jugada es buena. */
    public String why() {
        if (kind == GOOD) return step.where + " " + step.why;
        String where = Logic.cellName(cell);
        if (kind == UNSEEN) return t("El alumno no ha visto que el {0} también cabe en {1}. Eso rompe el patrón, así que no puede descartar nada. Y ese {0} es justo el que va ahí.", digit, where);
        return t("El patrón es bueno, pero sobra el descarte del {0} en {1}: esa celda no ve a {2}.", digit, where,
                Logic.cellList(Arrays.stream(step.ends).filter(x -> !Grid.sees(cell, x)).toArray()));
    }

    private static Step copy(Step s) {
        Step c = new Step(s.name, s.level);
        c.cells = s.cells;
        c.context = s.context;
        c.ends = s.ends;
        c.digits = s.digits;
        c.chain = s.chain;
        c.elim = s.elim;
        c.where = s.where;
        c.why = s.why;
        return c;
    }
}
