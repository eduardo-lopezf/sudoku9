package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Ejercicio de manejo: un tablero, los números que se practican y las celdas que hay que tocar. */
public final class Skill {
    /** Lecciones de manejo y ejercicios de cada una. */
    public static final int NOTES = 0, FILL = 1, MARKS = 2, NAMES = 3, STEPS = 3;
    /** Nivel de los tableros: para las notas conviene que haya muchos candidatos. */
    public static final int[] LEVEL = {3, 0, 2, 0};

    public final Game game;
    public final int[] digits;
    /** Celdas de cada número de {@link #digits}. */
    public final int[][] cells;

    /** Fila, columna o bloque del que se habla en las Marcas. */
    public int unit;
    /** Celdas ya localizadas en los nombres. */
    public int at;
    private boolean tried, back;

    private Skill(Game game, int[] digits, int[]... cells) {
        this.game = game;
        this.digits = digits;
        this.cells = cells;
    }

    /** Prepara un ejercicio en el tablero, o null si no se presta. */
    public static Skill make(Game g, int kind, int step, Random r) {
        List<Integer> order = new ArrayList<>();
        for (int d = 1; d <= 9; d++) order.add(d);
        Collections.shuffle(order, r);
        if (kind == NOTES) {
            int[] cand = Grid.candidates(g.val);
            for (int d : order) {
                int[] c = step == 1 ? scattered(cand, d, r) : run(cand, d, r);
                if (c == null) continue;
                // En el último ejercicio las notas ya están puestas y hay que quitarlas.
                if (step == 2) for (int x : c) g.manual[x] |= Grid.bit(d);
                color(g, c, 1);
                return new Skill(g, new int[]{d}, c);
            }
            return null;
        }
        if (kind == MARKS) return marks(g, step, order, r);
        if (kind == NAMES) return names(g, step, r);
        List<Integer> ok = new ArrayList<>();
        for (int d : order) if (missing(g, d).length >= 3 && (step < 2 || alone(g, d))) ok.add(d);
        if (ok.size() < (step == 1 ? 2 : 1)) return null;
        int a = ok.get(0);
        if (step == 2) return new Skill(g, new int[]{a}, missing(g, a));
        color(g, missing(g, a), 1);
        if (step == 0) return new Skill(g, new int[]{a}, missing(g, a));
        int b = ok.get(1);
        color(g, missing(g, b), 2);
        return new Skill(g, new int[]{a, b}, missing(g, a), missing(g, b));
    }

    /** Un número anotado donde cabe: varias celdas de un bloque, las dos únicas de una línea o una para probar. */
    private static Skill marks(Game g, int step, List<Integer> order, Random r) {
        int[] cand = Grid.candidates(g.val);
        for (int d : order) {
            List<Integer> units = new ArrayList<>();
            for (int u = step == 1 ? 0 : 18; u < (step == 1 ? 18 : 27); u++) {
                int n = where(cand, u, d).length;
                if (step == 1 ? n == 2 : n >= 3 && n <= 5) units.add(u);
            }
            if (units.isEmpty()) continue;
            int u = units.get(r.nextInt(units.size()));
            int[] c = where(cand, u, d);
            for (int x = 0; x < 81; x++) g.manual[x] = cand[x] & Grid.bit(d);
            if (step == 2) {
                for (int x : c) if (g.solution[x] == d) c = new int[]{x};
                color(g, c, 3);
            }
            Skill s = new Skill(g, new int[]{d}, c);
            s.unit = u;
            return s;
        }
        return null;
    }

    private static int[] where(int[] cand, int u, int d) {
        int n = 0;
        int[] l = new int[9];
        for (int c : Grid.UNITS[u]) if ((cand[c] & Grid.bit(d)) != 0) l[n++] = c;
        return java.util.Arrays.copyOf(l, n);
    }

    /** Tres celdas vacías en filas, columnas y bloques distintos. */
    private static Skill names(Game g, int step, Random r) {
        List<Integer> all = new ArrayList<>(), l = new ArrayList<>();
        for (int c = 0; c < 81; c++) if (g.val[c] == 0) all.add(c);
        Collections.shuffle(all, r);
        for (int c : all) {
            // Con la fila igual a la columna no se notaría si se confunden.
            boolean free = l.size() < 3 && Grid.row(c) != Grid.col(c);
            for (int o : l) free &= Grid.row(o) != Grid.row(c) && Grid.col(o) != Grid.col(c) && Grid.box(o) != Grid.box(c);
            if (free) l.add(c);
        }
        if (l.size() < 3) return null;
        int[] d = new int[3];
        int[][] cells = new int[3][];
        for (int i = 0; i < 3; i++) { cells[i] = new int[]{l.get(i)}; d[i] = g.solution[l.get(i)]; }
        return new Skill(g, d, cells);
    }

    /** Toque en la celda que se pide, o en cualquiera de su bloque. */
    public boolean tap(int c, boolean box) {
        if (at == cells.length) return false;
        int x = cells[at][0];
        if (box ? Grid.box(x) != Grid.box(c) : x != c) return false;
        at++;
        return true;
    }

    /** Si ya se ha probado el número. */
    public boolean tried() { return tried; }

    /** Se ha vuelto al punto de control: solo vale si antes se había probado el número. */
    public void back() { back = tried; }

    /** Si el ejercicio está terminado. */
    public boolean done(int kind, int step) {
        if (kind == NAMES) {
            while (step == 2 && at < cells.length && game.val[cells[at][0]] == digits[at]) at++;
            return at == cells.length;
        }
        if (kind != MARKS) return solved(kind == NOTES, kind == NOTES && step == 2);
        int[] c = cells[0];
        if (step == 2) {
            tried |= game.hasCheckpoint() && game.val[c[0]] == digits[0];
            return back;
        }
        int painted = 0;
        for (int k : game.color) if (k != 0) painted++;
        if (painted != c.length) return false;
        if (step == 1) return game.color[c[0]] + game.color[c[1]] == 3 && game.color[c[0]] != 0 && game.color[c[1]] != 0;
        for (int x : c) if (game.color[x] != 1) return false;
        return true;
    }

    /** Colorea sin que se pueda deshacer. */
    private static void color(Game g, int[] cells, int k) { for (int c : cells) g.color[c] = k; }

    /** Si ya está hecho lo que pide. */
    public boolean solved(boolean notes, boolean erase) {
        for (int i = 0; i < digits.length; i++) for (int c : cells[i])
            if (notes ? (game.manual[c] & Grid.bit(digits[i])) != 0 == erase : game.val[c] != digits[i]) return false;
        return true;
    }

    /** Celdas vacías en las que va un número. */
    private static int[] missing(Game g, int d) {
        int n = 0;
        int[] l = new int[9];
        for (int c = 0; c < 81; c++) if (g.val[c] == 0 && g.solution[c] == d) l[n++] = c;
        return java.util.Arrays.copyOf(l, n);
    }

    /** Si el número se puede completar mirando solo dónde está ya: siempre queda una zona con un único sitio. */
    private static boolean alone(Game g, int d) {
        int[] v = g.val.clone();
        for (boolean more = true; more; ) {
            more = false;
            int[] cand = Grid.candidates(v);
            for (int[] u : Grid.UNITS) {
                int n = 0, at = 0;
                for (int c : u) if (v[c] == 0 && (cand[c] & Grid.bit(d)) != 0) { n++; at = c; }
                if (n != 1) continue;
                v[at] = d;
                more = true;
                break;
            }
        }
        for (int c = 0; c < 81; c++) if (g.solution[c] == d && v[c] != d) return false;
        return true;
    }

    /** Tres celdas seguidas de una fila o columna en las que cabe el número, lejos de los bordes: ahí Android entiende «volver». */
    private static int[] run(int[] cand, int d, Random r) {
        List<int[]> l = new ArrayList<>();
        for (int c = 0; c < 81; c++) for (int s : new int[]{1, 9}) {
            int first = Grid.col(c), end = s == 1 ? first + 2 : first;
            if (first < 1 || end > 7 || s == 9 && Grid.row(c) > 6) continue;
            if ((cand[c] & cand[c + s] & cand[c + 2 * s] & Grid.bit(d)) != 0) l.add(new int[]{c, c + s, c + 2 * s});
        }
        return l.isEmpty() ? null : l.get(r.nextInt(l.size()));
    }

    /** Cuatro celdas en las que cabe el número, cada una en una fila y sin tocarse en vertical. */
    private static int[] scattered(int[] cand, int d, Random r) {
        List<Integer> all = new ArrayList<>(), l = new ArrayList<>();
        for (int c = 0; c < 81; c++) if ((cand[c] & Grid.bit(d)) != 0) all.add(c);
        Collections.shuffle(all, r);
        for (int c : all) {
            boolean free = l.size() < 4;
            for (int o : l) free &= Grid.row(o) != Grid.row(c) && Math.abs(Grid.col(o) - Grid.col(c)) > 1;
            if (free) l.add(c);
        }
        if (l.size() < 4) return null;
        int[] a = new int[4];
        for (int i = 0; i < 4; i++) a[i] = l.get(i);
        return a;
    }
}
