import app.sudokunueve.engine.*;

import java.io.StringReader;
import java.nio.file.*;
import java.util.*;

/** Pruebas de la traducción y de la copia de seguridad: TextTest puzzles.txt practice.txt en.txt */
public class TextTest {
    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] a) throws Exception {
        backup(Files.readAllLines(Path.of(a[0])));
        codes(Files.readAllLines(Path.of(a[0])));
        streaks();
        wisdom(new String(Files.readAllBytes(Path.of("docs/trofeos.md")), "UTF-8").replace("*", ""));
        skills(Files.readAllLines(Path.of(a[0])));
        sakki(Files.readAllLines(Path.of(a[0])));
        elements(Files.readAllLines(Path.of(a[0])));
        board(Files.readAllLines(Path.of(a[0])));
        guard(Files.readAllLines(Path.of(a[0])));
        faces(Files.readAllLines(Path.of(a[1])));
        stages(Files.readAllLines(Path.of(a[1])));
        walls(Files.readAllLines(Path.of(a[0])));
        teaching(Files.readAllLines(Path.of(a[1])));
        grades(new String(Files.readAllBytes(Path.of("docs/grados.md")), "UTF-8"));
        String es = new String(Files.readAllBytes(Path.of(a[2])), "UTF-8");
        Tr.load(new StringReader(es));
        check(Tr.t("F{0}C{1}", 3, 4).equals("R3C4"), "Huecos");
        check(Tr.t("no existe {0}", 1).equals("no existe 1"), "Texto sin traducir");
        List<String> tested = Files.readAllLines(Path.of(a[1]));
        Set<String> names = new HashSet<>();
        for (String s : tested) english(Drill.parse(s).step(), names);
        for (Lesson l : Lesson.ALL) check(!Tr.t(l.idea).equals(l.idea) && !Tr.t(l.how).equals(l.how), "Lección " + l.name);
        // Los extremos usan además las contradicciones.
        int n = 0, steps = tested.size();
        for (String s : Files.readAllLines(Path.of(a[0]))) {
            if (n++ % 9 != 0) continue;
            int[] v = Grid.parse(s.substring(1)), c = Grid.candidates(v);
            for (Step t; (t = Logic.next(v, c)) != null; t.apply(v, c)) { english(t, names); steps++; }
        }
        check(names.size() == Lesson.ALL.length + 1, "Faltan técnicas: " + names);
        Tr.clear();
        check(Tr.t("Fácil").equals("Fácil"), "Vuelta al español");
        System.out.println("OK " + steps + " explicaciones en inglés, " + names.size() + " técnicas; copia de seguridad, códigos y rachas correctos");
    }

    static void english(Step s, Set<String> names) {
        names.add(s.name);
        String all = Tr.t(s.name) + " " + s.where + " " + s.why;
        check(!s.where.isEmpty() && !s.why.isEmpty() && all.indexOf('{') < 0, "Hueco vacío: " + all);
        for (char c : all.toCharArray()) check(c < 128 || "→…“”".indexOf(c) >= 0, "Queda español: " + all);
        for (String w : all.split("[^A-Za-z]+")) check(!Arrays.asList("el", "la", "en", "y", "celda", "de").contains(w), "Queda español: " + all);
    }

    static void codes(List<String> bank) {
        int longest = 0;
        for (String s : bank) {
            int[] p = Grid.parse(s.substring(1));
            String code = Code.write(s.charAt(0) - '0', p);
            longest = Math.max(longest, code.length());
            Game g = Code.find("Hola: mira esto\n" + code + "\n¡Suerte!");
            check(g != null && g.level == s.charAt(0) - '0' && Arrays.equals(g.puzzle, p) && !g.started, "Código " + code);
            // Un número cambiado casi siempre estropea el sudoku; si no, lo que se abre tiene solución única.
            Game h = Code.find(code.substring(0, code.length() - 1));
            check(h == null, "Acepta un código cortado " + code);
        }
        check(longest <= 85, "Código largo " + longest);
        for (String s : new String[]{"", "SN1-", "SN0-zzzaaaaaaaaaaaaaaaa", "SN9-" + "1".repeat(81), "SN0-" + "1".repeat(81), "SN0-zzzaaa" + "a".repeat(12)})
            check(Code.find(s) == null, "Acepta " + s);
    }

    static void wisdom(String doc) {
        Random r = new Random(3);
        check(Wisdom.IDEAS.length == Logic.LEVELS.length - 1, "Ideas para cada nivel");
        Set<String> texts = new HashSet<>();
        for (int l = 0; l < Logic.LEVELS.length; l++) {
            String[] ideas = Wisdom.of(l);
            int m = ideas.length, seen = 0;
            check(m > 0 && m <= 31, "Número de ideas de " + Logic.LEVELS[l]);
            int from = doc.indexOf("\n### " + Logic.LEVELS[l] + "\n"), to = doc.indexOf("\n#", from + 1);
            check(from >= 0 && to > from, "docs/trofeos.md no tiene " + Logic.LEVELS[l]);
            for (String s : ideas) {
                check(texts.add(s) && s.length() <= 240, "Idea repetida o larga: " + s);
                check(doc.substring(from, to + 1).contains(" " + s + "\n"), "docs/trofeos.md no coincide con la app: " + s);
            }
            // Ninguna se repite hasta haberlas visto todas; después, sigue saliendo alguna.
            for (int i = 0; i < m; i++) {
                int f = Wisdom.pick(seen, m, r);
                check((seen >> f & 1) == 0, "Idea repetida antes de tiempo");
                seen |= 1 << f;
            }
            check(seen == (1 << m) - 1 && Wisdom.pick(seen, m, r) < m, "Ideas sin salir");
        }
        // Cada idea tiene sitio en algún rollo.
        check(Wisdom.SCROLL.length == Logic.LEVELS.length, "Un rollo por senda");
        Set<Integer> kept = new HashSet<>();
        for (int[] s : Wisdom.SCROLL) for (int l : s) kept.add(l);
        check(kept.size() == Logic.LEVELS.length, "Niveles sin rollo");
        check(Wisdom.seen(0, 0) == 0 && Wisdom.seen(1, 0b101) == 2 && Wisdom.seen(1, -1) == 9, "Cuenta de ideas");
        int n = Wisdom.FACTS.length, all = (1 << n) - 1;
        for (Wisdom.Question q : Wisdom.ALL) check(q.answers.length == 3 && new HashSet<>(Arrays.asList(q.answers)).size() == 3 && q.fact < n, "Respuestas: " + q.ask);
        int asked = 0;
        for (int i = 0; i < 2000; i++) {
            int known = r.nextInt(all + 1), left = 0, used = 0;
            Wisdom.Question[] e = Wisdom.exam(known, r);
            check(e.length == Wisdom.QUESTIONS && e[0] == Wisdom.ALL[0] && new HashSet<>(Arrays.asList(e)).size() == e.length, "Examen");
            for (int k = 1; k < Wisdom.ALL.length; k++) left += known >> Wisdom.ALL[k].fact & 1;
            for (int k = 1; k < e.length; k++) used += known >> e[k].fact & 1;
            check(used == Math.min(left, e.length - 1), "Antes las frases ya vistas");
            for (Wisdom.Question q : e) {
                asked |= 1 << Arrays.asList(Wisdom.ALL).indexOf(q);
                int[] o = Wisdom.order(q, r);
                Arrays.sort(o);
                check(Arrays.equals(o, new int[]{0, 1, 2}), "Orden");
            }
        }
        check(asked == (1 << Wisdom.ALL.length) - 1, "Preguntas sin salir");
    }

    static void streaks() {
        long[][] cases = {{10, 0, 0}, {10, 1, 1, 10}, {10, 1, 1, 9}, {10, 0, 1, 8}, {10, 3, 3, 8, 9, 10}, {10, 2, 4, 1, 2, 3, 4, 8, 9},
                {10, 1, 1, 10, 12}, {10, 2, 2, 9, 10, 9}};
        for (long[] c : cases) {
            List<Long> days = new ArrayList<>();
            for (int i = 3; i < c.length; i++) days.add(c[i]);
            Streak s = new Streak(days, c[0]);
            check(s.current == c[1] && s.best == c[2], "Racha " + Arrays.toString(c) + ": " + s.current + ", " + s.best);
        }
        // Cambio de mes y de año.
        Streak s = new Streak(Arrays.asList(LocalDate.of(2026, 12, 31).toEpochDay(), LocalDate.of(2027, 1, 1).toEpochDay()),
                LocalDate.of(2027, 1, 1).toEpochDay());
        check(s.current == 2, "Fin de año");
    }

    static void grades(String doc) {
        int n = Logic.LEVELS.length;
        check(Grade.KANJI.length == n && Grade.NAME.length == n && Grade.STARS.length == n
                && Grade.CHEER.length == n && Grade.MEANING.length == n && Grade.STANDS.length == n, "Un grado por nivel");
        for (int l = 0; l < n; l++) for (String s : new String[]{Grade.KANJI[l], Grade.CHEER[l], Grade.MEANING[l], Grade.STANDS[l]})
            check(doc.contains(s), "docs/grados.md no coincide con la app: " + s);
        check(Grade.TRAIL.length == n, "Una senda por grado");
        Set<Integer> taught = new HashSet<>();
        for (int[] r : Grade.TRAIL) for (int i = r[0]; i < r[1]; i++) taught.add(i);
        check(taught.size() == Lesson.ALL.length, "Lecciones fuera de las sendas");
        for (int k = 0; k < Skill.LEVEL.length; k++) {
            int[] r = Grade.SKILLS[Grade.skillTrail(k)];
            check(k >= r[0] && k < r[1], "Senda de la lección de manejo " + k);
        }
        check(Grade.lessons(1) == 5 && Grade.lessons(2) == 6 && Grade.lessons(3) == 4 && Grade.lessons(4) == 4 && Grade.lessons(5) == 4 && Grade.lessons(6) == 0, "Lecciones obligatorias");
        for (int l = Grade.YONDAN + 1; l < Grade.TRAIL.length; l++) for (int i = Grade.TRAIL[l][0]; i < Grade.TRAIL[l][1]; i++)
            check(i >= Grade.TRAIL[Grade.YONDAN][0] && i < Grade.TRAIL[Grade.YONDAN][1], "Repaso de una lección no obligatoria " + i);
        for (int i = 0; i < Lesson.ALL.length; i++) {
            int[] r = Grade.TRAIL[Grade.trailOf(i)];
            check(i >= r[0] && i < r[1] && (i == 0 || Grade.trailOf(i) >= Grade.trailOf(i - 1)), "Senda de la lección " + i);
        }
        // Salvo en los Extremos, cada senda enseña las técnicas de su nivel.
        for (int l = 2; l < Logic.EXTREME; l++) for (int i = Grade.TRAIL[l][0]; i < Grade.TRAIL[l][1]; i++)
            check(Lesson.ALL[i].level == l, "Lección en otra senda: " + Lesson.ALL[i].name);
        int[] need = {1, 9, 10, 10, 10, 11, 8, 11, 16}, none = new int[n];
        int had = 0;
        for (int l = 0; l < n; l++) {
            check(Grade.need(l) == need[l], "Grado " + l);
            // Con todo lo demás hecho, no se gana ni antes de tiempo ni sin el anterior.
            int[] d = need.clone();
            d[l]--;
            check(Grade.award(had, d) == had && Grade.award(0, d) == had, "Grado antes de tiempo " + l);
            int[] one = new int[n];
            one[l] = need[l];
            had |= 1 << l;
            check(Grade.award(had >> 1 & had, one) == had, "Grado ganado " + l);
            check(Grade.award(had, none) == had, "Grado conservado " + l);
        }
        check(Grade.award(0, need) == had, "Todos a la vez");
    }

    /** Los ejercicios de manejo se pueden hacer y no están hechos de antemano. */
    /** En cada jugada hay cuatro respuestas y solo una la justifica. */
    /** Lecciones de Marcas y de nombres de las celdas. */
    static void board(List<String> bank) {
        Random r = new Random(11);
        for (int k = Skill.MARKS; k <= Skill.NAMES; k++) for (int step = 0; step < Skill.STEPS; step++) {
            List<String> l = new ArrayList<>();
            for (String s : bank) if (s.charAt(0) - '0' == Skill.LEVEL[k]) l.add(s);
            int made = 0, tries = 0;
            while (made < 200) {
                check(++tries < 3000, "Pocos tableros para el ejercicio " + k + "." + step);
                Game g = new Game(Grid.parse(l.get(r.nextInt(l.size())).substring(1)), Skill.LEVEL[k], "");
                Skill s = Skill.make(g, k, step, r);
                if (s == null) continue;
                made++;
                check(!s.done(k, step), "Hecho de antemano");
                if (k == Skill.NAMES) {
                    for (int i = 0; i < 3; i++) {
                        int c = s.cells[i][0], swapped = Grid.col(c) * 9 + Grid.row(c);
                        if (step == 2) { check(g.place(c, s.digits[i], true) && !g.wrong(c), "Número equivocado"); check(s.done(k, step) == (i == 2), "Fin"); continue; }
                        check(step == 1 || !s.tap(swapped, false), "Fila y columna cambiadas");
                        check(s.tap(c, step == 1) && s.done(k, step) == (i == 2), "Celda correcta rechazada");
                    }
                    continue;
                }
                int[] c = s.cells[0];
                for (int x : c) check(g.val[x] == 0 && g.manual[x] == Grid.bit(s.digits[0]), "Nota sin poner");
                if (step == 2) {
                    s.back();
                    check(!s.done(k, step), "Vuelta sin probar");
                    g.setCheckpoint();
                    check(g.place(c[0], s.digits[0], true) && !s.done(k, step), "Sin volver");
                    check(g.backToCheckpoint(), "Punto de control");
                    s.back();
                    check(s.done(k, step) && g.val[c[0]] == 0, "Sin terminar");
                    continue;
                }
                check(step == 0 ? c.length >= 3 : c.length == 2, "Celdas");
                for (int i = 0; i < c.length; i++) { check(!s.done(k, step), "Antes de tiempo"); g.paint(new int[]{c[i]}, step == 1 ? 2 - i : 1); }
                check(s.done(k, step), "Sin terminar");
                g.paint(new int[]{c[0]}, 4);
                check(!s.done(k, step), "Color equivocado");
            }
            System.out.println("Tablero " + k + "." + step + ": 200 ejercicios en " + tries + " tableros");
        }
    }

    static void guard(List<String> bank) {
        Random r = new Random(5);
        int[] with = new int[Guard.EMPTY.length];
        int boards = 0, zones = 0;
        for (String x : bank) {
            if (x.charAt(0) - '0' != Guard.LEVEL) continue;
            int[] p = Grid.shuffle(Grid.parse(x.substring(1)), r);
            boards++;
            for (int k = 0; k < with.length; k++) {
                int u = Guard.unit(p, Guard.EMPTY[k], r);
                if (u < 0) continue;
                with[k]++;
                zones++;
                Game g = new Game(p, Guard.LEVEL, "");
                int[] cand = Grid.candidates(p);
                int n = 0;
                for (int c : Grid.UNITS[u]) if (p[c] == 0) {
                    n++;
                    check((cand[c] & Grid.bit(g.solution[c])) != 0, "Falta la solución");
                    for (int d = 1; d <= 9; d++) if ((cand[c] & Grid.bit(d)) != 0) g.toggleNote(c, d);
                }
                check(n == Guard.EMPTY[k] && Guard.wrong(g.val, g.manual, u).isEmpty(), "Notas correctas rechazadas");
                for (int c : Grid.UNITS[u]) if (p[c] == 0) for (int d = 1; d <= 9; d++) {
                    g.toggleNote(c, d);
                    check(Guard.wrong(g.val, g.manual, u).equals(List.of(c)), "Falta o sobra una nota y se acepta");
                    g.toggleNote(c, d);
                }
            }
        }
        for (int n : with) check(n >= boards / 20, "Pocos tableros con una zona así");
        System.out.println("Guardia: " + zones + " zonas en " + boards + " sudokus; tableros que sirven para cada tamaño, " + Arrays.toString(with));
    }

    static void faces(List<String> bank) {
        Random r = new Random(9);
        for (int k = 0; k < 200; k++) {
            int[] n = new int[20];
            for (int i : Faces.plan(r)) n[i]++;
            for (int i = 5; i < 9; i++) check(n[i] == 2, "Reparto de caras");
        }
        int boards = 0, tried = 0, good = 0, single = 0;
        for (String x : bank) {
            int lesson = Drill.lessonOf(x);
            if (lesson < 5 || lesson > 8) continue;
            for (int k = 0; k < 10; k++) {
                Drill d = Drill.parse(x).shuffled(r);
                Step s = d.step();
                int u = Faces.unit(s), found = 0, empties = 0;
                Step mine = d.group(u, s.cells);
                check(mine != null && Faces.hidden(mine) == (lesson % 2 == 0) && mine.digits == s.digits, "El ejemplo no vale");
                for (int c : Grid.UNITS[u]) if (d.game.val[c] == 0) empties |= 1 << indexOf(Grid.UNITS[u], c);
                for (int sel = 1; sel < 512; sel++) {
                    if ((sel & ~empties) != 0) continue;
                    int[] cells = new int[Integer.bitCount(sel)];
                    for (int i = 0, j = 0; i < 9; i++) if ((sel >> i & 1) != 0) cells[j++] = Grid.UNITS[u][i];
                    Step g = d.group(u, cells);
                    tried++;
                    if (g == null) continue;
                    found++;
                    if (cells.length < 2) single++;
                    int gone = 0;
                    for (int c = 0; c < 81; c++) {
                        gone |= g.elim[c];
                        check((g.elim[c] & Grid.bit(d.game.solution[c])) == 0, "Descarta la solución");
                    }
                    check(gone != 0 && !g.where.isEmpty() && !g.why.isEmpty(), "Grupo sin descartes");
                    // Las demás celdas vacías forman la otra cara.
                    int rest = empties & ~sel;
                    int[] other = new int[Integer.bitCount(rest)];
                    for (int i = 0, j = 0; i < 9; i++) if ((rest >> i & 1) != 0) other[j++] = Grid.UNITS[u][i];
                    Step o = d.group(u, other);
                    check(o != null && Faces.hidden(o) != Faces.hidden(g), "Falta la otra cara");
                }
                boards++;
                good += found;
            }
        }
        check(single == 0, "Queda una jugada sencilla");
        System.out.println("Dos caras: " + boards + " tableros; de " + tried + " grupos de celdas posibles valen " + good);
    }

    static int indexOf(int[] a, int v) {
        for (int i = 0; i < a.length; i++) if (a[i] == v) return i;
        return -1;
    }

    static void stages(List<String> bank) {
        Random r = new Random(7);
        for (int k = 0; k < 300; k++) {
            int[] p = Stages.plan(k % 3, r);
            check(p.length == Stages.EACH && p[0] >= (k % 3 == Stages.SHU ? 11 : 7) && p[2] < 15 && p[0] < p[1] && p[1] < p[2], "Técnicas de la etapa");
        }
        int n = 0, bad = 0;
        long slowest = 0;
        for (String x : bank) {
            int lesson = Drill.lessonOf(x);
            if (lesson < 7 || lesson >= 15) continue;
            Drill d = Drill.parse(x).shuffled(r);
            Step s = d.step();
            for (int stage = 0; stage < Stages.COUNT; stage++) {
                int[] ok = Stages.allowed(stage, lesson, r);
                Set<Integer> set = new HashSet<>();
                for (int i : ok) set.add(i);
                check(set.contains(lesson) && set.size() == (stage == Stages.SHU ? 1 : stage == Stages.HA ? Stages.OPTIONS : 16), "Técnicas que valen");
                for (int c = 0; c < 81; c++) for (int v = 1; v <= 9; v++) {
                    boolean cand = d.candidate(c, v), example = (s.elim[c] & Grid.bit(v)) != 0;
                    if (!example && !(cand && c % 9 == n % 9)) continue;
                    long t = System.nanoTime();
                    Step f = Stages.answer(d, ok, c, v);
                    slowest = Math.max(slowest, System.nanoTime() - t);
                    check(!example || f != null, "El ejemplo no vale");
                    check(f == null || d.game.solution[c] != v && !f.name.isEmpty() && !f.why.isEmpty(), "Descarta la solución");
                    if (f == null) bad++;
                }
            }
            n++;
        }
        check(bad > 0, "Vale cualquier respuesta");
        System.out.println("Shuhari: " + n + " ejercicios en tres etapas; la respuesta más lenta, " + slowest / 1000000 + " ms");
    }

    static void walls(List<String> bank) {
        Random r = new Random(6);
        int n = 0, total = 0;
        Map<String, Integer> names = new TreeMap<>();
        for (String x : bank) {
            if (x.charAt(0) - '0' != Wall.LEVEL) continue;
            total++;
            int[] p = Grid.shuffle(Grid.parse(x.substring(1)), r), sol = new int[81];
            Wall w = Wall.find(p);
            if (w == null) continue;
            n++;
            names.merge(w.key.name, 1, Integer::sum);
            check(Grid.solve(p, 1, sol, null) == 1, "Muro sin solución");
            int[] raw = Grid.candidates(w.val);
            for (int c = 0; c < 81; c++) {
                check(w.val[c] == 0 || w.val[c] == sol[c], "Número equivocado en el muro");
                check(w.val[c] != 0 || Integer.bitCount(raw[c]) > 1 && (w.cand[c] & Grid.bit(sol[c])) != 0 && (w.key.elim[c] & Grid.bit(sol[c])) == 0, "Muro con jugada sencilla o mal descarte");
            }
            check(!Logic.next(w.val, raw).places() && !w.key.places() && !w.key.trial, "No es un muro");
            check(!w.key.where.isEmpty() && !w.key.why.isEmpty(), "Muro sin explicación");
        }
        check(n > total * 3 / 4, "Pocos muros: " + n);
        System.out.println("Muros: " + n + " de " + total + " sudokus; se abren con " + names);
    }

    static void teaching(List<String> bank) {
        Random r = new Random(3);
        for (int k = 0; k < 200; k++) {
            int[] p = Teaching.plan(r);
            check(p.length == Teaching.QUESTIONS && p[0] >= Teaching.FIRST, "Jugadas del examen");
            for (int i = 1; i < p.length; i++) check(p[i] > p[i - 1], "Técnica repetida");
        }
        for (int i = 0; i < Lesson.ALL.length; i++) check(Lesson.ALL[i].places == i < Teaching.FIRST, "Lección que coloca " + i);
        int n = 0;
        long slowest = 0;
        for (String x : bank) {
            if (Drill.lessonOf(x) < Teaching.FIRST) continue;
            Drill d = Drill.parse(x);
            Step s = d.step();
            long t = System.nanoTime();
            int[] o = Teaching.options(d, s, r);
            slowest = Math.max(slowest, System.nanoTime() - t);
            check(o.length == Teaching.OPTIONS, "Respuestas: " + o.length);
            Set<Integer> seen = new HashSet<>();
            for (int i : o) {
                boolean any = false;
                for (int c = 0; c < 81; c++) for (int v = 1; v <= 9; v++) if ((s.elim[c] & Grid.bit(v)) != 0)
                    any |= new Drill(i, d.game.val, notes(d)).answer(c, v) != null;
                check(any == (i == d.lesson) && seen.add(i), "Respuesta ambigua: " + Lesson.ALL[i].name + " en " + Lesson.ALL[d.lesson].name);
            }
            check(seen.contains(d.lesson), "Falta la respuesta buena");
            n++;
        }
        System.out.println("Enseñar: " + n + " jugadas con una sola respuesta buena; la más lenta, " + slowest / 1000000 + " ms");
    }

    private static int[] notes(Drill d) {
        int[] c = Grid.candidates(d.game.val);
        for (int i = 0; i < 81; i++) c[i] &= ~d.game.elim[i];
        return c;
    }

    static void elements(List<String> bank) {
        Random r = new Random(4);
        int[] empty = {30, 0, 45, 0, 24}, seen = new int[7];
        for (int k = 0; k < Element.COUNT; k++) {
            List<String> l = new ArrayList<>();
            for (String s : bank) if (s.charAt(0) - '0' == Element.level(k)) l.add(s);
            for (int n = 0; n < 120; n++) {
                boolean slow = n % 2 == 1;
                Element e = new Element(k, new Game(Grid.parse(l.get(n).substring(1)), Element.level(k), ""), slow, r);
                Game g = e.game;
                boolean whole = k == Element.WIND || k == Element.WATER;
                int start = e.empty();
                check(whole ? Arrays.equals(g.val, g.puzzle) : e.empty() == empty[k], "Celdas vacías de " + k);
                if (k == Element.VOID && n % 3 != 2) {
                    int c = 0;
                    while (g.val[c] != 0) c++;
                    check(!e.place(c, g.solution[c]) && !e.place(c, g.solution[c] % 9 + 1) && e.errors == 0 && g.val[c] == 0, "Escribir a la vista");
                    while (!e.veiled()) e.tick();
                }
                if (n % 3 == 0) {
                    // Superada: un número cada dos segundos.
                    int moves = 0;
                    while (e.state == Element.RUNNING) {
                        e.tick();
                        e.tick();
                        check(k != Element.FIRE || e.left <= (slow ? Element.SLOW_CLOCK : Element.CLOCK), "Fuego de más");
                        int c = 0, flows = e.flows, change = e.change;
                        while (g.val[c] != 0) c++;
                        if (k == Element.WATER) System.arraycopy(Grid.candidates(g.val), 0, g.manual, 0, 81);
                        check(e.place(c, g.solution[c]) && ++moves <= 81, "Colocar");
                        if (e.flows == flows) continue;
                        // Tras cambiar de forma sigue siendo el mismo sudoku, con sus notas.
                        seen[e.change]++;
                        int[] sol = new int[81];
                        check(e.flows == flows + 1 && e.change != change && moves % Element.STEPS == 0, "Cambio a destiempo");
                        check(Grid.solve(g.puzzle, 2, sol, null) == 1 && Arrays.equals(sol, g.solution), "Otro sudoku");
                        for (int x = 0; x < 81; x++) check(!g.wrong(x) && (g.puzzle[x] == 0 || g.puzzle[x] == g.val[x]), "Número perdido");
                        check(Arrays.equals(g.manual, Grid.candidates(g.val)), "Notas perdidas");
                    }
                    check(e.state == Element.WON && e.errors == 0 && moves == start && (whole || start == empty[k]), "No superada " + k);
                } else if (n % 3 == 1) {
                    // Solo errores: el tablero no cambia.
                    int c = 0, allowed = k == Element.EARTH ? 1 : k == Element.WATER ? 2 : k == Element.FIRE ? (slow ? Element.SLOW_CLOCK : Element.CLOCK) / Element.BURN : 3;
                    while (g.val[c] != 0) c++;
                    for (int i = 0; i < allowed; i++) {
                        check(e.state == Element.RUNNING && !e.place(c, g.solution[c] % 9 + 1) && g.val[c] == 0, "Error " + k);
                    }
                    check(e.state == Element.LOST && !e.place(c, g.solution[c]), "No perdida " + k);
                } else {
                    // Sin jugar.
                    int changes = 0, last = e.change;
                    for (int i = 0; i < 400; i++) if (e.tick()) {
                        changes++;
                        if (k == Element.WATER) check(e.change != last, "El agua no cambia");
                        last = e.change;
                    }
                    check(e.state == (k == Element.FIRE ? Element.LOST : Element.RUNNING), "Espera " + k);
                    check(changes == (k == Element.WATER ? 400 / (slow ? Element.SLOW_CHANGE : Element.CHANGE) : k == Element.FIRE || k == Element.VOID ? 1 : 0), "Cambios " + k + ": " + changes);
                    check(e.veiled() == (k == Element.VOID), "Velo " + k);
                    if (k == Element.VOID) {
                        for (int i = 0; i < Element.LOOKS; i++) {
                            check(e.look() && !e.veiled() && !e.look(), "Mirar");
                            for (int j = 1; j < Element.LOOK * (slow ? 2 : 1); j++) check(!e.tick() && !e.veiled(), "Mirada corta");
                            check(e.tick() && e.veiled(), "Mirada larga");
                        }
                        check(!e.look(), "Miradas de más");
                    }
                }
            }
        }
        for (int n : seen) check(n > 20, "Cambio que no sale");
        System.out.println("Elementos: 600 pruebas; cambios del agua " + Arrays.toString(seen));
    }

    static void sakki(List<String> bank) {
        Random r = new Random(5);
        List<String> l = new ArrayList<>();
        for (String s : bank) if (s.charAt(0) - '0' == Sakki.LEVEL) l.add(s);
        int[] third = new int[3];
        int early = 81, late = 0, clash = 0, shortest = 9999, longest = 0;
        for (int k = 0; k < 6000; k++) {
            boolean slow = k % 2 == 1;
            Sakki s = new Sakki(new Game(Grid.parse(l.get(k % l.size()).substring(1)), Sakki.LEVEL, ""), slow, r);
            Game g = s.game;
            int empty = g.count(0), last = -1, time = 0;
            for (int i = 0; i < 200; i++) check(!s.tick() && s.target < 0, "Ataque a quien no juega");
            // Un número al azar cada cuatro segundos hasta que llega el ataque.
            while (s.target < 0) {
                check(++time < 600, "Sin ataque");
                if (time % 4 == 0) {
                    int c = r.nextInt(81);
                    while (g.val[c] != 0) c = (c + 1) % 81;
                    s.miss();
                    check(s.state == Sakki.RUNNING && g.place(c, g.solution[c], true), "Colocar");
                    s.placed(last = c);
                }
                check(s.tick() == s.target >= 0, "Redibujar");
            }
            int c = s.target, fake = g.val[c], wrong = 0, rest = g.count(0);
            for (int x = 0; x < 81; x++) if (g.wrong(x)) wrong++;
            check(wrong == 1 && !g.given(c) && c != last && rest > 0, "Ataque");
            if (g.clashes(c, fake)) clash++;
            early = Math.min(early, empty - rest);
            late = Math.max(late, empty - rest);
            third[(empty - rest) * 3 / (empty + 1)]++;
            // Deshacer no quita el cambio.
            g.undo();
            s.keep();
            check(g.val[c] == fake, "Deshacer el ataque");
            check(g.place(last, g.solution[last], true), "Rehacer");
            int kind = k % 5;
            if (kind == 1) {
                for (int i = 1; i < (slow ? Sakki.SLOW : Sakki.WINDOW); i++) check(!s.tick() && s.state == Sakki.RUNNING, "Alcanzado antes de tiempo");
                check(s.tick() && s.state == Sakki.HIT, "No alcanzado");
                continue;
            }
            for (int x = 0; x < 81; x++) if (g.given(x)) s.dodge(x);
            check(s.state == Sakki.RUNNING && !s.dodged, "Señalar un número fijo no cuenta");
            if (kind == 2) {
                s.dodge(last);
                check(s.state == Sakki.FLINCH && s.target == c, "Falsa alarma");
                continue;
            }
            s.dodge(c);
            check(s.dodged && !g.wrong(c) && s.target < 0, "Esquivar repone el número");
            check(s.left == Math.max(Sakki.SHORTEST, rest * (slow ? Sakki.SLOW_PER_CELL : Sakki.PER_CELL)), "Cuenta atrás");
            if (!slow) { shortest = Math.min(shortest, s.left); longest = Math.max(longest, s.left); }
            // Ni lo trae de vuelta.
            g.undo();
            s.keep();
            check(!g.wrong(c), "Deshacer trae el ataque");
            check(g.place(last, g.solution[last], true), "Rehacer");
            if (kind == 3) {
                for (int i = s.left; i > 1; i--) check(!s.tick() && s.state == Sakki.RUNNING && s.target < 0, "Fin antes de tiempo");
                check(s.tick() && s.state == Sakki.LATE, "Cuenta atrás sin fin");
            } else if (kind == 4) {
                s.miss();
                check(s.state == Sakki.ERROR, "Error perdonado");
            } else {
                for (int x = 0; x < 81; x++) if (g.val[x] == 0) {
                    check(s.state == Sakki.RUNNING && g.place(x, g.solution[x], true), "Terminar");
                    s.placed(x);
                }
                check(s.state == Sakki.WON, "Final " + k);
            }
        }
        check(clash == 0, "Ataques a la vista: " + clash);
        System.out.println("Sakki: por tercios de la partida, " + Arrays.toString(third) + "; 6000 retos, ningún cambio choca; el ataque llega con entre " + early + " y " + late + " números puestos y da de " + shortest + " a " + longest + " s");
    }

    static void skills(List<String> bank) {
        Random r = new Random(9);
        for (int k = 0; k < 2; k++) {
            List<String> l = new ArrayList<>();
            for (String s : bank) if (s.charAt(0) - '0' == Skill.LEVEL[k]) l.add(s);
            for (int step = 0; step < Skill.STEPS; step++) {
                int made = 0, tries = 0;
                while (made < 100) {
                    check(++tries < 3000, "Pocos tableros para el ejercicio " + k + "." + step);
                    Game g = new Game(Grid.parse(l.get(r.nextInt(l.size())).substring(1)), Skill.LEVEL[k], "");
                    Skill s = Skill.make(g, k, step, r);
                    if (s == null) continue;
                    made++;
                    boolean notes = k == Skill.NOTES, erase = notes && step == 2;
                    check(!s.solved(notes, erase), "Hecho de antemano " + k + "." + step);
                    for (int i = 0; i < s.digits.length; i++) {
                        check(s.cells[i].length >= 3, "Pocas celdas");
                        if (notes && step != 1) for (int c : s.cells[i]) check(Grid.col(c) > 0 && Grid.col(c) < 8, "Arrastre desde el borde");
                        if (notes) check(g.toggleNotes(s.cells[i], s.digits[i]), "Nota imposible");
                        else for (int c : s.cells[i]) check(g.place(c, s.digits[i], true) && !g.wrong(c), "Número equivocado");
                    }
                    check(s.solved(notes, erase), "Sin terminar " + k + "." + step);
                }
                System.out.println("Manejo " + k + "." + step + ": 100 ejercicios en " + tries + " tableros");
            }
        }
    }

    static void backup(List<String> bank) {
        Map<String, Object> m = new HashMap<>();
        for (int l = 0; l < 9; l++) {
            int k = l;
            Game g = new Game(Grid.parse(bank.stream().filter(s -> s.charAt(0) - '0' == k).findFirst().get().substring(1)), l, "");
            for (int i = 0; i < 81; i++) if (!g.given(i)) { g.toggleNote(i, g.solution[i]); if (i % 2 == 0) g.place(i, g.solution[i], true); }
            g.setCheckpoint();
            g.paint(new int[]{1, 2, 3}, 2);
            m.put("game_n" + l, g.save());
            m.put("st" + l + "_won", l + 1);
        }
        m.put("st0_history", "2026-12-24=300,2026-12-25=280");
        m.put("st1_history", "");
        m.put("day_2026-12-25", 2);
        m.put("drill_Última celda libre", 5);
        m.put("autotheme", true);
        m.put("lefty", false);
        m.put("lang", "en");
        m.put("last", 4);
        m.put("grades", 0b101);
        m.put("sakki", 1);
        m.put("teach", 1);
        m.put("origins", 1);
        m.put("wisdom", (1 << Wisdom.FACTS.length) - 1);
        for (int l = 1; l < Logic.LEVELS.length; l++) m.put("wisdom_" + l, (1 << Wisdom.of(l).length) - 1);
        m.put("elements", 3);
        m.put("rules", 2);
        m.put("st2_base", 1);
        m.put("st0_clean", 2);
        m.put("howto_1", 3);
        LocalDate d = LocalDate.of(2026, 12, 25);
        String text = Backup.write(m, d);
        Backup b = Backup.read(text);
        check(b != null && b.data.equals(m) && b.date.equals(d) && b.wins() == 45, "La copia no conserva los datos");
        check(Backup.read(text + "restos de un archivo anterior").data.equals(m), "Restos tras el final");
        for (int i = 0; i < text.length() - 1; i += 7) check(Backup.read(text.substring(0, i)) == null, "Acepta una copia cortada en " + i);
        for (int i = 0; i < text.length() - 1; i += 11) {
            char[] c = text.toCharArray();
            c[i] = c[i] == '3' ? '4' : '3';
            check(Backup.read(new String(c)) == null, "Acepta una copia alterada en " + i);
        }
        for (String s : new String[]{"", "hola", "\n\n", "Sudoku Nueve\t1\t"}) check(Backup.read(s) == null, "Acepta " + s);
        // Lo desconocido o estropeado no entra en la copia.
        m.put("otra", 1);
        m.put("st2_history", "basura");
        m.put("game_2026-12-01", "1|roto");
        check(Backup.write(m, d).equals(text), "Copia datos estropeados");
        check(Backup.read(Backup.write(new HashMap<>(), d)).data.isEmpty(), "Copia vacía");
    }
}
