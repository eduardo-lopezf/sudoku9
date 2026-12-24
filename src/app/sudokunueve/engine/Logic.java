package app.sudokunueve.engine;

import static app.sudokunueve.engine.Grid.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Resuelve como una persona: busca siempre la técnica más sencilla disponible. */
public final class Logic {
    public static final String[] LEVELS = {"Fácil", "Medio", "Difícil", "Experto", "Maestro",
            "Extremo I", "Extremo II", "Extremo III", "Pocos números"};
    public static final int EXTREME = 5, SPARSE = 8;

    private final int[] val, cand;

    private Logic(int[] val, int[] cand) {
        this.val = val;
        this.cand = cand;
    }

    /** Siguiente paso, o null si ninguna técnica avanza. No modifica los arreglos. */
    public static Step next(int[] val, int[] cand) {
        Logic l = new Logic(val, cand);
        Step s;
        if ((s = l.fullHouse()) != null) return s;
        if ((s = l.hiddenSingle(18, 27, 0)) != null) return s;
        if ((s = l.nakedSingle()) != null) return s;
        if ((s = l.hiddenSingle(0, 18, 1)) != null) return s;
        if ((s = l.pointing()) != null) return s;
        if ((s = l.claiming()) != null) return s;
        if ((s = l.nakedSet(2, 2)) != null) return s;
        if ((s = l.hiddenSet(2, 2)) != null) return s;
        if ((s = l.nakedSet(3, 3)) != null) return s;
        if ((s = l.hiddenSet(3, 3)) != null) return s;
        if ((s = l.fish(2, 3)) != null) return s;
        if ((s = l.nakedSet(4, 3)) != null) return s;
        if ((s = l.skyscraper()) != null) return s;
        if ((s = l.xyWing()) != null) return s;
        if ((s = l.xyzWing()) != null) return s;
        if ((s = l.fish(3, 4)) != null) return s;
        if ((s = l.uniqueRectangle()) != null) return s;
        if ((s = l.wWing()) != null) return s;
        if ((s = l.digitChain()) != null) return s;
        if ((s = l.xyChain()) != null) return s;
        return l.contradiction();
    }

    /** Medidas de una resolución completa. */
    public static final class Profile {
        /** Técnica más alta necesaria (0-5), o -1 si la lógica no basta. */
        public int level;
        public int clues;
        /** Celdas colocadas antes de necesitar algo más que únicos. */
        public int wall = -1;
        /** Pasos de nivel extremo, y cuántos de ellos son contradicciones. */
        public int hard, contradictions;
        /** Suma de los números que hay que encadenar mentalmente en los pasos extremos. */
        public int load;
        /** Celdas que quedan por rellenar tras el último paso avanzado: el final fácil. */
        public int tail;
        /** Tramos difíciles, separados por al menos cinco celdas seguidas sin atasco. */
        public int zones;
        /** Pasos que piden algo más que únicos, y cuántos de ellos son patrones de nivel Maestro. */
        public int advanced, patterns;
        public final Map<String, Integer> steps = new TreeMap<>();
    }

    public static Profile profile(int[] puzzle) {
        Profile r = new Profile();
        int[] v = puzzle.clone(), c = candidates(v);
        for (int x : v) if (x != 0) r.clues++;
        int filled = r.clues, last = -100;
        r.tail = 81 - r.clues;
        while (filled < 81) {
            Step s = next(v, c);
            if (s == null) {
                r.level = -1;
                return r;
            }
            r.level = Math.max(r.level, s.level);
            r.steps.merge(s.name, 1, Integer::sum);
            if (s.level == MASTER) r.patterns++;
            if (s.level >= 2) {
                r.advanced++;
                if (r.wall < 0) r.wall = filled - r.clues;
                if (filled - last >= 5) r.zones++;
                last = filled;
                r.tail = 81 - filled;
            }
            if (s.level == EXTREME) {
                r.hard++;
                r.load += s.chain.length;
                if (s.name.equals(CONTRADICTION)) r.contradictions++;
            }
            if (s.places()) filled++;
            s.apply(v, c);
        }
        if (r.wall < 0) r.wall = 81 - r.clues;
        return r;
    }

    /** Índice en LEVELS que corresponde al sudoku, o -1 si no da la talla para ninguno. */
    public static int grade(Profile p) {
        if (p.level < EXTREME) return p.level;
        if (p.hard < 2 || p.wall > (p.load < LOAD_III ? 15 : 20) || p.load > 120) return -1;
        return p.load < LOAD_II ? 5 : p.load < LOAD_III ? 6 : 7;
    }

    /** El Maestro queda a medio camino entre Experto y Extremo I: varios patrones y un atasco temprano. */
    public static boolean demanding(Profile p) {
        return p.level == MASTER && p.patterns >= 2 && p.wall <= 15 && p.advanced >= 6 && p.advanced <= 10;
    }

    public static final int MASTER = 4;
    /** Un Fácil enseña al menos estos números; con menos cuesta tanto buscar como en un Medio. */
    public static final int EASY_CLUES = 36;

    /** El Extremo III no solo pide un muro alto: la dificultad debe repartirse y durar. */
    public static boolean enduring(Profile p) {
        return p.tail <= MAX_TAIL && p.zones >= 2;
    }

    public static final int MAX_TAIL = 28;

    /** Variante de pocos números: tablero casi vacío, pero que además exige técnica. */
    public static boolean sparse(Profile p) {
        return p.clues <= SPARSE_CLUES && p.level >= 4 && p.wall <= 25 && p.load < LOAD_III;
    }

    public static final int SPARSE_CLUES = 22;
    /** Ajustados con sudokus de puntuación conocida: I ronda 5,5-6,9; II, 7; III, 8 o más. */
    static final int LOAD_II = 20, LOAD_III = 50;

    // ---- Nombres legibles ----

    public static String cellName(int c) { return "F" + (row(c) + 1) + "C" + (col(c) + 1); }

    private static String unitName(int u) {
        return (u < 9 ? "la fila " : u < 18 ? "la columna " : "el bloque ") + (u % 9 + 1);
    }

    private static String inUnit(int u) { return "en " + unitName(u); }

    private static String digitList(int mask) {
        List<String> l = new ArrayList<>();
        for (int d = 1; d <= 9; d++) if ((mask & bit(d)) != 0) l.add(String.valueOf(d));
        return join(l);
    }

    private static String cellList(int[] cells) {
        List<String> l = new ArrayList<>();
        for (int c : cells) l.add(cellName(c));
        return join(l);
    }

    private static String route(int[] cells) {
        StringBuilder sb = new StringBuilder();
        for (int c : cells) sb.append(sb.length() > 0 ? " → " : "").append(cellName(c));
        return sb.toString();
    }

    private static String join(List<String> l) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.size(); i++) {
            if (i > 0) sb.append(i == l.size() - 1 ? " y " : ", ");
            sb.append(l.get(i));
        }
        return sb.toString();
    }

    // ---- Únicos ----

    private Step place(String name, int level, int cell, int d, int[] context) {
        Step s = new Step(name, level);
        s.cells = new int[]{cell};
        s.context = context;
        s.placeCell = cell;
        s.placeDigit = d;
        s.digits = bit(d);
        return s;
    }

    private Step fullHouse() {
        for (int u = 26; u >= 0; u--) {
            int empty = -1, n = 0;
            for (int c : UNITS[u]) if (val[c] == 0) { empty = c; n++; }
            if (n != 1 || Integer.bitCount(cand[empty]) != 1) continue;
            int d = digit(cand[empty]);
            Step s = place("Última celda libre", 0, empty, d, UNITS[u]);
            s.where = "Solo queda una celda vacía " + inUnit(u) + ".";
            s.why = "El único número que falta es el " + d + ", así que va en " + cellName(empty) + ".";
            return s;
        }
        return null;
    }

    private Step hiddenSingle(int from, int to, int level) {
        for (int u = from; u < to; u++) {
            for (int d = 1; d <= 9; d++) {
                int[] p = positions(u, d);
                if (p.length != 1) continue;
                Step s = place("Único oculto", level, p[0], d, UNITS[u]);
                s.revealing = true;
                s.where = "Busca dónde puede ir el " + d + " " + inUnit(u) + ".";
                s.why = "Las demás celdas vacías no admiten el " + d + ". Solo cabe en " + cellName(p[0]) + ".";
                return s;
            }
        }
        return null;
    }

    private Step nakedSingle() {
        for (int c = 0; c < 81; c++) {
            if (val[c] != 0 || Integer.bitCount(cand[c]) != 1) continue;
            int d = digit(cand[c]), seen = 0;
            List<Integer> ctx = new ArrayList<>();
            for (int p : PEERS[c]) {
                if (val[p] != 0 && (seen & bit(val[p])) == 0) { seen |= bit(val[p]); ctx.add(p); }
            }
            Step s = place("Único candidato", 1, c, d, toArray(ctx));
            s.where = "Fíjate en la celda " + cellName(c) + ": ¿qué números le quedan?";
            s.why = "Todos los demás están descartados. Solo puede ser " + d + ".";
            return s;
        }
        return null;
    }

    // ---- Eliminaciones ----

    private int[] positions(int u, int d) {
        int n = 0;
        int[] t = new int[9];
        for (int c : UNITS[u]) if ((cand[c] & bit(d)) != 0) t[n++] = c;
        return java.util.Arrays.copyOf(t, n);
    }

    private static int[] toArray(List<Integer> l) {
        int[] a = new int[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }

    private static boolean contains(int[] a, int x) {
        for (int y : a) if (x == y) return true;
        return false;
    }

    /** Elimina {@code mask} de las celdas dadas; null si no quita nada. */
    private Step eliminate(String name, int level, int[] pattern, int[] from, int mask, int digits) {
        int[] e = new int[81];
        boolean any = false;
        for (int c : from) {
            if (contains(pattern, c)) continue;
            e[c] = cand[c] & mask;
            any |= e[c] != 0;
        }
        if (!any) return null;
        Step s = new Step(name, level);
        s.cells = pattern;
        s.elim = e;
        s.digits = digits;
        return s;
    }

    private static String discard(int mask) {
        return Integer.bitCount(mask) == 1 ? "el " + digitList(mask) : "los números " + digitList(mask);
    }

    private Step pointing() {
        for (int u = 18; u < 27; u++) for (int d = 1; d <= 9; d++) {
            int[] p = positions(u, d);
            if (p.length < 2 || p.length > 3) continue;
            boolean sameRow = true, sameCol = true;
            for (int c : p) { sameRow &= row(c) == row(p[0]); sameCol &= col(c) == col(p[0]); }
            if (!sameRow && !sameCol) continue;
            int line = sameRow ? row(p[0]) : 9 + col(p[0]);
            Step s = eliminate("Candidatos alineados", 2, p, UNITS[line], bit(d), bit(d));
            if (s == null) continue;
            s.context = UNITS[u];
            s.where = "Mira dónde puede ir el " + d + " " + inUnit(u) + ".";
            s.why = "Todas sus posiciones caen en " + unitName(line) + ". Por eso puedes descartar el " + d
                    + " en el resto de " + unitName(line) + ".";
            return s;
        }
        return null;
    }

    private Step claiming() {
        for (int u = 0; u < 18; u++) for (int d = 1; d <= 9; d++) {
            int[] p = positions(u, d);
            if (p.length < 2 || p.length > 3) continue;
            boolean same = true;
            for (int c : p) same &= box(c) == box(p[0]);
            if (!same) continue;
            int b = 18 + box(p[0]);
            Step s = eliminate("Candidatos confinados", 2, p, UNITS[b], bit(d), bit(d));
            if (s == null) continue;
            s.context = UNITS[u];
            s.where = "Mira dónde puede ir el " + d + " " + inUnit(u) + ".";
            s.why = "Todas sus posiciones están en " + unitName(b) + ". Por eso puedes descartar el " + d
                    + " en el resto de ese bloque.";
            return s;
        }
        return null;
    }

    private static final String[] SETS = {"", "", "Pareja", "Trío", "Cuarteto"};

    private Step nakedSet(int n, int level) {
        for (int u = 0; u < 27; u++) {
            for (int sel = 1; sel < 512; sel++) {
                if (Integer.bitCount(sel) != n) continue;
                int mask = 0;
                boolean ok = true;
                int[] p = new int[n];
                for (int i = 0, k = 0; i < 9 && ok; i++) {
                    if ((sel >> i & 1) == 0) continue;
                    int c = UNITS[u][i];
                    ok = val[c] == 0;
                    mask |= cand[c];
                    p[k++] = c;
                }
                if (!ok || Integer.bitCount(mask) != n) continue;
                Step s = eliminate(SETS[n] + (n == 2 ? " desnuda" : " desnudo"), level, p, UNITS[u], mask, mask);
                if (s == null) continue;
                s.context = UNITS[u];
                s.where = "Compara los candidatos de " + cellList(p) + ".";
                s.why = "Esas " + n + " celdas se reparten " + discard(mask)
                        + ", así que puedes descartarlos en el resto de " + unitName(u) + ".";
                return s;
            }
        }
        return null;
    }

    private Step hiddenSet(int n, int level) {
        for (int u = 0; u < 27; u++) {
            for (int digits = 1; digits < 512; digits++) {
                if (Integer.bitCount(digits) != n) continue;
                int present = 0, k = 0;
                int[] p = new int[n];
                boolean ok = true;
                for (int c : UNITS[u]) {
                    if ((cand[c] & digits) == 0) continue;
                    present |= cand[c] & digits;
                    if (k == n) { ok = false; break; }
                    p[k++] = c;
                }
                if (!ok || k != n || present != digits) continue;
                int[] e = new int[81];
                boolean any = false;
                for (int c : p) { e[c] = cand[c] & ~digits; any |= e[c] != 0; }
                if (!any) continue;
                Step s = new Step(SETS[n] + (n == 2 ? " oculta" : " oculto"), level);
                s.cells = p;
                s.context = UNITS[u];
                s.elim = e;
                s.digits = digits;
                s.where = "Busca " + discard(digits) + " " + inUnit(u) + ".";
                s.why = "Solo caben en " + cellList(p) + ", así que esas celdas no pueden contener otra cosa.";
                return s;
            }
        }
        return null;
    }

    private Step fish(int n, int level) {
        for (int d = 1; d <= 9; d++) for (int base = 0; base < 18; base += 9) {
            int[] lines = new int[9];
            for (int i = 0; i < 9; i++)
                for (int j = 0; j < 9; j++)
                    if ((cand[UNITS[base + i][j]] & bit(d)) != 0) lines[i] |= 1 << j;
            for (int sel = 1; sel < 512; sel++) {
                if (Integer.bitCount(sel) != n) continue;
                int cover = 0;
                boolean ok = true;
                for (int i = 0; i < 9; i++) if ((sel >> i & 1) != 0) { ok &= lines[i] != 0; cover |= lines[i]; }
                if (!ok || Integer.bitCount(cover) != n) continue;
                List<Integer> pat = new ArrayList<>(), from = new ArrayList<>();
                List<String> baseN = new ArrayList<>(), coverN = new ArrayList<>();
                for (int i = 0; i < 9; i++) if ((sel >> i & 1) != 0) baseN.add("" + (i + 1));
                for (int j = 0; j < 9; j++) {
                    if ((cover >> j & 1) == 0) continue;
                    coverN.add("" + (j + 1));
                    for (int i = 0; i < 9; i++) {
                        int c = UNITS[base + i][j];
                        if ((cand[c] & bit(d)) == 0) continue;
                        ((sel >> i & 1) != 0 ? pat : from).add(c);
                    }
                }
                Step s = eliminate(n == 2 ? "X-Wing" : "Pez espada", level, toArray(pat), toArray(from), bit(d), bit(d));
                if (s == null) continue;
                String b = base == 0 ? "filas " : "columnas ", o = base == 0 ? "columnas " : "filas ";
                s.where = "Sigue el " + d + " en las " + b + join(baseN) + ".";
                s.why = "En esas " + b + "el " + d + " solo cabe en las " + o + join(coverN)
                        + ". Puedes descartarlo en el resto de esas " + o.trim() + ".";
                return s;
            }
        }
        return null;
    }

    private Step skyscraper() {
        for (int d = 1; d <= 9; d++) for (int base = 0; base < 18; base += 9) {
            for (int a = 0; a < 8; a++) {
                int[] pa = positions(base + a, d);
                if (pa.length != 2) continue;
                for (int b = a + 1; b < 9; b++) {
                    int[] pb = positions(base + b, d);
                    if (pb.length != 2) continue;
                    for (int x = 0; x < 2; x++) for (int y = 0; y < 2; y++) {
                        boolean linked = base == 0 ? col(pa[x]) == col(pb[y]) : row(pa[x]) == row(pb[y]);
                        if (!linked) continue;
                        int e1 = pa[1 - x], e2 = pb[1 - y];
                        Step s = eliminate("Rascacielos", 4, new int[]{pa[0], pa[1], pb[0], pb[1]},
                                common(e1, e2), bit(d), bit(d));
                        if (s == null) continue;
                        s.where = "El " + d + " tiene solo dos sitios en " + unitName(base + a) + " y en "
                                + unitName(base + b) + ".";
                        s.why = "Al menos una de las puntas, " + cellName(e1) + " o " + cellName(e2)
                                + ", será " + d + ". Descártalo en las celdas que ven a ambas.";
                        return s;
                    }
                }
            }
        }
        return null;
    }

    private static int[] common(int... cells) {
        List<Integer> l = new ArrayList<>();
        for (int c = 0; c < 81; c++) {
            boolean all = true;
            for (int x : cells) all &= sees(c, x);
            if (all) l.add(c);
        }
        return toArray(l);
    }

    private Step xyWing() {
        for (int p = 0; p < 81; p++) {
            if (Integer.bitCount(cand[p]) != 2) continue;
            for (int a : PEERS[p]) {
                if (Integer.bitCount(cand[a]) != 2 || Integer.bitCount(cand[a] & cand[p]) != 1) continue;
                int z = cand[a] & ~cand[p];
                for (int b : PEERS[p]) {
                    if (b <= a || cand[b] != ((cand[p] & ~cand[a]) | z)) continue;
                    Step s = eliminate("XY-Wing", 4, new int[]{p, a, b}, common(a, b), z, cand[p] | z);
                    if (s == null) continue;
                    wingText(s, p, a, b, z);
                    return s;
                }
            }
        }
        return null;
    }

    private Step xyzWing() {
        for (int p = 0; p < 81; p++) {
            if (Integer.bitCount(cand[p]) != 3) continue;
            for (int a : PEERS[p]) {
                if (Integer.bitCount(cand[a]) != 2 || (cand[a] & ~cand[p]) != 0) continue;
                for (int b : PEERS[p]) {
                    if (b <= a || Integer.bitCount(cand[b]) != 2 || (cand[b] & ~cand[p]) != 0 || cand[a] == cand[b]) continue;
                    int z = cand[a] & cand[b];
                    Step s = eliminate("XYZ-Wing", 4, new int[]{p, a, b}, common(p, a, b), z, cand[p]);
                    if (s == null) continue;
                    wingText(s, p, a, b, z);
                    return s;
                }
            }
        }
        return null;
    }

    private void wingText(Step s, int p, int a, int b, int z) {
        s.where = "Parte de " + cellName(p) + " y compárala con " + cellName(a) + " y " + cellName(b) + ".";
        s.why = "Valga lo que valga " + cellName(p) + ", una de las tres celdas será " + digit(z)
                + ". Descártalo en las celdas que las ven" + (s.name.equals("XY-Wing") ? " (" + cellName(a) + " y " + cellName(b) + ")" : "") + ".";
    }

    // ---- Técnicas extremas ----

    /** Cuatro celdas en dos filas, dos columnas y dos bloques no pueden compartir solo dos números. */
    private Step uniqueRectangle() {
        for (int a = 0; a < 81; a++) {
            int pair = cand[a];
            if (Integer.bitCount(pair) != 2) continue;
            for (int b : UNITS[row(a)]) {
                if (b == a || cand[b] != pair) continue;
                for (int c : UNITS[9 + col(a)]) {
                    if (c == a || cand[c] != pair) continue;
                    int d = row(c) * 9 + col(b);
                    if ((box(a) == box(b)) == (box(a) == box(c)) || (cand[d] & pair) != pair || cand[d] == pair) continue;
                    int[] e = new int[81];
                    e[d] = pair;
                    Step s = new Step("Rectángulo único", EXTREME);
                    s.cells = new int[]{a, b, c, d};
                    s.elim = e;
                    s.digits = pair;
                    s.chain = new int[]{a, b, c, d};
                    s.where = "Mira el rectángulo que forman " + cellList(s.cells) + ".";
                    s.why = "Si las cuatro celdas quedaran solo con " + digitList(pair)
                            + " se podrían intercambiar y habría dos soluciones. Por eso " + cellName(d)
                            + " no puede ser ninguno de los dos.";
                    return s;
                }
            }
        }
        return null;
    }

    /** Dos celdas con la misma pareja, unidas por un número que solo tiene dos sitios en una unidad. */
    private Step wWing() {
        for (int a = 0; a < 81; a++) {
            if (Integer.bitCount(cand[a]) != 2) continue;
            for (int b = a + 1; b < 81; b++) {
                if (cand[b] != cand[a] || sees(a, b)) continue;
                for (int x = 1; x <= 9; x++) {
                    if ((cand[a] & bit(x)) == 0) continue;
                    int z = cand[a] & ~bit(x);
                    for (int u = 0; u < 27; u++) {
                        int[] p = positions(u, x);
                        if (p.length != 2 || contains(p, a) || contains(p, b)) continue;
                        if (!(sees(a, p[0]) && sees(b, p[1]) || sees(a, p[1]) && sees(b, p[0]))) continue;
                        Step s = eliminate("W-Wing", EXTREME, new int[]{a, b, p[0], p[1]}, common(a, b), z, cand[a]);
                        if (s == null) continue;
                        s.chain = s.cells;
                        s.where = cellName(a) + " y " + cellName(b) + " tienen los mismos dos candidatos, "
                                + digitList(cand[a]) + ". Mira dónde cabe el " + x + " " + inUnit(u) + ".";
                        s.why = "El " + x + " irá en " + cellName(p[0]) + " o en " + cellName(p[1])
                                + ", así que " + cellName(a) + " y " + cellName(b) + " no pueden ser " + x
                                + " a la vez. Una de las dos será " + digit(z) + ": descártalo donde ven ambas.";
                        return s;
                    }
                }
            }
        }
        return null;
    }

    private static final int MAX_CHAIN = 10;

    /** Cadena de un solo número que alterna "si aquí no, entonces allí" y "si allí sí, entonces aquí no". */
    private Step digitChain() {
        Step best = null;
        for (int d = 1; d <= 9; d++) {
            List<List<Integer>> strong = new ArrayList<>();
            for (int i = 0; i < 81; i++) strong.add(new ArrayList<>());
            for (int u = 0; u < 27; u++) {
                int[] p = positions(u, d);
                if (p.length != 2) continue;
                strong.get(p[0]).add(p[1]);
                strong.get(p[1]).add(p[0]);
            }
            for (int start = 0; start < 81; start++) {
                if (strong.get(start).isEmpty()) continue;
                // Estado: celda que sería d si start no lo es. prev guarda la celda descartada intermedia.
                int[] via = new int[81], from = new int[81], len = new int[81];
                List<Integer> queue = new ArrayList<>();
                for (int n : strong.get(start)) if (len[n] == 0) { len[n] = 2; via[n] = -1; from[n] = start; queue.add(n); }
                for (int q = 0; q < queue.size(); q++) {
                    int on = queue.get(q);
                    if (len[on] >= (best == null ? MAX_CHAIN + 1 : best.chain.length)) break;
                    if (on != start && len[on] > 2) {
                        List<Integer> path = new ArrayList<>();
                        for (int x = on; x != start; x = from[x]) { path.add(0, x); if (via[x] >= 0) path.add(0, via[x]); }
                        path.add(0, start);
                        int[] cells = toArray(path);
                        Step s = eliminate("Cadena de un número", EXTREME, cells, common(start, on), bit(d), bit(d));
                        if (s != null) {
                            s.chain = cells;
                            s.where = "Sigue el " + d + " por este camino: " + route(cells) + ".";
                            s.why = "Si " + cellName(start) + " no es " + d + ", la cadena obliga a que lo sea "
                                    + cellName(on) + ". Una de las dos lo será: descarta el " + d + " donde ven ambas.";
                            best = s;
                            break;
                        }
                    }
                    for (int off = 0; off < 81; off++) {
                        if ((cand[off] & bit(d)) == 0 || !sees(on, off) || off == start) continue;
                        for (int n : strong.get(off)) {
                            if (n == on || n == start || len[n] != 0) continue;
                            len[n] = len[on] + 2;
                            via[n] = off;
                            from[n] = on;
                            queue.add(n);
                        }
                    }
                }
            }
        }
        return best;
    }

    /** Cadena de celdas con dos candidatos: si la primera no es z, la última lo es. */
    private Step xyChain() {
        Step best = null;
        for (int start = 0; start < 81; start++) {
            if (Integer.bitCount(cand[start]) != 2) continue;
            for (int z = 1; z <= 9; z++) {
                if ((cand[start] & bit(z)) == 0) continue;
                // Estado: celda * 10 + valor que toma.
                int[] from = new int[810], len = new int[810];
                int s0 = start * 10 + digit(cand[start] & ~bit(z));
                len[s0] = 1;
                List<Integer> queue = new ArrayList<>();
                queue.add(s0);
                search:
                for (int q = 0; q < queue.size(); q++) {
                    int st = queue.get(q), cell = st / 10, val = st % 10;
                    if (len[st] + 1 >= (best == null ? MAX_CHAIN + 1 : best.chain.length)) break;
                    for (int n : PEERS[cell]) {
                        if (n == start || Integer.bitCount(cand[n]) != 2 || (cand[n] & bit(val)) == 0) continue;
                        int nv = digit(cand[n] & ~bit(val)), ns = n * 10 + nv;
                        if (len[ns] != 0) continue;
                        len[ns] = len[st] + 1;
                        from[ns] = st;
                        queue.add(ns);
                        if (nv != z) continue;
                        List<Integer> path = new ArrayList<>();
                        for (int x = ns; x != s0; x = from[x]) path.add(0, x / 10);
                        path.add(0, start);
                        int[] cells = toArray(path);
                        Step s = eliminate("Cadena XY", EXTREME, cells, common(start, n), bit(z), bit(z));
                        if (s == null) continue;
                        s.chain = cells;
                        s.where = "Recorre estas celdas de dos candidatos: " + route(cells) + ".";
                        s.why = "Si " + cellName(start) + " no es " + z + ", cada celda fuerza la siguiente y "
                                + cellName(n) + " acaba siendo " + z + ". Una de las dos lo será: descarta el " + z
                                + " donde ven ambas.";
                        best = s;
                        break search;
                    }
                }
            }
        }
        return best;
    }

    static final String CONTRADICTION = "Contradicción";

    /** Supone cada candidato y se queda con la contradicción que exige encadenar menos números. */
    private Step contradiction() {
        int[] best = null;
        String broken = "";
        for (int c = 0; c < 81; c++) {
            for (int d = 1; d <= 9; d++) {
                if ((cand[c] & bit(d)) == 0) continue;
                Trial t = new Trial(c, d);
                if (t.broken == null || best != null && t.path.length >= best.length) continue;
                best = t.path;
                broken = t.broken;
            }
        }
        if (best == null) return null;
        int c = best[0] / 10, d = best[0] % 10;
        int[] e = new int[81];
        e[c] = bit(d);
        Step s = new Step(CONTRADICTION, EXTREME);
        s.cells = new int[]{c};
        s.elim = e;
        s.digits = bit(d);
        s.chain = best;
        s.trial = true;
        s.where = "Prueba qué pasaría si " + cellName(c) + " fuera " + d + ".";
        StringBuilder sb = new StringBuilder("Entonces ");
        if (best.length > 1) {
            sb.append(best.length == 2 ? "se obliga a " : "se obligan ");
            for (int i = 1; i < best.length && i <= 6; i++)
                sb.append(i > 1 ? ", " : "").append(cellName(best[i] / 10)).append("=").append(best[i] % 10);
            if (best.length > 7) sb.append("… (síguelo en el tablero)");
            sb.append(" y ");
        }
        s.why = sb + broken + ". Por tanto, " + cellName(c) + " no puede ser " + d + ".";
        return s;
    }

    /** Prueba de un candidato rellenando únicos; recuerda la causa de cada descarte para aislar lo esencial. */
    private final class Trial {
        String broken;
        /** Números necesarios para la contradicción, en orden: celda * 10 + dígito. */
        int[] path;
        private final int[] v = val.clone(), k = cand.clone();
        /** cause[celda * 10 + dígito]: colocación que lo descartó, o -1 si ya estaba descartado. */
        private final int[] cause = new int[810];
        private final List<Integer> placed = new ArrayList<>();
        private final List<int[]> reasons = new ArrayList<>();

        Trial(int cell, int d) {
            java.util.Arrays.fill(cause, -1);
            put(cell, d, new int[0]);
            for (int i = 0; i < placed.size(); i++) if (scan()) return;
        }

        private void put(int c, int d, int[] why) {
            int id = placed.size();
            placed.add(c * 10 + d);
            reasons.add(why);
            v[c] = d;
            for (int o = 1; o <= 9; o++) if (o != d && (k[c] & bit(o)) != 0) cause[c * 10 + o] = id;
            k[c] = 0;
            for (int p : PEERS[c]) if ((k[p] & bit(d)) != 0) {
                k[p] &= ~bit(d);
                cause[p * 10 + d] = id;
            }
        }

        private int[] cellCauses(int c, int except) {
            List<Integer> l = new ArrayList<>();
            for (int o = 1; o <= 9; o++) if (o != except && cause[c * 10 + o] >= 0) l.add(cause[c * 10 + o]);
            return toArray(l);
        }

        private int[] unitCauses(int u, int d, int except) {
            List<Integer> l = new ArrayList<>();
            for (int c : UNITS[u]) if (c != except && cause[c * 10 + d] >= 0) l.add(cause[c * 10 + d]);
            return toArray(l);
        }

        /** Una oleada de únicos. Devuelve true al romperse algo. */
        private boolean scan() {
            for (int c = 0; c < 81; c++) {
                if (v[c] == 0 && k[c] == 0) return fail(cellName(c) + " se queda sin números posibles", cellCauses(c, 0));
            }
            List<int[]> next = new ArrayList<>(), why = new ArrayList<>();
            for (int u = 0; u < 27; u++) for (int d = 1; d <= 9; d++) {
                int n = 0, last = -1;
                boolean has = false;
                for (int c : UNITS[u]) {
                    has |= v[c] == d;
                    if ((k[c] & bit(d)) != 0) { n++; last = c; }
                }
                if (has) continue;
                if (n == 0) return fail("el " + d + " ya no cabe " + inUnit(u), unitCauses(u, d, -1));
                if (n == 1) { next.add(new int[]{last, d}); why.add(unitCauses(u, d, last)); }
            }
            for (int c = 0; c < 81; c++) if (Integer.bitCount(k[c]) == 1) {
                int d = digit(k[c]);
                next.add(new int[]{c, d});
                why.add(cellCauses(c, d));
            }
            for (int i = 0; i < next.size(); i++) {
                int c = next.get(i)[0], d = next.get(i)[1];
                if (v[c] == 0 && (k[c] & bit(d)) != 0) put(c, d, why.get(i));
            }
            return false;
        }

        private boolean fail(String msg, int[] why) {
            broken = msg;
            boolean[] need = new boolean[placed.size()];
            need[0] = true;
            for (int w : why) need[w] = true;
            for (int i = need.length - 1; i > 0; i--) if (need[i]) for (int w : reasons.get(i)) need[w] = true;
            List<Integer> l = new ArrayList<>();
            for (int i = 0; i < need.length; i++) if (need[i]) l.add(placed.get(i));
            path = toArray(l);
            return true;
        }
    }
}
