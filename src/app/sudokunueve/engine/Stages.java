package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Shuhari, examen final de sandan: encontrar descartes en tres etapas, cada vez con menos ayuda. */
public final class Stages {
    /** Seguir la forma: se dice la técnica. Romperla: se dan tres posibles. Dejarla: no se dice nada. */
    public static final int SHU = 0, HA = 1, RI = 2, COUNT = 3;
    /** Ejercicios de cada etapa, fallos que se perdonan en ella y técnicas entre las que elegir en la segunda. */
    public static final int EACH = 3, SPARE = 1, OPTIONS = 3;
    /** Técnicas de Experto y de Maestro, [desde, hasta). La primera etapa solo usa las de Maestro. */
    static final int FIRST = 7, MASTER = 11, END = 15;

    private Stages() { }

    /** Técnicas de una etapa, sin repetir, de la más sencilla a la más difícil. */
    public static int[] plan(int stage, Random r) {
        List<Integer> l = new ArrayList<>();
        for (int i = stage == SHU ? MASTER : FIRST; i < END; i++) l.add(i);
        Collections.shuffle(l, r);
        return sorted(l.subList(0, EACH));
    }

    /** Técnicas que valen en un ejercicio. En la segunda etapa, la del ejercicio y otras dos cualesquiera. */
    public static int[] allowed(int stage, int lesson, Random r) {
        List<Integer> l = new ArrayList<>();
        if (stage == RI) for (int i = Teaching.FIRST; i < Lesson.ALL.length; i++) l.add(i);
        else l.add(lesson);
        while (stage == HA && l.size() < OPTIONS) {
            int i = FIRST + r.nextInt(END - FIRST);
            if (!l.contains(i)) l.add(i);
        }
        return sorted(l);
    }

    /** El paso de alguna de esas técnicas que justifica el descarte, o null. */
    public static Step answer(Drill d, int[] allowed, int cell, int digit) {
        for (int i : allowed) {
            Step s = d.answer(i, cell, digit);
            if (s != null) return s;
        }
        return null;
    }

    private static int[] sorted(List<Integer> l) {
        int[] a = new int[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        Arrays.sort(a);
        return a;
    }
}
