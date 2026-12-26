package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Enseñar, examen final de jūdan: se muestra una jugada y hay que decir qué técnica la justifica. */
public final class Teaching {
    /** Jugadas de un examen, aciertos que hacen falta y respuestas entre las que elegir. */
    public static final int QUESTIONS = 10, PASS = 8, OPTIONS = 4;
    /** Primera lección que descarta candidatos. Las que colocan números serían demasiado fáciles de distinguir. */
    public static final int FIRST = 3;
    /** Las respuestas falsas salen de las técnicas más cercanas a la buena. */
    private static final int NEAR = 7;

    private Teaching() { }

    /** Técnicas de un examen, sin repetir, de la más sencilla a la más difícil. */
    public static int[] plan(Random r) {
        List<Integer> l = new ArrayList<>();
        for (int i = FIRST; i < Lesson.ALL.length; i++) l.add(i);
        Collections.shuffle(l, r);
        int[] a = new int[QUESTIONS];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        Arrays.sort(a);
        return a;
    }

    /** La técnica buena y otras que no justifican ninguno de sus descartes, barajadas. */
    public static int[] options(Drill d, Step s, Random r) {
        List<Integer> near = new ArrayList<>(), l = new ArrayList<>();
        for (int i = FIRST; i < Lesson.ALL.length; i++) if (i != d.lesson) near.add(i);
        Collections.sort(near, (x, y) -> Math.abs(x - d.lesson) - Math.abs(y - d.lesson));
        Collections.shuffle(near.subList(0, NEAR), r);
        l.add(d.lesson);
        for (int i : near) if (l.size() < OPTIONS && !justifies(d, s, i)) l.add(i);
        Collections.shuffle(l, r);
        int[] a = new int[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }

    /** Si otra técnica también permite alguno de los descartes. */
    static boolean justifies(Drill d, Step s, int lesson) {
        for (int c = 0; c < 81; c++) for (int x = 1; x <= 9; x++)
            if ((s.elim[c] & Grid.bit(x)) != 0 && d.answer(lesson, c, x) != null) return true;
        return false;
    }
}
