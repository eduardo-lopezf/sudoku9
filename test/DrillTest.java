import app.sudokunueve.engine.*;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Pruebas de la práctica de técnicas: DrillTest practice.txt */
public class DrillTest {
    static final AtomicInteger answers = new AtomicInteger(), extra = new AtomicInteger(), same = new AtomicInteger();

    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] a) throws Exception {
        List<String> lines = Files.readAllLines(Path.of(a[0]));
        int[] per = new int[Lesson.ALL.length];
        for (String s : lines) per[Drill.lessonOf(s)]++;
        for (int i = 0; i < per.length; i++) {
            check(per[i] >= 10, "Pocas posiciones de " + Lesson.ALL[i].name);
            check(Lesson.index(Lesson.ALL[i].name) == i, "Nombre repetido " + Lesson.ALL[i].name);
        }
        // Dentro de cada lección, de la más sencilla a la más difícil, y con una subida que se note.
        double[] effort = lines.parallelStream().mapToDouble(s -> Drill.parse(s).effort()).toArray();
        double first = 0;
        for (int i = 0; i < effort.length; i++) {
            boolean start = i == 0 || Drill.lessonOf(lines.get(i)) != Drill.lessonOf(lines.get(i - 1));
            if (start) first = effort[i];
            else check(effort[i] >= effort[i - 1], "Desordenada " + lines.get(i));
            boolean end = i + 1 == effort.length || Drill.lessonOf(lines.get(i + 1)) != Drill.lessonOf(lines.get(i));
            if (end) check(effort[i] >= 1.8 * first, "Sin subida de dificultad en " + Drill.lessonOf(lines.get(i)));
        }
        lines.parallelStream().forEach(s -> {
            Drill d = Drill.parse(s);
            check(d.format().equals(s), "Formato " + s);
            position(d, s);
            Drill v = d.shuffled(new Random(s.hashCode()));
            if (v == d) same.incrementAndGet();
            position(v, s);
        });
        System.out.println("OK " + lines.size() + " posiciones; respuestas válidas " + answers + ", fuera del ejemplo " + extra
                + "; sin variante " + same);
    }

    static void position(Drill d, String line) {
        Lesson l = Lesson.ALL[d.lesson];
        Game g = d.game;
        check(Grid.solve(g.val, 2, null, null) == 1, "Solución no única " + line);
        check(d.valid(), "No toca " + l.name + " en " + line);
        Step s = d.step();
        check(s.places() == l.places && g.autoNotes != l.places, "Tipo de lección " + l.name);
        if (!l.places) for (int i = 0; i < 81; i++) for (int k = 1; k <= 9; k++)
            check(d.candidate(i, k) == ((g.notes()[i] & Grid.bit(k)) != 0), "Las notas no son los candidatos " + line);
        for (int c = 0; c < 81; c++) for (int k = 1; k <= 9; k++) {
            boolean example = s.places() ? s.placeCell == c && s.placeDigit == k : (s.elim[c] & Grid.bit(k)) != 0;
            Step t = d.answer(c, k);
            check(t != null || !example, "No acepta su propio ejemplo " + l.name + " " + line);
            if (t == null) continue;
            answers.incrementAndGet();
            if (!example) extra.incrementAndGet();
            check(t.name.equals(l.name) && !t.why.isEmpty(), "Otra técnica " + t.name);
            // Toda respuesta aceptada es cierta y la explicación habla de ella.
            if (l.places) check(g.solution[c] == k && t.placeCell == c && t.placeDigit == k, "Coloca mal " + l.name + " " + line);
            else {
                check((t.elim[c] & Grid.bit(k)) != 0, "Explica otro descarte " + line);
                for (int i = 0; i < 81; i++) check((t.elim[i] & Grid.bit(g.solution[i])) == 0, "Descarta la solución " + l.name + " " + line);
            }
        }
    }
}
