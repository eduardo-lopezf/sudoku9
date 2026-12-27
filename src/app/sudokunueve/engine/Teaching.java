package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** El alumno, examen final de jūdan: explica sus jugadas y hay que decir si están bien o dónde fallan. */
public final class Teaching {
    /** Jugadas de un examen y aciertos que hacen falta. */
    public static final int QUESTIONS = 10, PASS = 8;
    /** Jugadas buenas de un examen, como poco y como mucho: contar no ayuda, y darlo todo por bueno no basta. */
    static final int FEW = 3, MANY = 5;
    /** Primera lección que descarta candidatos. Las que colocan números serían demasiado fáciles de comprobar. */
    public static final int FIRST = 3;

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

    /** Qué jugadas del examen están bien. */
    public static boolean[] good(Random r) {
        boolean[] a = new boolean[QUESTIONS];
        int[] order = Grid.perm(QUESTIONS, r);
        for (int i = FEW + r.nextInt(MANY - FEW + 1); i > 0; i--) a[order[i]] = true;
        return a;
    }
}
