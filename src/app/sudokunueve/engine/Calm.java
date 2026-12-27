package app.sudokunueve.engine;

import java.util.Collection;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Un tablero del examen de Rokudan: se completa y después, en silencio, pueden cambiar uno o dos números, o ninguno. Cada cambio dura
 * unos segundos y no deja rastro: solo lo ve quien sigue atento.
 */
public final class Calm {
    public static final int LEVEL = 2;
    /** Números por poner, tableros que hay que superar, fallos que se perdonan, segundos de calma y los que dura cada cambio. */
    public static final int EMPTY = 9, GOAL = 5, SPARE = 1, WATCH = 30, HOLD = 5;
    /** Segundos sin cambios al empezar y al terminar la calma, y los que separan un cambio del siguiente. */
    static final int EDGE = 3, GAP = 2;
    /** Cuántos números cambian, cada caso con la misma probabilidad. */
    private static final int[] CHANGES = {0, 1, 1, 2};

    /** Se ponen los últimos números, se espera, se responde y se ve el resultado. */
    public static final int FILL = 0, WAIT = 1, ASK = 2, RIGHT = 3, WRONG = 4;

    public final Game game;
    public int state = FILL;
    /** Segundos de calma que quedan. */
    public int left = WATCH;
    /** Celdas que ya han cambiado y el número que mostraron. */
    public final TreeMap<Integer, Integer> changed = new TreeMap<>();
    /** Si los números cambiados se quedan así, para quien usa un lector de pantalla y no puede ver el momento. */
    public final boolean stay;

    /** Celdas que van a cambiar, su número nuevo y los segundos que quedarán entonces. */
    private int[] cells, digits, when;
    private final Random random;

    public Calm(Game g, boolean stay, Random r) {
        game = g;
        this.stay = stay;
        random = r;
        Sakki.fill(g, EMPTY, r);
    }

    /** Pone un número que falta. False si no va ahí: entonces no se escribe. */
    public boolean place(int c, int d) {
        if (state != FILL || game.val[c] != 0 || game.solution[c] != d) return false;
        game.val[c] = d;
        if (game.full()) {
            state = WAIT;
            plan(CHANGES[random.nextInt(CHANGES.length)]);
        }
        return true;
    }

    /**
     * Elige los cambios, de uno en uno. Si se quedan, dos en la misma fila, columna o bloque, o dos que pasan al mismo número, podrían
     * dejar un tablero que también se arregla cambiando otras dos celdas: así siempre hay una sola respuesta.
     */
    void plan(int n) {
        cells = new int[n];
        digits = new int[n];
        when = new int[n];
        for (int i = 0; i < n; i++) {
            boolean ok;
            do {
                cells[i] = random.nextInt(81);
                digits[i] = random.nextInt(9) + 1;
                ok = digits[i] != game.solution[cells[i]];
                when[i] = EDGE + HOLD + random.nextInt(WATCH - 2 * EDGE - HOLD + 1);
                for (int j = 0; j < i; j++) ok &= cells[i] != cells[j] && !Grid.sees(cells[i], cells[j]) && digits[i] != digits[j]
                        && Math.abs(when[i] - when[j]) >= HOLD + GAP;
            } while (!ok);
        }
    }

    /** Pasa un segundo. Devuelve true si hay que volver a dibujar el tablero. */
    public boolean tick() {
        if (state != WAIT) return false;
        left--;
        boolean any = false;
        for (int i = 0; i < cells.length; i++) {
            if (when[i] == left) {
                game.val[cells[i]] = digits[i];
                changed.put(cells[i], digits[i]);
                any = true;
            } else if (when[i] - HOLD == left && !stay) {
                game.val[cells[i]] = game.solution[cells[i]];
                any = true;
            }
        }
        if (left == 0) state = ASK;
        return any || left == 0;
    }

    /** Responde qué celdas han cambiado; ninguna, si todo sigue en calma. */
    public void answer(Collection<Integer> marked) {
        if (state == ASK) state = changed.keySet().equals(new TreeSet<>(marked)) ? RIGHT : WRONG;
    }
}
