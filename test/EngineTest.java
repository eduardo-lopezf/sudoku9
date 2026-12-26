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
        IntStream.range(0, bank.size() / 5).parallel().forEach(i -> review(bank.get(i * 5), i));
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

    /** Juega siguiendo la lógica con un parón conocido y comprueba que el análisis lo encuentra y lo explica bien. */
    static void review(String line, int seed) {
        Game g = new Game(Grid.parse(line.substring(1)), line.charAt(0) - '0', "");
        int empty = 0;
        for (int x : g.val) if (x == 0) empty++;
        int at = new Random(seed).nextInt(empty), placed = 0, from = 0;
        boolean old = seed % 3 == 0;
        String need = null;
        int level = -1;
        while (!g.done) {
            Step s = g.hint();
            if (placed == at && s.level > level) { level = s.level; need = s.name; }
            if (!s.places()) { g.applyHint(s, true); continue; }
            if (placed == at) from = g.seconds;
            g.seconds += placed == at ? 500 : 5;
            g.applyHint(s, true);
            placed++;
            // Una partida empezada con la versión anterior: las primeras jugadas no tienen hora.
            if (old && placed == at) {
                Arrays.fill(g.when, 0);
                g.loggedFrom = g.seconds;
            }
        }
        g = Game.load(g.save());
        Review r = new Review(g);
        check(r.timed && r.stalls.size() == 1, "un solo parón: " + r.stalls.size() + " " + line);
        Review.Stall t = r.stalls.get(0);
        check(t.from == from && t.seconds == 500, "parón mal situado " + line);
        check(t.step != null && t.board.firstWrong() < 0, "parón sin explicar " + line);
        // En el análisis no cuentan los descartes que ya llevaba hechos el jugador, así que puede pedir más, nunca menos.
        check(t.step.level >= level, "el análisis pide " + t.step.name + " y hacía falta " + need + " " + line);
        int[] c = t.board.hintCandidates();
        Step again = Logic.next(t.board.val, c);
        check(again.name.equals(t.step.name) && again.where.equals(t.step.where), "el tablero no muestra el paso " + line);
        int hardest = 0;
        for (Review.Need n : r.needs) hardest = Math.max(hardest, n.level);
        check(r.needs.isEmpty() ? Logic.profile(g.puzzle).level < 2 : hardest == Logic.profile(g.puzzle).level, "técnicas " + line);
        check(r.needs.isEmpty() || r.lesson >= 0 || r.needs.size() == 1, "sin lección " + line);
        g.restart();
        check(g.loggedFrom == 0 && Arrays.stream(g.when).sum() == 0, "reiniciar borra el ritmo");
    }

    /** Notas en varias celdas, colores, punto de control e historial de la versión 1.8. */
    static void several(String line) {
        Game g = new Game(Grid.parse(line.substring(1)), 0, "");
        int[] cells = new int[4];
        int n = 0, fixed = 0;
        for (int i = 0; n < 3; i++) if (!g.given(i)) cells[n++] = i;
        while (!g.given(fixed)) fixed++;
        cells[3] = fixed;
        int d = g.solution[cells[0]], b = Grid.bit(d);
        g.toggleNote(cells[1], d);
        check(g.toggleNotes(cells, d), "notas en grupo");
        for (int i = 0; i < 3; i++) check((g.manual[cells[i]] & b) != 0, "la nota se completa en todas");
        check(g.manual[fixed] == 0, "las fijas no llevan notas");
        g.toggleNotes(cells, d);
        for (int i = 0; i < 3; i++) check((g.manual[cells[i]] & b) == 0, "si todas la tienen, se quita");
        g.undo();
        check((g.manual[cells[2]] & b) != 0, "un solo paso de deshacer");
        // Historial en el formato anterior: sin prefijo ni color.
        String[] f = g.save().split("\\|", -1);
        StringBuilder v18 = new StringBuilder();
        for (String step : f[11].substring(2).split(",", -1)) {
            if (v18.length() > 0) v18.append(',');
            for (int k = 0; k < step.length(); k += 8) v18.append(step, k, k + 7);
        }
        Game old = Game.load(String.join("|", Arrays.copyOf(f, 11)) + "|" + v18 + "|" + f[12]);
        check(old != null && old.canUndo(), "partida de la 1.8");
        old.undo();
        g.undo();
        check(Arrays.equals(old.manual, g.manual), "historial de la 1.8");

        g.autoNotes = true;
        g.toggleNotes(new int[]{cells[0]}, d);
        check((g.notes()[cells[0]] & b) == 0, "descarte en grupo con notas automáticas");
        g.toggleNotes(new int[]{cells[0]}, d);
        check((g.notes()[cells[0]] & b) != 0, "recuperar en grupo con notas automáticas");
        g.autoNotes = false;

        g.paint(cells, 2);
        check(g.color[fixed] == 2 && g.painted(), "colorear");
        g.setCheckpoint();
        check(!g.backToCheckpoint(), "ya está en el punto");
        g.place(cells[0], d, true);
        g.paint(cells, 2);
        check(!g.painted(), "repetir color lo quita");
        Game h = Game.load(g.save());
        check(h.hasCheckpoint() && h.backToCheckpoint() && h.val[cells[0]] == 0 && h.color[fixed] == 2, "volver tras guardar");
        h.undo();
        check(h.val[cells[0]] == d && !h.painted(), "deshacer la vuelta");
        // Deshacer un reinicio: lo guardado antes vuelve igual, con su historial.
        String kept = h.save();
        h.restart();
        check(h.untouched() && !Game.load(kept).untouched() && Game.load(kept).save().equals(kept), "recuperar tras reiniciar");
        check(!h.hasCheckpoint() && !h.painted(), "reiniciar borra marcas y punto");

        while (true) {
            Step s = g.hint();
            g.applyHint(s, true);
            if (!s.places()) continue;
            boolean[] c = g.completed(s.placeCell);
            for (int i = 0; i < 81; i++) check(!c[i] || g.val[i] != 0, "unidad completa con huecos");
            if (g.done) { for (int p : Grid.PEERS[s.placeCell]) check(c[p], "al ganar brillan sus tres unidades"); break; }
        }
    }

    /** El historial de deshacer sobrevive al guardado, paso a paso y hasta el principio. */
    static void helps(Game g) {
        Game a = new Game(g.puzzle, g.level, "");
        check(a.auto == Game.UNUSED && Game.load(a.save()).auto == Game.UNUSED, "sin ayudas");
        a.toggleAuto();
        a.toggleAuto();
        a.started = true;
        check(!a.autoNotes && Game.load(a.save()).auto == Game.USED && Game.pending(a.save()), "ayuda usada y apagada");
        String s = a.save();
        check(Game.load(s.substring(0, s.lastIndexOf('|'))).auto == Game.UNKNOWN, "ayudas de una versión anterior");
        a.restart();
        check(a.auto == Game.UNUSED, "reiniciar olvida las ayudas");
    }

    static void history(String line) {
        Game g = new Game(Grid.parse(line.substring(1)), 0, "");
        check(!Game.pending(g.save()) && !Game.pending("") && !Game.pending("basura"), "sin empezar no está a medias");
        Random r = new Random(5);
        for (int i = 0; i < 400; i++) {
            int c = r.nextInt(81), d = 1 + r.nextInt(9);
            if (i % 40 == 39) g.autoNotes = !g.autoNotes;
            if (i % 5 == 0) g.place(c, d == g.solution[c] ? d % 9 + 1 : d, true);
            else if (i % 7 == 0) g.erase(c);
            else if (i % 11 == 0) g.paint(new int[]{c, (c + 1) % 81}, 1 + r.nextInt(Game.COLORS));
            else if (i % 13 == 0) g.toggleNotes(new int[]{c, (c + 5) % 81, (c + 30) % 81}, d);
            else if (i % 17 == 0) g.erase(new int[]{c, (c + 9) % 81});
            else if (i == 200) g.setCheckpoint();
            else if (i == 300) check(g.backToCheckpoint(), "volver al punto");
            else g.toggleNote(c, d);
        }
        check(Game.pending(g.save()), "a medias");
        check(g.save().length() < 20000, "guardado demasiado grande: " + g.save().length());
        Game h = Game.load(g.save());
        int steps = 0;
        while (g.canUndo()) {
            check(h.canUndo(), "historial incompleto");
            g.undo();
            h.undo();
            steps++;
            check(Arrays.equals(g.val, h.val) && Arrays.equals(g.manual, h.manual) && Arrays.equals(g.elim, h.elim)
                    && Arrays.equals(g.color, h.color),
                    "el historial guardado difiere en el paso " + steps);
        }
        check(steps > 100 && !h.canUndo(), "historial de más");
        String s = g.save();
        int cut = 0;
        for (int i = 0; i < 11; i++) cut = s.indexOf('|', cut) + 1;
        Game old = Game.load(s.substring(0, cut - 1));
        check(old != null && old.loggedFrom == g.seconds && !old.canUndo() && Arrays.equals(old.val, g.val), "partida de una versión anterior");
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
        history(line);
        several(line);
        helps(g);
        check(Game.load("basura") == null && Game.load("") == null, "guardado corrupto");

        int guard = 0;
        while (!r.done && guard++ < 2000) {
            Step s = r.hint();
            check(s != null, "sin pista");
            r.applyHint(s, true);
        }
        check(r.done && r.full() && r.firstWrong() < 0, "terminar con pistas");
        check(!r.place(e, bad, true) && !r.canUndo(), "partida cerrada");
        check(!Game.pending(r.save()), "una partida terminada no está a medias");
        r.restart();
        check(!r.done && Arrays.equals(r.val, r.puzzle) && r.seconds == 0, "reiniciar");
    }
}
