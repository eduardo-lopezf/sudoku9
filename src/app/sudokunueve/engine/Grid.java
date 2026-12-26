package app.sudokunueve.engine;

import java.util.Random;

/** Geometría del tablero, candidatos y resolución por fuerza bruta. */
public final class Grid {
    public static final int ALL = 0x1FF;
    /** 0-8 filas, 9-17 columnas, 18-26 bloques. */
    public static final int[][] UNITS = new int[27][9];
    public static final int[][] PEERS = new int[81][20];
    private static final boolean[][] SEES = new boolean[81][81];

    static {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                UNITS[i][j] = i * 9 + j;
                UNITS[9 + i][j] = j * 9 + i;
                UNITS[18 + i][j] = (i / 3 * 3 + j / 3) * 9 + i % 3 * 3 + j % 3;
            }
        }
        for (int a = 0; a < 81; a++) {
            int n = 0;
            for (int b = 0; b < 81; b++) {
                if (a != b && (row(a) == row(b) || col(a) == col(b) || box(a) == box(b))) {
                    PEERS[a][n++] = b;
                    SEES[a][b] = true;
                }
            }
        }
    }

    private Grid() {}

    public static int row(int c) { return c / 9; }
    public static int col(int c) { return c % 9; }
    public static int box(int c) { return c / 27 * 3 + c % 9 / 3; }
    public static boolean sees(int a, int b) { return SEES[a][b]; }
    public static int bit(int d) { return 1 << (d - 1); }
    public static int digit(int mask) { return Integer.numberOfTrailingZeros(mask) + 1; }

    public static int[] parse(String s) {
        int[] v = new int[81];
        for (int i = 0; i < 81; i++) {
            char ch = s.charAt(i);
            v[i] = ch >= '1' && ch <= '9' ? ch - '0' : 0;
        }
        return v;
    }

    public static String format(int[] v) {
        StringBuilder sb = new StringBuilder(81);
        for (int x : v) sb.append(x);
        return sb.toString();
    }

    public static int[] candidates(int[] val) {
        int[] c = new int[81];
        for (int i = 0; i < 81; i++) {
            if (val[i] != 0) continue;
            int m = ALL;
            for (int p : PEERS[i]) if (val[p] != 0) m &= ~bit(val[p]);
            c[i] = m;
        }
        return c;
    }

    /** Cuenta soluciones hasta {@code limit}; deja la última hallada en {@code out} si no es null. */
    public static int solve(int[] puzzle, int limit, int[] out, Random rnd) {
        int[] r = new int[9], c = new int[9], b = new int[9];
        int[] v = puzzle.clone();
        for (int i = 0; i < 81; i++) {
            if (v[i] == 0) continue;
            int m = bit(v[i]);
            if (((r[row(i)] | c[col(i)] | b[box(i)]) & m) != 0) return 0;
            r[row(i)] |= m; c[col(i)] |= m; b[box(i)] |= m;
        }
        return search(v, r, c, b, limit, out, rnd);
    }

    private static int search(int[] v, int[] r, int[] c, int[] b, int limit, int[] out, Random rnd) {
        int best = -1, bestMask = 0, bestN = 10;
        for (int i = 0; i < 81 && bestN > 1; i++) {
            if (v[i] != 0) continue;
            int m = ALL & ~(r[row(i)] | c[col(i)] | b[box(i)]);
            int n = Integer.bitCount(m);
            if (n < bestN) { best = i; bestMask = m; bestN = n; }
        }
        if (best < 0) {
            if (out != null) System.arraycopy(v, 0, out, 0, 81);
            return 1;
        }
        int found = 0;
        int ro = row(best), co = col(best), bo = box(best);
        int start = rnd == null ? 0 : rnd.nextInt(9);
        for (int k = 0; k < 9 && found < limit; k++) {
            int m = 1 << (start + k) % 9;
            if ((bestMask & m) == 0) continue;
            v[best] = digit(m); r[ro] |= m; c[co] |= m; b[bo] |= m;
            found += search(v, r, c, b, limit - found, out, rnd);
            v[best] = 0; r[ro] &= ~m; c[co] &= ~m; b[bo] &= ~m;
        }
        return found;
    }

    /** Variante equivalente (misma dificultad): permuta dígitos, filas, columnas y transpone. */
    public static int[] shuffle(int[] p, Random rnd) { return shuffle(p, new int[81], rnd)[0]; }

    /** Igual, transformando a la vez los candidatos: {tablero, candidatos}. */
    public static int[][] shuffle(int[] p, int[] cand, Random rnd) {
        int[] digits = perm(9, rnd), rows = lines(rnd), cols = lines(rnd);
        boolean transpose = rnd.nextBoolean();
        int[][] out = new int[2][81];
        for (int i = 0; i < 81; i++) {
            int src = rows[row(i)] * 9 + cols[col(i)];
            int x = p[src] == 0 ? 0 : digits[p[src] - 1] + 1;
            int to = transpose ? col(i) * 9 + row(i) : i;
            out[0][to] = x;
            for (int d = 1; d <= 9; d++) if ((cand[src] & bit(d)) != 0) out[1][to] |= bit(digits[d - 1] + 1);
        }
        return out;
    }

    private static int[] lines(Random rnd) {
        int[] bands = perm(3, rnd), out = new int[9];
        for (int b = 0; b < 3; b++) {
            int[] in = perm(3, rnd);
            for (int k = 0; k < 3; k++) out[b * 3 + k] = bands[b] * 3 + in[k];
        }
        return out;
    }

    static int[] perm(int n, Random rnd) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            int j = rnd.nextInt(i + 1);
            a[i] = a[j];
            a[j] = i;
        }
        return a;
    }
}
