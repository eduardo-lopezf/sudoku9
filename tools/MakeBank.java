import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Completa el banco de sudokus: MakeBank archivo segundos porNivel [desdeNivel [hastaNivel]].
 * Una línea por sudoku: nivel + 81 dígitos. Conserva los niveles fuera de ese
 * intervalo; los retos diarios dependen de los niveles 0-4.
 */
public class MakeBank {
    static final int LEVELS = Logic.LEVELS.length;
    static final int[] MIN_CLUES = {Logic.EASY_CLUES, 30};

    public static void main(String[] a) throws Exception {
        Path file = Path.of(a[0]);
        long end = System.nanoTime() + Long.parseLong(a[1]) * 1_000_000_000L;
        int quota = Integer.parseInt(a[2]), from = a.length > 3 ? Integer.parseInt(a[3]) : 0;
        int to = a.length > 4 ? Integer.parseInt(a[4]) : LEVELS - 1;
        List<Set<String>> bank = new ArrayList<>();
        for (int i = 0; i < LEVELS; i++) bank.add(new LinkedHashSet<>());
        if (a.length > 3) for (String s : Files.readAllLines(file)) {
            int l = s.charAt(0) - '0';
            if (l < from || l > to || l == Logic.SPARSE) bank.get(l).add(s.substring(1));
        }
        int n = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
        List<Thread> ts = new ArrayList<>();
        for (int t = 0; t < n; t++) {
            Random rnd = new Random(2026L * 1000 + from * 100 + t);
            Thread th = new Thread(() -> {
                while (System.nanoTime() < end) {
                    List<Integer> open = new ArrayList<>();
                    synchronized (bank) {
                        for (int l = from; l <= to; l++) if (bank.get(l).size() < quota) open.add(l);
                    }
                    if (open.isEmpty()) return;
                    int target = open.get(rnd.nextInt(open.size()));
                    int[] p = target == Logic.SPARSE ? digSparse(rnd)
                            : dig(rnd, target < 2 ? MIN_CLUES[target] + rnd.nextInt(4) : 0);
                    if (p == null) continue;
                    Logic.Profile r = Logic.profile(p);
                    int level = target == Logic.SPARSE ? (Logic.sparse(r) ? target : -1) : Logic.grade(r);
                    if (level == Logic.SPARSE - 1 && !Logic.enduring(r)) continue;
                    if (level > to && level != Logic.SPARSE) continue;
                    if (level == Logic.MASTER && (!open.contains(level) || !Logic.demanding(r) || !steady(p, rnd))) continue;
                    if (level == 0 && r.clues < Logic.EASY_CLUES) continue;
                    // Un sudoku fácil con pocas pistas cansa: solo valen los densos.
                    if (level < from || level < 2 && target > 1) continue;
                    if (level >= Logic.EXTREME && level < Logic.SPARSE) {
                        if (!open.contains(level) || !stable(p, level, rnd)) continue;
                    }
                    synchronized (bank) {
                        if (bank.get(level).size() < quota) bank.get(level).add(Grid.format(p));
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
        for (int i = 0; i < LEVELS; i++) System.out.println(Logic.LEVELS[i] + ": " + bank.get(i).size());
    }

    static void write(Path file, List<Set<String>> bank) throws Exception {
        StringBuilder sb = new StringBuilder();
        synchronized (bank) {
            for (int i = 0; i < LEVELS; i++) for (String s : bank.get(i)) sb.append(i).append(s).append('\n');
        }
        Files.write(file, sb.toString().getBytes("US-ASCII"));
    }

    /** El camino depende del orden de búsqueda: exige que las variantes sigan en su grado. */
    static boolean stable(int[] p, int level, Random rnd) {
        int tail = 0, zones = 0;
        for (int i = 0; i < 10; i++) {
            Logic.Profile r = Logic.profile(Grid.shuffle(p, rnd));
            if (Logic.grade(r) != level) return false;
            tail += r.tail;
            zones += r.zones;
        }
        return level != Logic.SPARSE - 1 || tail <= 10 * (Logic.MAX_TAIL + 1) && zones >= 18;
    }

    /** Las variantes de un Maestro también deben ser exigentes, salvo alguna suelta. */
    static boolean steady(int[] p, Random rnd) {
        int bad = 0;
        for (int i = 0; i < 10; i++) if (!Logic.demanding(Logic.profile(Grid.shuffle(p, rnd))) && ++bad > 1) return false;
        return true;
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
        int clues = 81;
        for (int c : order(41, rnd)) {
            int m = 80 - c, x = p[c], y = p[m];
            int rem = c == m ? 1 : 2;
            if (clues - rem < minClues) break;
            p[c] = p[m] = 0;
            if (Grid.solve(p, 2, null, null) != 1) { p[c] = x; p[m] = y; } else clues -= rem;
        }
        return p;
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
