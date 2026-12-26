package app.sudokunueve.engine;

import java.util.ArrayDeque;
import java.util.Arrays;

/** Estado y reglas de una partida. Sin dependencias de Android, para poder probarlo aparte. */
public final class Game {
    public final int level;
    /** Fecha del reto (aaaa-mm-dd) o vacío si es una partida normal. */
    public final String daily;
    public final int[] puzzle, solution = new int[81], val;
    public final int[] manual = new int[81];
    /** Candidatos descartados con ayuda de pistas o a mano con notas automáticas. */
    public final int[] elim = new int[81];
    /** Marca de color de cada celda, de 1 a COLORS, o 0. */
    public final int[] color = new int[81];
    public static final int COLORS = 4;
    /** Estado al que se puede volver, o null: {val, manual, elim, color}. */
    private int[][] checkpoint;
    public boolean autoNotes, started, done;
    public int seconds, mistakes, hints;
    /** Si se han encendido las notas automáticas en algún momento; no se sabe en partidas de versiones anteriores. */
    public static final int UNUSED = 0, USED = 1, UNKNOWN = 2;
    public int auto;
    /** Tablero de una lección: no se guarda ni cuenta en las estadísticas. */
    public boolean practice;
    /** Segundo en que se puso el número correcto de cada celda, o 0 si no se sabe. */
    public final int[] when = new int[81];
    /** Segundo desde el que se apuntan las jugadas; no es 0 si la partida viene de una versión anterior. */
    public int loggedFrom;

    private final ArrayDeque<int[][]> undo = new ArrayDeque<>();

    public Game(int[] puzzle, int level, String daily) {
        this.puzzle = puzzle;
        this.level = level;
        this.daily = daily;
        val = puzzle.clone();
        if (Grid.solve(puzzle, 1, solution, null) != 1) throw new IllegalArgumentException("Sudoku sin solución");
    }

    public boolean given(int c) { return puzzle[c] != 0; }
    public boolean wrong(int c) { return val[c] != 0 && val[c] != solution[c]; }

    public int count(int d) {
        int n = 0;
        for (int x : val) if (x == d) n++;
        return n;
    }

    public boolean full() {
        for (int x : val) if (x == 0) return false;
        return true;
    }

    public void toggleAuto() {
        autoNotes = !autoNotes;
        if (autoNotes) auto = USED;
    }

    /** Notas visibles según el modo. */
    public int[] notes() {
        if (!autoNotes) return manual;
        int[] n = Grid.candidates(val);
        for (int i = 0; i < 81; i++) n[i] &= ~elim[i];
        return n;
    }

    private void remember() {
        undo.push(state());
        if (undo.size() > 300) undo.removeLast();
    }

    private int[][] state() { return new int[][]{val.clone(), manual.clone(), elim.clone(), color.clone()}; }

    private void restore(int[][] s) {
        System.arraycopy(s[0], 0, val, 0, 81);
        System.arraycopy(s[1], 0, manual, 0, 81);
        System.arraycopy(s[2], 0, elim, 0, 81);
        System.arraycopy(s[3], 0, color, 0, 81);
    }

    /** Cambia de forma el tablero: cada celda recibe lo que había en {@code src} y cada número d pasa a ser digits[d]. */
    void transform(int[] src, int[] digits) {
        for (int[] a : new int[][]{puzzle, solution, val}) {
            int[] b = a.clone();
            for (int c = 0; c < 81; c++) a[c] = digits[b[src[c]]];
        }
        int[] notes = manual.clone();
        for (int c = 0; c < 81; c++) {
            manual[c] = 0;
            for (int d = 1; d <= 9; d++) if ((notes[src[c]] & Grid.bit(d)) != 0) manual[c] |= Grid.bit(digits[d]);
        }
        // El historial guarda el tablero con la forma anterior.
        undo.clear();
    }

    public boolean canUndo() { return !undo.isEmpty() && !done; }

    /** False si no había nada que deshacer. */
    public boolean undo() {
        if (!canUndo()) return false;
        restore(undo.pop());
        return true;
    }

    // ---- Punto de control ----

    public boolean hasCheckpoint() { return checkpoint != null; }
    public void setCheckpoint() { if (!done) checkpoint = state(); }
    public void dropCheckpoint() { checkpoint = null; }

    /** Vuelve al punto guardado, que se conserva. Se puede deshacer. False si ya se está en él. */
    public boolean backToCheckpoint() {
        if (done || checkpoint == null || Arrays.deepEquals(checkpoint, state())) return false;
        remember();
        restore(checkpoint);
        return true;
    }

    /** Coloca un número. Devuelve false si la celda no se puede cambiar. */
    public boolean place(int c, int d, boolean cleanNotes) {
        if (done || given(c) || val[c] == d) return false;
        remember();
        started = true;
        val[c] = d;
        manual[c] = 0;
        if (d == solution[c]) when[c] = Math.max(1, seconds);
        if (d != solution[c]) mistakes++;
        else if (cleanNotes) for (int p : Grid.PEERS[c]) manual[p] &= ~Grid.bit(d);
        done = Arrays.equals(val, solution);
        return true;
    }

    public boolean toggleNote(int c, int d) {
        if (done || val[c] != 0) return false;
        if (autoNotes && (Grid.candidates(val)[c] & Grid.bit(d)) == 0) return false;
        remember();
        started = true;
        if (autoNotes) elim[c] ^= Grid.bit(d);
        else manual[c] ^= Grid.bit(d);
        return true;
    }

    public boolean erase(int c) {
        if (done || given(c) || (val[c] == 0 && (autoNotes || manual[c] == 0))) return false;
        remember();
        val[c] = 0;
        manual[c] = 0;
        return true;
    }

    // ---- Varias celdas a la vez: un solo paso de deshacer ----

    /** Pone la nota en todas las celdas vacías; si ya la tenían todas, la quita. False si no cambia nada. */
    public boolean toggleNotes(int[] cells, int d) {
        if (done) return false;
        int[] visible = notes(), cand = Grid.candidates(val);
        boolean any = false, all = true;
        for (int c : cells) if (canNote(c, d, cand)) { any = true; all &= (visible[c] & Grid.bit(d)) != 0; }
        if (!any) return false;
        remember();
        started = true;
        for (int c : cells) {
            if (!canNote(c, d, cand)) continue;
            int[] a = autoNotes ? elim : manual;
            // En automático se apuntan los descartes, así que va al revés.
            if (all == autoNotes) a[c] |= Grid.bit(d); else a[c] &= ~Grid.bit(d);
        }
        return true;
    }

    private boolean canNote(int c, int d, int[] cand) {
        return val[c] == 0 && (!autoNotes || (cand[c] & Grid.bit(d)) != 0);
    }

    public boolean erase(int[] cells) {
        if (done) return false;
        boolean any = false;
        for (int c : cells) any |= !given(c) && (val[c] != 0 || !autoNotes && manual[c] != 0);
        if (!any) return false;
        remember();
        for (int c : cells) if (!given(c)) val[c] = manual[c] = 0;
        return true;
    }

    /** Colorea las celdas; si ya tenían todas ese color, lo quita. */
    public boolean paint(int[] cells, int k) {
        if (done || cells.length == 0) return false;
        boolean all = true;
        for (int c : cells) all &= color[c] == k;
        remember();
        for (int c : cells) color[c] = all ? 0 : k;
        return true;
    }

    public boolean painted() {
        for (int k : color) if (k != 0) return true;
        return false;
    }

    public boolean clearColors() {
        if (done || !painted()) return false;
        remember();
        Arrays.fill(color, 0);
        return true;
    }

    /** Celdas de las filas, columnas y bloques de {@code c} que están llenos y sin repetir ningún número. */
    public boolean[] completed(int c) {
        boolean[] r = new boolean[81];
        for (int u : new int[]{Grid.row(c), 9 + Grid.col(c), 18 + Grid.box(c)}) {
            int seen = 0;
            for (int x : Grid.UNITS[u]) if (val[x] != 0) seen |= Grid.bit(val[x]);
            if (seen == Grid.ALL) for (int x : Grid.UNITS[u]) r[x] = true;
        }
        return r;
    }

    /** Si no hay ninguna jugada en el tablero ni nada que deshacer. Una partida recién reiniciada lo está. */
    public boolean untouched() { return undo.isEmpty() && hints == 0 && Arrays.equals(val, puzzle); }

    public void restart() {
        System.arraycopy(puzzle, 0, val, 0, 81);
        Arrays.fill(manual, 0);
        Arrays.fill(elim, 0);
        Arrays.fill(color, 0);
        checkpoint = null;
        undo.clear();
        Arrays.fill(when, 0);
        seconds = mistakes = hints = loggedFrom = auto = 0;
        autoNotes = done = false;
    }

    /** Si una nota choca con un número ya puesto en su fila, columna o bloque. No cuenta como error. */
    public boolean clashes(int c, int d) {
        for (int p : Grid.PEERS[c]) if (val[p] == d) return true;
        return false;
    }

    /** Primera celda equivocada, o -1. */
    public int firstWrong() {
        for (int i = 0; i < 81; i++) if (wrong(i)) return i;
        return -1;
    }

    /** Candidatos fiables para las pistas: nunca descartan la solución. */
    public int[] hintCandidates() {
        int[] n = Grid.candidates(val);
        for (int i = 0; i < 81; i++) if (val[i] == 0) n[i] &= ~elim[i] | Grid.bit(solution[i]);
        return n;
    }

    /** Siguiente paso lógico. Requiere que no haya errores en el tablero. */
    public Step hint() {
        return Logic.next(val, hintCandidates());
    }

    public void applyHint(Step s, boolean cleanNotes) {
        if (s.places()) {
            place(s.placeCell, s.placeDigit, cleanNotes);
            return;
        }
        remember();
        started = true;
        for (int i = 0; i < 81; i++) {
            elim[i] |= s.elim[i];
            manual[i] &= ~s.elim[i];
        }
    }

    // ---- Guardado ----

    public String save() {
        return "1|" + level + "|" + daily + "|" + Grid.format(puzzle) + "|" + Grid.format(val) + "|" + pack(manual)
                + "|" + pack(elim) + "|" + (autoNotes ? 1 : 0) + (started ? 1 : 0) + (done ? 1 : 0)
                + "|" + seconds + "|" + mistakes + "|" + hints + "|" + (done ? "" : packUndo()) + "|" + packTimes()
                + "|" + (painted() ? Grid.format(color) : "") + "|" + (done || checkpoint == null ? "" : packCheckpoint())
                + "|" + auto;
    }

    /** Si el texto guardado es una partida empezada y sin terminar. No la carga, para que sea rápido. */
    public static boolean pending(String s) {
        String[] p = s.split("\\|", -1);
        return p.length > 7 && p[0].equals("1") && p[7].endsWith("10");
    }

    /** Null si el texto no es una partida válida. */
    public static Game load(String s) {
        try {
            String[] p = s.split("\\|", -1);
            if (!p[0].equals("1")) return null;
            Game g = new Game(Grid.parse(p[3]), Integer.parseInt(p[1]), p[2]);
            System.arraycopy(Grid.parse(p[4]), 0, g.val, 0, 81);
            unpack(p[5], g.manual);
            unpack(p[6], g.elim);
            g.autoNotes = p[7].charAt(0) == '1';
            g.started = p[7].charAt(1) == '1';
            g.done = p[7].charAt(2) == '1';
            g.seconds = Integer.parseInt(p[8]);
            g.mistakes = Integer.parseInt(p[9]);
            g.hints = Integer.parseInt(p[10]);
            // Las partidas guardadas por versiones anteriores no traen historial.
            if (p.length > 13 && !p[13].isEmpty()) System.arraycopy(Grid.parse(p[13]), 0, g.color, 0, 81);
            if (p.length > 11 && !p[11].isEmpty()) g.unpackUndo(p[11]);
            if (p.length > 12) g.unpackTimes(p[12]);
            else g.loggedFrom = g.seconds;
            if (p.length > 14 && !p[14].isEmpty()) g.unpackCheckpoint(p[14]);
            g.auto = p.length > 15 ? Integer.parseInt(p[15]) : g.autoNotes ? USED : g.started ? UNKNOWN : UNUSED;
            return g;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String packCheckpoint() {
        return Grid.format(checkpoint[0]) + pack(checkpoint[1]) + pack(checkpoint[2]) + Grid.format(checkpoint[3]);
    }

    private void unpackCheckpoint(String s) {
        checkpoint = new int[][]{Grid.parse(s.substring(0, 81)), new int[81], new int[81], Grid.parse(s.substring(405))};
        unpack(s.substring(81, 243), checkpoint[1]);
        unpack(s.substring(243, 405), checkpoint[2]);
    }

    /** Inicio del registro y, por cada celda con hora, fila, columna y segundo. */
    private String packTimes() {
        StringBuilder sb = new StringBuilder().append(loggedFrom);
        for (int i = 0; i < 81; i++) if (when[i] > 0) sb.append(',').append(i / 9).append(i % 9).append(when[i]);
        return sb.toString();
    }

    private void unpackTimes(String text) {
        String[] t = text.split(",");
        loggedFrom = Integer.parseInt(t[0]);
        for (int k = 1; k < t.length; k++)
            when[(t[k].charAt(0) - '0') * 9 + t[k].charAt(1) - '0'] = Integer.parseInt(t[k].substring(2));
    }

    /** Historial, del paso más reciente al más antiguo. De cada uno solo se guardan las celdas que cambian. */
    private String packUndo() {
        if (undo.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("2:");
        int[][] newer = {val, manual, elim, color};
        for (int[][] s : undo) {
            if (newer[0] != val) sb.append(',');
            for (int i = 0; i < 81; i++) {
                if (s[0][i] == newer[0][i] && s[1][i] == newer[1][i] && s[2][i] == newer[2][i]
                        && s[3][i] == newer[3][i]) continue;
                sb.append((char) ('0' + i / 9)).append((char) ('0' + i % 9)).append(s[0][i]);
                pack(sb, s[1][i]);
                pack(sb, s[2][i]);
                sb.append(s[3][i]);
            }
            newer = s;
        }
        return sb.toString();
    }

    private void unpackUndo(String text) {
        // Hasta la 1.8 no había colores y cada celda ocupaba un carácter menos.
        boolean colors = text.startsWith("2:");
        int[][] s = {val, manual, elim, color};
        for (String step : (colors ? text.substring(2) : text).split(",", -1)) {
            s = new int[][]{s[0].clone(), s[1].clone(), s[2].clone(), s[3].clone()};
            for (int k = 0; k < step.length(); k += colors ? 8 : 7) {
                int i = (step.charAt(k) - '0') * 9 + step.charAt(k + 1) - '0';
                s[0][i] = step.charAt(k + 2) - '0';
                s[1][i] = unpack(step, k + 3);
                s[2][i] = unpack(step, k + 5);
                if (colors) s[3][i] = step.charAt(k + 7) - '0';
            }
            undo.addLast(s);
        }
    }

    private static void pack(StringBuilder sb, int x) {
        sb.append((char) ('0' + (x >> 5))).append((char) ('0' + (x & 31)));
    }

    private static int unpack(String s, int at) { return (s.charAt(at) - '0') << 5 | (s.charAt(at + 1) - '0'); }

    private static String pack(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int x : a) pack(sb, x);
        return sb.toString();
    }

    private static void unpack(String s, int[] a) {
        for (int i = 0; i < 81; i++) a[i] = unpack(s, 2 * i);
    }
}
