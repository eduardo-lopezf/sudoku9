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
        calm(Files.readAllLines(Path.of(a[0])));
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
        for (String x : tested) if (Drill.lessonOf(x) >= Teaching.FIRST) {
            Pupil p = Pupil.bad(Drill.parse(x), new Random(1));
            if (p != null) check(p.why().matches("[ -~]+"), "Queda español: " + p.why());
        }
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
        check(Wisdom.GROUPS == Logic.LEVELS.length + 8, "Ocho grados con enseñanzas");
        for (int l = 0; l < Wisdom.GROUPS; l++) {
            String[] ideas = Wisdom.of(l);
            int m = ideas.length, seen = 0;
            check(m > 0 && m <= 31, "Número de ideas de " + l);
            for (int i = 0; i < m; i++) {
                String s = ideas[i], title = l == 0 && (Wisdom.GIFT >> i & 1) == 1 ? "Regalo de Mukyū" : Wisdom.taught(l) ? Grade.NAME[Wisdom.trail(l)] : Logic.LEVELS[l];
                int from = doc.indexOf("\n### " + title + "\n"), to = doc.indexOf("\n#", from + 1);
                check(from >= 0 && to > from, "docs/trofeos.md no tiene " + title);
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
        // Cada idea está en un pergamino y solo en uno; el de Mukyū tiene las cinco regaladas.
        check(Wisdom.SCROLL.length == Grade.COUNT && Integer.bitCount(Wisdom.mask(0, 0)) == 5, "Un pergamino por senda");
        for (int g = 0; g < Grade.COUNT; g++) {
            check(Wisdom.SCROLL[g].length > 0 && Wisdom.gift(g) == (g == 0 || Grade.follows(g)), "Pergamino regalado " + g);
            if (Grade.follows(g)) check(Wisdom.SCROLL[g].length == 1 && Wisdom.of(Wisdom.SCROLL[g][0]).length == 3 && Wisdom.trail(Wisdom.SCROLL[g][0]) == g, "Enseñanzas " + g);
        }
        int[] kept = new int[Wisdom.GROUPS];
        for (int g = 0; g < Wisdom.SCROLL.length; g++) for (int l : Wisdom.SCROLL[g]) {
            check((kept[l] & Wisdom.mask(g, l)) == 0, "Idea en dos pergaminos");
            kept[l] |= Wisdom.mask(g, l);
        }
        for (int l = 0; l < kept.length; l++) check(kept[l] == (1 << Wisdom.of(l).length) - 1, "Ideas sin pergamino");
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
        int n = Grade.COUNT;
        check(n == 17 && Grade.KANJI.length == n && Grade.NAME.length == n && Grade.STARS.length == n
                && Grade.CHEER.length == n && Grade.MEANING.length == n && Grade.STANDS.length == n, "Datos de cada grado");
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
        int[] need = {1, 10, 10, 10, 10, 11, 8, 2, 1, 1, 1, 11, 1, 1, 1, 1, 16}, none = new int[n];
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
        // Los grados añadidos siguen en el nivel del anterior y cada nivel tiene el suyo.
        int follow = 0, trials = 0;
        Set<Integer> kinds = new TreeSet<>();
        for (int l = 0; l < n; l++) {
            check(l == 0 || Grade.level(l) >= Grade.level(l - 1), "Orden de los niveles");
            check(Grade.follows(l) == (Grade.puzzles(l) == 1 && l > 0) && (Grade.follows(l) || l == 0 || Grade.exam(l)), "Grado de continuación " + l);
            if (Grade.follows(l)) follow++;
            if (Grade.exam(l)) { trials++; check(kinds.add(Grade.trial(l)), "Examen repetido"); }
        }
        check(follow == 8 && trials == 9 && kinds.contains(0) && kinds.contains(trials - 1), "Ocho grados añadidos y nueve exámenes");
        for (int l = 0; l < Logic.LEVELS.length; l++) check(Grade.level(Grade.first(l)) == l && !Grade.follows(Grade.first(l)), "Grado del nivel " + l);
        check(Grade.first(7) == Grade.JUDAN && Grade.first(8) == Grade.JUGODAN && Grade.NAME[Grade.JUDAN].equals("Jūdan") && Grade.NAME[Grade.JUGODAN].equals("Jūgodan"), "Jūdan y Jūgodan");
        // Paso de nueve a diecisiete: nadie pierde ninguno y no quedan huecos.
        for (int k = 0; k <= 9; k++) {
            int now = Grade.widen((1 << k) - 1), top = k == 0 ? -1 : k <= 7 ? k - 1 : k == 8 ? Grade.JUDAN : Grade.JUGODAN;
            check(now == (1 << top + 1) - 1, "Conversión de " + k + " grados");
        }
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
        int n = 0, total = 0, notes = 0, valid = 0;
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
            // Vale el descarte del motor y nunca el número bueno; al azar, casi ninguno.
            for (int c = 0; c < 81; c++) for (int d = 1; d <= 9; d++) if ((w.cand[c] & Grid.bit(d)) != 0) {
                Step s = w.discard(c, d);
                notes++;
                if (s != null) valid++;
                check(s == null ? (w.key.elim[c] & Grid.bit(d)) == 0 : sol[c] != d && !s.places() && s.level >= 4 && (s.elim[c] & Grid.bit(d)) != 0, "Descarte del muro");
            }
        }
        check(n > total * 3 / 4, "Pocos muros: " + n);
        check(valid * 10 < notes, "Demasiados descartes válidos");
        System.out.println("Muros: " + n + " de " + total + " sudokus; valen " + valid + " de " + notes + " descartes; se abren con " + names);
    }

    static void teaching(List<String> bank) {
        Random r = new Random(3);
        for (int k = 0; k < 200; k++) {
            int[] p = Teaching.plan(r);
            check(p.length == Teaching.QUESTIONS && p[0] >= Teaching.FIRST, "Jugadas del examen");
            for (int i = 1; i < p.length; i++) check(p[i] > p[i - 1], "Técnica repetida");
        }
        for (int i = 0; i < Lesson.ALL.length; i++) check(Lesson.ALL[i].places == i < Teaching.FIRST, "Lección que coloca " + i);
        for (int k = 0; k < 200; k++) {
            int ok = 0;
            for (boolean b : Teaching.good(r)) if (b) ok++;
            check(ok >= 3 && ok <= 5 && ok < Teaching.PASS && Teaching.QUESTIONS - ok < Teaching.PASS, "Jugadas buenas: " + ok);
        }
        int[] kinds = new int[3];
        int[][] by = new int[Lesson.ALL.length][3];
        long slowest = 0;
        for (String x : bank) {
            if (Drill.lessonOf(x) < Teaching.FIRST) continue;
            for (int k = 0; k < 5; k++) {
                Drill d = Drill.parse(x).shuffled(r);
                long t = System.nanoTime();
                Pupil p = k == 0 ? Pupil.good(d) : Pupil.bad(d, r);
                slowest = Math.max(slowest, System.nanoTime() - t);
                if (p == null) continue;
                kinds[p.kind]++;
                by[d.lesson][p.kind]++;
                pupil(p, notes(d), d.game.solution);
            }
        }
        for (int i = Teaching.FIRST; i < Lesson.ALL.length; i++)
            check(by[i][0] == 30 && by[i][1] >= 10, "Pocas jugadas de " + Lesson.ALL[i].name + ": " + Arrays.toString(by[i]));
        check(kinds[2] > 200, "Pocos descartes de más: " + kinds[2]);
        // Lo normal es que un examen enseñe los dos fallos.
        Map<Integer, List<String>> lines = new HashMap<>();
        for (String x : bank) lines.computeIfAbsent(Drill.lessonOf(x), k -> new ArrayList<>()).add(x);
        int both = 0;
        for (int k = 0; k < 200; k++) {
            int[] plan = Teaching.plan(r), seen = new int[3];
            boolean[] good = Teaching.good(r);
            for (int i = 0; i < plan.length; i++) {
                List<String> l = lines.get(plan[i]);
                Pupil p;
                do {
                    Drill d = Drill.parse(l.get(r.nextInt(l.size()))).shuffled(r);
                    p = good[i] ? Pupil.good(d) : Pupil.bad(d, r);
                } while (p == null);
                seen[p.kind]++;
            }
            if (seen[1] > 0 && seen[2] > 0) both++;
        }
        check(both > 140, "Exámenes con los dos fallos: " + both + " de 200");
        System.out.println("Exámenes con los dos fallos: " + both + " de 200");
        System.out.println("El alumno: " + kinds[0] + " jugadas buenas, " + kinds[1] + " con un candidato sin ver y " + kinds[2] + " con un descarte de más; la más lenta, " + slowest / 1000000 + " ms");
    }

    /** Comprueba lo que dice el alumno leyendo solo la jugada: el fallo tiene que ser uno, seguro y estar donde se dice. */
    private static void pupil(Pupil p, int[] cand, int[] sol) {
        Step s = p.step;
        String id = s.name + " " + p.kind + ": " + s.where + " " + s.why;
        check(s.name.equals(Lesson.ALL[p.drill.lesson].name), "Otra técnica: " + id);
        Set<Integer> breaks = breakers(s, cand), strays = new TreeSet<>(), wrong = new TreeSet<>();
        int gone = 0;
        for (int c = 0; c < 81; c++) {
            if (s.elim[c] == 0) continue;
            gone++;
            check((s.elim[c] & ~cand[c]) == 0, "Descarta lo que no está: " + id);
            if (!reaches(s, c)) strays.add(c);
            if ((s.elim[c] & Grid.bit(sol[c])) != 0) wrong.add(c);
        }
        check(gone > 0, "Sin descartes: " + id);
        check(!id.contains(" de el ") && !id.contains(" a el "), "Contracción: " + id);
        // El patrón tiene que estar entero: ninguna línea del pez, número ni celda del grupo con una sola opción.
        if (s.name.equals("X-Wing") || s.name.equals("Pez espada")) for (int c : s.cells)
            check(Arrays.stream(s.cells).filter(x -> byRows(s) ? Grid.row(x) == Grid.row(c) : Grid.col(x) == Grid.col(c)).count() > 1, "Pez cojo: " + id);
        if (s.name.contains("desnud")) for (int c : s.cells) check(Integer.bitCount(cand[c] & s.digits) > 1, "Grupo cojo: " + id);
        if (s.name.contains("ocult")) for (int d = 1; d <= 9; d++) if ((s.digits & Grid.bit(d)) != 0) {
            int b = Grid.bit(d);
            check(Arrays.stream(s.cells).filter(c -> (cand[c] & b) != 0).count() > 1, "Grupo cojo: " + id);
        }
        Set<Integer> here = Collections.singleton(p.cell);
        if (p.kind != Pupil.GOOD) check(p.digit == sol[p.cell] && (cand[p.cell] & Grid.bit(p.digit)) != 0, "El fallo no es seguro: " + id);
        if (p.kind == Pupil.GOOD) check(p.cell == -1 && breaks.isEmpty() && strays.isEmpty() && wrong.isEmpty(), "Jugada buena con fallo: " + id);
        if (p.kind == Pupil.UNSEEN) {
            check(breaks.equals(here) && strays.isEmpty() && !wrong.isEmpty() && s.elim[p.cell] == 0, "Fallo dudoso en " + p.cell + ": " + breaks + " " + strays + " " + id);
            check(Arrays.stream(p.fixed.elim).allMatch(m -> m == 0) && Arrays.stream(p.fixed.cells).anyMatch(c -> c == p.cell), "Corrección: " + id);
        }
        if (p.kind == Pupil.EXCESS) {
            check(breaks.isEmpty() && strays.equals(here) && wrong.equals(here) && gone > 1, "Descarte dudoso en " + p.cell + ": " + breaks + " " + strays + " " + id);
            check(p.fixed.elim[p.cell] == 0, "Corrección: " + id);
        }
        check(p.why().indexOf('{') < 0 && p.why().length() > 40, "Explicación: " + p.why());
    }

    /** Celdas que desmienten el patrón, con las notas que ve el jugador. */
    private static Set<Integer> breakers(Step s, int[] cand) {
        Set<Integer> out = new TreeSet<>();
        int[] k = s.cells;
        switch (s.name) {
            case "Candidatos alineados": case "Candidatos confinados": case "Pareja oculta": case "Trío oculto":
                others(s.context, s.digits, k, cand, out);
                break;
            case "Pareja desnuda": case "Trío desnudo": case "Cuarteto desnudo":
                check(Integer.bitCount(s.digits) == k.length, "Tamaño del grupo");
                for (int c : k) if ((cand[c] & ~s.digits) != 0) out.add(c);
                break;
            case "X-Wing": case "Pez espada":
                for (int c : k) others(Grid.UNITS[byRows(s) ? Grid.row(c) : 9 + Grid.col(c)], s.digits, k, cand, out);
                break;
            case "Rascacielos":
                for (int i = 0; i < 4; i += 2) others(Grid.UNITS[Grid.row(k[0]) == Grid.row(k[1]) ? Grid.row(k[i]) : 9 + Grid.col(k[i])], s.digits, k, cand, out);
                break;
            case "XY-Wing": case "XYZ-Wing":
                for (int c : k) if (Integer.bitCount(cand[c]) != (c == k[0] && s.name.equals("XYZ-Wing") ? 3 : 2)) out.add(c);
                break;
            case "Rectángulo único":
                for (int i = 0; i < 3; i++) if (cand[k[i]] != s.digits) out.add(k[i]);
                check((cand[k[3]] & s.digits) == s.digits, "Cuarta esquina");
                break;
            case "W-Wing":
                for (int i = 0; i < 2; i++) if (cand[k[i]] != s.digits) out.add(k[i]);
                int z = 0, told = 0;
                for (int m : s.elim) z |= m;
                for (int u = 0; u < 27; u++) if (s.where.endsWith(" " + Logic.unitName(u) + ".")) {
                    others(Grid.UNITS[u], s.digits & ~z, k, cand, out);
                    told++;
                }
                check(told == 1, "Enlace sin decir: " + s.where);
                break;
            case "Cadena de un número":
                for (int i = 0; i < s.chain.length; i += 2) {
                    Set<Integer> all = new TreeSet<>();
                    boolean strong = false;
                    for (int[] u : Grid.UNITS) {
                        int a = s.chain[i], b = s.chain[i + 1];
                        if (Arrays.stream(u).filter(c -> c == a || c == b).count() < 2) continue;
                        Set<Integer> here = new TreeSet<>();
                        others(u, s.digits, new int[]{a, b}, cand, here);
                        strong |= here.isEmpty();
                        all.addAll(here);
                    }
                    if (!strong) out.addAll(all);
                }
                break;
            case "Cadena XY":
                for (int c : s.chain) if (Integer.bitCount(cand[c]) != 2) out.add(c);
                break;
            default: throw new AssertionError(s.name);
        }
        return out;
    }

    private static void others(int[] unit, int digits, int[] cells, int[] cand, Set<Integer> out) {
        for (int c : unit) if ((cand[c] & digits) != 0 && Arrays.stream(cells).noneMatch(x -> x == c)) out.add(c);
    }

    /** Si el pez se apoya en filas, según lo que dice el alumno. */
    private static boolean byRows(Step s) { return s.where.contains("las filas"); }

    /** Si el descarte en esa celda se sigue del patrón. */
    private static boolean reaches(Step s, int c) {
        int[] k = s.cells, ends;
        switch (s.name) {
            case "Candidatos alineados":
                return Grid.box(c) != Grid.box(k[0]) && Arrays.stream(k).allMatch(x -> Grid.row(x) == Grid.row(c)) | Arrays.stream(k).allMatch(x -> Grid.col(x) == Grid.col(c));
            case "Candidatos confinados":
                return Arrays.stream(k).allMatch(x -> Grid.box(x) == Grid.box(c)) && Arrays.stream(s.context).noneMatch(x -> x == c);
            case "Pareja desnuda": case "Trío desnudo": case "Cuarteto desnudo":
                return Arrays.stream(k).allMatch(x -> Grid.sees(x, c));
            case "Pareja oculta": case "Trío oculto":
                return Arrays.stream(k).anyMatch(x -> x == c);
            case "X-Wing": case "Pez espada":
                return Arrays.stream(k).anyMatch(x -> byRows(s) ? Grid.col(x) == Grid.col(c) : Grid.row(x) == Grid.row(c))
                        && Arrays.stream(k).noneMatch(x -> byRows(s) ? Grid.row(x) == Grid.row(c) : Grid.col(x) == Grid.col(c));
            case "Rectángulo único": return c == k[3];
            case "Rascacielos":
                boolean rows = Grid.row(k[0]) == Grid.row(k[1]), any = false;
                for (int x = 0; x < 2; x++) for (int y = 2; y < 4; y++)
                    any |= (rows ? Grid.col(k[x]) == Grid.col(k[y]) : Grid.row(k[x]) == Grid.row(k[y])) && Grid.sees(c, k[1 - x]) && Grid.sees(c, k[5 - y]);
                return any;
            case "XY-Wing": ends = new int[]{k[1], k[2]}; break;
            case "XYZ-Wing": ends = k; break;
            case "W-Wing": ends = new int[]{k[0], k[1]}; break;
            default: ends = new int[]{s.chain[0], s.chain[s.chain.length - 1]};
        }
        return Arrays.stream(ends).allMatch(x -> Grid.sees(x, c));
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

    /** Después del final: los cambios llegan a tiempo, duran unos segundos y no dejan rastro. Con lector de pantalla se quedan y hay una sola respuesta. */
    static void calm(List<String> bank) {
        Random r = new Random(8);
        List<String> l = new ArrayList<>();
        for (String s : bank) if (s.charAt(0) - '0' == Calm.LEVEL) l.add(s);
        int[] seen = new int[3];
        for (int k = 0; k < 1500; k++) {
            boolean stay = k % 3 == 0;
            Calm m = new Calm(new Game(Grid.parse(l.get(k % l.size()).substring(1)), Calm.LEVEL, ""), stay, r);
            Game g = m.game;
            check(g.count(0) == Calm.EMPTY && !m.tick() && m.left == Calm.WATCH, "Empieza antes de tiempo");
            for (int c = 0; c < 81; c++) if (g.val[c] == 0) {
                check(!m.place(c, g.solution[c] % 9 + 1) && g.val[c] == 0 && m.state == Calm.FILL && m.place(c, g.solution[c]), "Últimos números");
            }
            check(m.state == Calm.WAIT && Arrays.equals(g.val, g.solution), "Tablero completo");
            int shown = 0;
            for (int s = 1; s <= Calm.WATCH; s++) {
                m.answer(m.changed.keySet());
                check(m.state == Calm.WAIT, "Respuesta antes de tiempo");
                int had = m.changed.size();
                boolean draw = m.tick();
                int odd = 0;
                for (int c = 0; c < 81; c++) if (g.wrong(c)) {
                    odd++;
                    check(m.changed.get(c) == g.val[c], "Número que se mostró");
                }
                check(draw || m.changed.size() == had && s != Calm.WATCH, "Redibujar");
                // Cada cambio dura lo suyo y nunca hay dos a la vez, salvo que se queden.
                check(stay ? odd == m.changed.size() : odd < 2, "Cambios a la vista");
                shown += odd;
                check(m.changed.size() == had || s >= 3 && s <= Calm.WATCH - 3, "Cambio en el borde");
            }
            check(m.state == Calm.ASK && m.left == 0 && m.changed.size() < 3, "Fin de la calma");
            seen[m.changed.size()]++;
            check(stay || shown == Calm.HOLD * m.changed.size(), "Duración de los cambios");
            for (int c = 0; c < 81; c++) check(g.wrong(c) == (stay && m.changed.containsKey(c)), stay ? "Cambios" : "La calma deja rastro");
            // Lo que promete la explicación con lector de pantalla: cada número cambiado se repite en su fila, su columna y su bloque.
            if (stay) for (int c : m.changed.keySet()) for (int u : new int[]{0, 1, 2}) {
                boolean twin = false;
                for (int x = 0; x < 81; x++) twin |= x != c && g.val[x] == g.val[c] && (u == 0 ? Grid.row(x) == Grid.row(c) : u == 1 ? Grid.col(x) == Grid.col(c)
                        : Grid.row(x) / 3 == Grid.row(c) / 3 && Grid.col(x) / 3 == Grid.col(c) / 3);
                check(twin, "Número cambiado sin repetir");
            }
            if (stay && k < 900) check(repairs(g.val) == 1, "Más de una respuesta");
            boolean right = k % 2 == 0;
            Set<Integer> say = new TreeSet<>(m.changed.keySet());
            if (!right && !say.remove(40)) say.add(40);
            m.answer(say);
            check(m.state == (right ? Calm.RIGHT : Calm.WRONG), "Respuesta");
        }
        check(seen[0] > 250 && seen[1] > 600 && seen[2] > 250, "Reparto de cambios " + Arrays.toString(seen));
    }

    /** Maneras de dejar bien un tablero lleno cambiando dos celdas como mucho. Solo hace falta tocar las que chocan. */
    static int repairs(int[] v) {
        List<Integer> bad = clashing(v);
        if (bad.isEmpty()) return 1;
        int n = 0;
        for (int i = 0; i < bad.size(); i++) for (int d = 1; d <= 9; d++) {
            int c = bad.get(i), old = v[c];
            if (d == old) continue;
            v[c] = d;
            if (clashing(v).isEmpty()) n++;
            else for (int j = i + 1; j < bad.size(); j++) for (int e = 1; e <= 9; e++) {
                int x = bad.get(j), was = v[x];
                if (e == was) continue;
                v[x] = e;
                if (clashing(v).isEmpty()) n++;
                v[x] = was;
            }
            v[c] = old;
        }
        return n;
    }

    static List<Integer> clashing(int[] v) {
        List<Integer> l = new ArrayList<>();
        for (int c = 0; c < 81; c++) for (int p : Grid.PEERS[c]) if (v[p] == v[c]) { l.add(c); break; }
        return l;
    }

    /** Celdas en el orden en que las resuelve el motor. */
    static List<Integer> order(int[] val) {
        List<Integer> l = new ArrayList<>();
        int[] cand = Grid.candidates(val);
        for (Step s; (s = Logic.next(val, cand)) != null; s.apply(val, cand)) if (s.places()) l.add(s.placeCell);
        return l;
    }

    static void sakki(List<String> bank) {
        Random r = new Random(5);
        List<String> l = new ArrayList<>();
        for (String s : bank) if (s.charAt(0) - '0' == Sakki.LEVEL) l.add(s.substring(1));
        // Lo que más tarda, repartido entre los núcleos.
        int[] hard = l.parallelStream().mapToInt(p -> Sakki.beforeHard(Grid.parse(p))).toArray();
        List<Integer> good = new ArrayList<>();
        List<List<Integer>> before = new ArrayList<>();
        for (int i = 0; i < hard.length; i++) {
            before.add(order(Grid.parse(l.get(i))).subList(0, Math.max(0, hard[i])));
            check(new Sakki(new Game(Grid.parse(l.get(i)), Sakki.LEVEL, ""), false, r, hard[i]).fits() == hard[i] >= Sakki.EARLY, "Tablero apto");
            if (hard[i] >= Sakki.EARLY) good.add(i);
        }
        check(good.size() > l.size() * 4 / 5, "Pocos tableros para el sakki: " + good.size());
        int early = 81, late = 0, clash = 0, shortest = 9999, longest = 0, ahead = 0, far = 0, own = 0, total = 6000;
        List<int[]> sample = new ArrayList<>();
        for (int k = 0; k < total; k++) {
            boolean slow = k % 2 == 1;
            int b = good.get(k % good.size());
            Sakki s = new Sakki(new Game(Grid.parse(l.get(b)), Sakki.LEVEL, ""), slow, r, hard[b]);
            Game g = s.game;
            int empty = g.count(0), last = -1;
            // Pone en cualquier orden lo que se puede deducir antes del último paso extremo y después, lo demás.
            List<Integer> todo = new ArrayList<>(before.get(b)), rest2 = new ArrayList<>();
            Collections.shuffle(todo, r);
            for (int c = 0; c < 81; c++) if (g.val[c] == 0 && !todo.contains(c)) rest2.add(c);
            Collections.shuffle(rest2, r);
            todo.addAll(rest2);
            for (int c : todo) {
                for (int i = 0; i < 40; i++) check(!s.tick() && s.target < 0, "Ataque a quien no juega");
                check(g.place(last = c, g.solution[c], true), "Colocar");
                s.placed(c);
                if (s.target >= 0) break;
            }
            check(s.target >= 0, "Sin ataque");
            if (k % 7 == 0) {
                for (int i = Sakki.SPARE; i > 0; i--) {
                    check(s.spare() == i, "Errores que quedan");
                    s.miss();
                    check(s.state == Sakki.RUNNING, "Error sin perdonar");
                }
                if (k % 2 == 0) {
                    s.miss();
                    check(s.state == Sakki.SPENT && !s.tick(), "Tercer error perdonado");
                    continue;
                }
            }
            int c = s.target, fake = g.val[c], wrong = 0, rest = g.count(0);
            for (int x = 0; x < 81; x++) if (g.wrong(x)) wrong++;
            check(wrong == 1 && !g.given(c) && c != last && rest > 0, "Ataque");
            if (g.clashes(c, fake)) clash++;
            early = Math.min(early, empty - rest);
            late = Math.max(late, empty - rest);
            own++;
            if (empty - rest <= hard[b]) {
                ahead++;
                if (sample.size() < 160) {
                    int[] v = g.val.clone();
                    v[c] = g.solution[c];
                    sample.add(v);
                }
            }
            if (Math.max(Math.abs(Grid.row(c) - Grid.row(last)), Math.abs(Grid.col(c) - Grid.col(last))) >= Sakki.FAR) far++;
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
        check(ahead > own * 97 / 100 && far > own * 9 / 10, "Ataques tardíos o cercanos: " + ahead + " y " + far + " de " + own);
        // Comprobado resolviendo desde el momento del ataque: todavía hace falta un paso extremo.
        check(sample.parallelStream().allMatch(v -> Sakki.beforeHard(v) >= 0), "Ataque con lo difícil ya resuelto");
        System.out.println("Sakki: " + good.size() + " de " + l.size() + " tableros sirven; de " + own + " ataques, ninguno choca, " + ahead + " llegan con lo más difícil por delante y " + far
                + " lejos de donde se escribe; con entre " + early + " y " + late + " números puestos y de " + shortest + " a " + longest + " s de cuenta atrás");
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
        m.put("zanshin", 1);
        m.put("origins", 1);
        m.put("wisdom", (1 << Wisdom.FACTS.length) - 1);
        for (int l = 1; l < Logic.LEVELS.length; l++) m.put("wisdom_" + l, (1 << Wisdom.of(l).length) - 1);
        m.put("elements", 3);
        m.put("rules", 2);
        m.put("st2_base", 1);
        m.put("st0_clean", 2);
        m.put("st6_after", 7);
        m.put("howto_1", 3);
        m.put("seen_0", new Tour("", 300, new Random(1)).seen);
        m.put("seen_8", "f".repeat(75));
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
        m.put("seen_3", "no es hexadecimal");
        m.put("game_2026-12-01", "1|roto");
        check(Backup.write(m, d).equals(text), "Copia datos estropeados");
        check(Backup.read(Backup.write(new HashMap<>(), d)).data.isEmpty(), "Copia vacía");
    }
}
