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
    public boolean autoNotes, started, done;
    public int seconds, mistakes, hints;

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

    /** Notas visibles según el modo. */
    public int[] notes() {
        if (!autoNotes) return manual;
        int[] n = Grid.candidates(val);
        for (int i = 0; i < 81; i++) n[i] &= ~elim[i];
        return n;
    }

    private void remember() {
        undo.push(new int[][]{val.clone(), manual.clone(), elim.clone()});
        if (undo.size() > 300) undo.removeLast();
    }

    public boolean canUndo() { return !undo.isEmpty() && !done; }

    public void undo() {
        if (!canUndo()) return;
        int[][] s = undo.pop();
        System.arraycopy(s[0], 0, val, 0, 81);
        System.arraycopy(s[1], 0, manual, 0, 81);
        System.arraycopy(s[2], 0, elim, 0, 81);
    }

    /** Coloca un número. Devuelve false si la celda no se puede cambiar. */
    public boolean place(int c, int d, boolean cleanNotes) {
        if (done || given(c) || val[c] == d) return false;
        remember();
        started = true;
        val[c] = d;
        manual[c] = 0;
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

    public void restart() {
        System.arraycopy(puzzle, 0, val, 0, 81);
        Arrays.fill(manual, 0);
        Arrays.fill(elim, 0);
        undo.clear();
        seconds = mistakes = hints = 0;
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
                + "|" + seconds + "|" + mistakes + "|" + hints;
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
            return g;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String pack(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int x : a) sb.append((char) ('0' + (x >> 5))).append((char) ('0' + (x & 31)));
        return sb.toString();
    }

    private static void unpack(String s, int[] a) {
        for (int i = 0; i < 81; i++) a[i] = (s.charAt(2 * i) - '0') << 5 | (s.charAt(2 * i + 1) - '0');
    }
}
