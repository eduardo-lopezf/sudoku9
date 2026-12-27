package app.sudokunueve.engine;

import java.util.Arrays;

/** El muro, examen final de yondan: un sudoku detenido donde ya no queda ninguna jugada sencilla. */
public final class Wall {
    /** El mismo nivel que los sudokus de la senda. */
    public static final int LEVEL = Grade.YONDAN;
    /** Muros seguidos que hay que superar y segundos de espera después de un fallo. */
    public static final int GOAL = 3, BREATH = 30;
    /** Dificultad de los pasos que hacen de un tablero un muro: técnicas de Maestro o de los niveles extremos. */
    static final int HARD = 4;

    /** Números a la vista, y los candidatos que quedan justo antes del paso que abre el muro. */
    public final int[] val, cand;
    /** El paso más difícil de los que hacen falta para poner el siguiente número. */
    public final Step key;

    private Wall(int[] val, int[] cand, Step key) {
        this.val = val;
        this.cand = cand;
        this.key = key;
    }

    /** El paso de alguna técnica de las lecciones que justifica descartar ese candidato, o null. Adivinar un número no abre el muro. */
    public Step discard(int cell, int d) {
        for (int i = Teaching.FIRST; i < Lesson.ALL.length; i++) {
            Step s = Logic.find(Lesson.ALL[i].name, val, cand, cell, d);
            if (s != null) return s;
        }
        return null;
    }

    /** Primer muro de un sudoku, o null si no tiene ninguno que se pueda explicar sin suposiciones. */
    public static Wall find(int[] puzzle) {
        int[] val = puzzle.clone();
        while (true) {
            // Siempre desde los candidatos a la vista: lo que ve el jugador al empezar.
            int[] cand = Grid.candidates(val), before = null;
            Step key = null;
            boolean trial = false;
            while (true) {
                Step s = Logic.next(val, cand);
                if (s == null) return null;
                if (s.places()) {
                    if (key != null && key.level >= HARD && !trial) return new Wall(val, before, key);
                    s.apply(val, cand);
                    break;
                }
                trial |= s.trial;
                if (key == null || s.level >= key.level) {
                    key = s;
                    before = cand.clone();
                }
                s.apply(val, cand);
            }
            if (Arrays.stream(val).noneMatch(x -> x == 0)) return null;
        }
    }
}
