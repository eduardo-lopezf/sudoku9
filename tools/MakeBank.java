import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Completa el banco de sudokus: MakeBank archivo segundos porNivel [desdeNivel [hastaNivel]].
 * Una línea por sudoku: nivel + 81 dígitos. En esos niveles sustituye, en su mismo sitio, los que no cumplen
 * {@link Logic#fits} y añade por el final los que faltan; así vale lo que la app apuntó como ya jugado.
 * No usar con daily.txt: los retos diarios salen de él y cambiarían.
 */
public class MakeBank {
    static final int LEVELS = Logic.LEVELS.length;
    static final int[] MIN_CLUES = {Logic.EASY_CLUES, 30};

    public static void main(String[] a) throws Exception {
        Path file = Path.of(a[0]);
        long end = System.nanoTime() + Long.parseLong(a[1]) * 1_000_000_000L;
        int quota = Integer.parseInt(a[2]), from = a.length > 3 ? Integer.parseInt(a[3]) : 0;
        int to = a.length > 4 ? Integer.parseInt(a[4]) : LEVELS - 1;
        List<List<String>> bank = new ArrayList<>();
        for (int i = 0; i < LEVELS; i++) bank.add(new ArrayList<>());
        List<String> old = Files.exists(file) ? Files.readAllLines(file) : new ArrayList<>();
        // Null deja el hueco del que hay que sustituir.
        List<String> kept = old.parallelStream().map(s -> {
            int l = s.charAt(0) - '0';
            return l < from || l > to || Logic.fits(Logic.profile(Grid.parse(s.substring(1))), l) ? s.substring(1) : null;
        }).collect(Collectors.toList());
        for (int i = 0; i < old.size(); i++) bank.get(old.get(i).charAt(0) - '0').add(kept.get(i));
        for (int l = from; l <= to; l++) System.out.println(Logic.LEVELS[l] + ": sobran " + Collections.frequency(bank.get(l), null));
        int n = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
        List<Thread> ts = new ArrayList<>();
        for (int t = 0; t < n; t++) {
            // Depende de lo que ya hay: con la misma semilla, ampliar volvería a encontrar los mismos.
            Random rnd = new Random(2026L * 1000 + from * 100 + t + 1_000_000L * old.size());
            Thread th = new Thread(() -> {
                while (System.nanoTime() < end) {
                    List<Integer> open = new ArrayList<>();
                    synchronized (bank) {
                        for (int l = from; l <= to; l++) if (missing(bank.get(l), quota)) open.add(l);
                    }
                    if (open.isEmpty()) return;
                    int target = open.get(rnd.nextInt(open.size()));
                    int[] p = target == Logic.SPARSE ? digSparse(rnd)
                            : dig(rnd, target < 2 ? MIN_CLUES[target] + rnd.nextInt(4) : 0);
                    if (p == null) continue;
                    Logic.Profile r = Logic.profile(p);
                    int level = target == Logic.SPARSE ? target : Logic.grade(r);
                    // Un sudoku fácil con pocas pistas cansa: solo valen los densos.
                    if (!open.contains(level) || level < 2 && target > 1) continue;
                    if (level == Logic.SPARSE - 1) {
                        if ((p = refine(p, r, rnd)) == null) continue;
                    } else if (!Logic.fits(r, level) || !stable(p, level, rnd)) continue;
                    synchronized (bank) {
                        List<String> l = bank.get(level);
                        String s = Grid.format(p);
                        if (!missing(l, quota) || l.contains(s)) continue;
                        int gap = l.indexOf(null);
                        if (gap < 0) l.add(s); else l.set(gap, s);
                    }
                }
            });
            th.start();
            ts.add(th);
        }
        for (Thread t : ts) while (t.isAlive()) {
            t.join(30_000);
            write(file, bank);
        }
        write(file, bank);
        for (int i = 0; i < LEVELS; i++) System.out.println(Logic.LEVELS[i] + ": " + (bank.get(i).size() - Collections.frequency(bank.get(i), null)));
    }

    static boolean missing(List<String> l, int quota) { return l.size() < quota || l.contains(null); }

    /** Los huecos sin llenar no se escriben: si se acaba el tiempo, el nivel queda más corto y otra pasada lo completa por el final. */
    static void write(Path file, List<List<String>> bank) throws Exception {
        StringBuilder sb = new StringBuilder();
        synchronized (bank) {
            for (int i = 0; i < LEVELS; i++) for (String s : bank.get(i)) if (s != null) sb.append(i).append(s).append('\n');
        }
        Files.write(file, sb.toString().getBytes("US-ASCII"));
    }

    /**
     * Un sudoku se juega siempre transformado y el camino depende del orden de búsqueda: diez variantes suyas tienen que seguir
     * en su nivel. En Maestro se perdona una.
     */
    static boolean stable(int[] p, int level, Random rnd) {
        int bad = 0, tail = 0, zones = 0;
        for (int i = 0; i < 10; i++) {
            Logic.Profile r = Logic.profile(Grid.shuffle(p, rnd));
            // El reparto de un Extremo III se mira en el conjunto de las variantes.
            boolean ok = level == Logic.SPARSE - 1 ? Logic.grade(r) == level : Logic.fits(r, level);
            if (!ok && ++bad > (level == Logic.MASTER ? 1 : 0)) return false;
            tail += r.tail;
            zones += r.zones;
        }
        return level != Logic.SPARSE - 1 || tail <= 10 * (Logic.MAX_TAIL + 1) && zones >= 18;
    }

    /**
     * Casi ningún tablero con la carga de un Extremo III la reparte bien y aguanta las variantes. En vez de descartarlo, cambia de
     * sitio alguna pareja de pistas: primero hasta acortar el final fácil y después hasta que sea estable. Devuelve null si no lo
     * consigue. De cada tablero sale uno como mucho, para que no se parezcan.
     */
    static int[] refine(int[] p, Logic.Profile r, Random rnd) {
        if (Logic.enduring(r) && stable(p, Logic.SPARSE - 1, rnd)) return p;
        int[] full = new int[81];
        Grid.solve(p, 1, full, null);
        for (int tries = 0; tries < 250; tries++) {
            int[] q = p.clone();
            for (int k = 1 + rnd.nextInt(2); k > 0; ) {
                int c = rnd.nextInt(81);
                if (q[c] != 0) continue;
                q[c] = full[c];
                q[80 - c] = full[80 - c];
                k--;
            }
            thin(q, 0, rnd);
            if (Arrays.equals(p, q)) continue;
            Logic.Profile s = Logic.profile(q);
            boolean good = Logic.enduring(s);
            if (Logic.grade(s) != Logic.SPARSE - 1 || !good && (Logic.enduring(r) || s.tail > r.tail)) continue;
            if (good && stable(q, Logic.SPARSE - 1, rnd)) return q;
            p = q;
            r = s;
        }
        return null;
    }

    static int[] order(int n, Random rnd) {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            int j = rnd.nextInt(i + 1);
            order[i] = order[j];
            order[j] = i;
        }
        return order;
    }

    static int[] full(Random rnd) {
        int[] full = new int[81];
        Grid.solve(new int[81], 1, full, rnd);
        return Grid.shuffle(full, rnd);
    }

    /** Vacía celdas por pares simétricos. */
    static int[] dig(Random rnd, int minClues) {
        int[] p = full(rnd);
        thin(p, minClues, rnd);
        return p;
    }

    /** Quita parejas simétricas de pistas mientras la solución siga siendo única. */
    static void thin(int[] p, int minClues, Random rnd) {
        int clues = 0;
        for (int x : p) if (x != 0) clues++;
        for (int c : order(41, rnd)) {
            if (p[c] == 0) continue;
            int m = 80 - c, x = p[c], y = p[m];
            int rem = c == m ? 1 : 2;
            if (clues - rem < minClues) break;
            p[c] = p[m] = 0;
            if (Grid.solve(p, 2, null, null) != 1) { p[c] = x; p[m] = y; } else clues -= rem;
        }
    }

    /** Vacía celdas sueltas hasta que no sobra ninguna; null si quedan demasiadas. */
    static int[] digSparse(Random rnd) {
        int[] p = full(rnd);
        int clues = 81;
        for (int c : order(81, rnd)) {
            int x = p[c];
            p[c] = 0;
            if (Grid.solve(p, 2, null, null) != 1) p[c] = x; else clues--;
        }
        return clues <= Logic.SPARSE_CLUES ? p : null;
    }
}
