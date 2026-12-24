import app.sudokunueve.engine.*;

import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;

/** Pruebas del motor sin dependencias: EngineTest puzzles.txt */
public class EngineTest {
    static final java.util.concurrent.atomic.AtomicInteger drift = new java.util.concurrent.atomic.AtomicInteger();
    static final java.util.concurrent.atomic.AtomicInteger longTail = new java.util.concurrent.atomic.AtomicInteger();
    static final java.util.concurrent.atomic.AtomicInteger soft = new java.util.concurrent.atomic.AtomicInteger();
    static final Map<String, int[]> load = new java.util.concurrent.ConcurrentHashMap<>();

    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] a) throws Exception {
        List<String> bank = Files.readAllLines(Path.of(a[0]));
        Map<String, Integer> used = Collections.synchronizedMap(new TreeMap<>());
        IntStream.range(0, bank.size()).parallel().forEach(i -> bankPuzzle(bank.get(i), i, used));
        int n = Logic.LEVELS.length;
        int[] per = new int[n];
        for (String s : bank) per[s.charAt(0) - '0']++;
        for (int i = 0; i < n; i++) check(per[i] >= 50, "Pocos sudokus de nivel " + Logic.LEVELS[i] + ": " + per[i]);
        rules(bank.get(0));
        int extreme = per[5] + per[6] + per[7];
        check(drift.get() * 10 <= extreme, "Demasiadas variantes cambian de grado: " + drift + " de " + extreme);
        check(longTail.get() * 10 <= per[7], "Demasiadas variantes de Extremo III con final fácil: " + longTail);
        check(soft.get() * 10 <= per[Logic.MASTER], "Demasiadas variantes de Maestro flojas: " + soft);
        System.out.println("Variantes de Maestro fuera de criterio: " + soft + " de " + per[Logic.MASTER]);
        System.out.println("Variantes de Extremo III con final largo: " + longTail + " de " + per[7]);
        System.out.println("Variantes extremas que cambian de grado: " + drift + " de " + extreme);
        System.out.println("OK " + bank.size() + " sudokus " + Arrays.toString(per));
        System.out.println("Técnicas usadas: " + used);
        load.forEach((k, v) -> System.out.println(k + " (variantes): carga " + v[0] + "-" + v[1] + ", media " + v[2] / v[3]));
    }

    /** Solución única, nivel correcto, y cada paso explicado es válido frente a la solución. */
    static void bankPuzzle(String line, int seed, Map<String, Integer> used) {
        int level = line.charAt(0) - '0';
        int[] p = Grid.parse(line.substring(1)), sol = new int[81];
        check(Grid.solve(p, 2, sol, null) == 1, "Solución no única " + line);
        int[] q = Grid.shuffle(p, new Random(seed));
        check(Grid.solve(q, 2, null, null) == 1, "La variante no es única " + line);
        Logic.Profile o = Logic.profile(p), t = Logic.profile(q);
        check(level == Logic.SPARSE ? Logic.sparse(o) : Logic.grade(o) == level, "Nivel mal etiquetado " + line);
        if (level == Logic.SPARSE - 1) {
            check(Logic.enduring(o), "Extremo III con final fácil " + line);
            if (t.tail > Logic.MAX_TAIL + 6) longTail.incrementAndGet();
        }
        check(level > 0 || o.clues >= Logic.EASY_CLUES, "Fácil con pocos números " + line);
        if (level == Logic.MASTER) {
            check(Logic.demanding(o), "Maestro flojo " + line);
            if (!Logic.demanding(t)) soft.incrementAndGet();
        }
        // El orden de búsqueda puede variar la carga, pero no la clase de técnica ni el primer atasco.
        check(t.level == o.level && t.wall == o.wall, "La variante cambia de nivel " + line);
        if (level >= Logic.EXTREME && level < Logic.SPARSE && Logic.grade(t) != level) drift.incrementAndGet();
        if (level >= Logic.EXTREME) load.merge(Logic.LEVELS[level], new int[]{t.load, t.load, t.load, 1}, (x, y) ->
                new int[]{Math.min(x[0], y[0]), Math.max(x[1], y[1]), x[2] + y[2], x[3] + 1});
        int[] v = p.clone(), c = Grid.candidates(v);
        while (!Arrays.equals(v, sol)) {
            Step s = Logic.next(v, c);
            check(s != null, "Atascado " + line);
            check(!s.where.isEmpty() && !s.why.isEmpty() && s.cells.length > 0, "Pista sin texto " + s.name);
            check(s.level < Logic.EXTREME || s.chain.length > 0, "Paso extremo sin recorrido " + s.name);
            if (s.places()) check(sol[s.placeCell] == s.placeDigit, s.name + " coloca mal en " + line);
            else for (int i = 0; i < 81; i++)
                check((s.elim[i] & Grid.bit(sol[i])) == 0, s.name + " elimina la solución en " + line);
            used.merge(s.name, 1, Integer::sum);
            s.apply(v, c);
        }
    }

    static void rules(String line) {
        Game g = new Game(Grid.parse(line.substring(1)), 0, "");
        int e = 0;
        while (g.given(e)) e++;
        int good = g.solution[e], bad = good % 9 + 1;
        int peer = -1;
        for (int p : Grid.PEERS[e]) if (g.val[p] == 0) peer = p;
        check(peer >= 0, "sin vecina vacía");

        check(g.toggleNote(peer, good) && g.toggleNote(peer, bad), "notas");
        check(g.place(e, bad, true) && g.wrong(e) && g.mistakes == 1, "error detectado");
        check(g.manual[peer] == (Grid.bit(good) | Grid.bit(bad)), "un error no borra notas");
        g.undo();
        check(g.val[e] == 0 && g.mistakes == 1, "deshacer");
        check(g.place(e, good, true) && !g.wrong(e) && g.manual[peer] == Grid.bit(bad), "limpia notas vecinas");
        int fixed = 0;
        while (!g.given(fixed)) fixed++;
        check(!g.place(fixed, 1, true) && !g.erase(fixed), "las fijas no cambian");

        g.autoNotes = true;
        check(g.notes()[peer] == Grid.candidates(g.val)[peer], "notas automáticas");
        g.toggleNote(peer, g.solution[peer]);
        check((g.notes()[peer] & Grid.bit(g.solution[peer])) == 0, "descarte manual");
        check((g.hintCandidates()[peer] & Grid.bit(g.solution[peer])) != 0, "la pista conserva la solución");

        Game m = new Game(Grid.parse(line.substring(1)), 0, "");
        int seen = 0;
        for (int p : Grid.PEERS[e]) if (m.given(p)) seen = m.val[p];
        check(seen != 0 && m.toggleNote(e, seen), "nota en conflicto");
        check(m.clashes(e, seen) && !m.clashes(e, m.solution[e]) && m.mistakes == 0 && m.firstWrong() < 0, "el conflicto se marca sin contar error");

        g.seconds = 77;
        Game r = Game.load(g.save());
        check(r != null && r.save().equals(g.save()), "guardar y cargar");
        check(Game.load("basura") == null && Game.load("") == null, "guardado corrupto");

        int guard = 0;
        while (!r.done && guard++ < 2000) {
            Step s = r.hint();
            check(s != null, "sin pista");
            r.applyHint(s, true);
        }
        check(r.done && r.full() && r.firstWrong() < 0, "terminar con pistas");
        check(!r.place(e, bad, true) && !r.canUndo(), "partida cerrada");
        r.restart();
        check(!r.done && Arrays.equals(r.val, r.puzzle) && r.seconds == 0, "reiniciar");
    }
}
