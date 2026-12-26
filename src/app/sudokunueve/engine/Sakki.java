package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * El ataque silencioso, examen final de godan, inspirado en la prueba del sakki: una partida normal en la que, en cualquier
 * momento, uno de los números del jugador cambia sin avisar por otro que no choca con ninguno a la vista. Si lo descubre a
 * tiempo, empieza una cuenta atrás para terminar el sudoku sin errores.
 */
public final class Sakki {
    /** El mismo nivel que los sudokus de la senda. */
    public static final int LEVEL = Grade.GODAN;
    /** Segundos para esquivar el ataque y segundos de la cuenta atrás por cada celda vacía, también con más tiempo. */
    public static final int WINDOW = 30, SLOW = 60, PER_CELL = 20, SLOW_PER_CELL = 45, SHORTEST = 60;
    /** Números que se ponen como poco antes del ataque y celdas que quedan vacías como poco. */
    private static final int FIRST = 3, REST = 8;
    /** Si en la segunda mitad quedan tan pocos cambios posibles, el ataque se adelanta: más tarde ya no habría ninguno que no choque. */
    private static final int FEW = 10;

    /** El ataque da en el blanco, se señala un número correcto, se acaba la cuenta atrás o se falla durante ella. */
    public static final int RUNNING = 0, WON = 1, HIT = 2, FLINCH = 3, LATE = 4, ERROR = 5;

    public final Game game;
    public int state = RUNNING;
    /** Celda atacada, o -1. */
    public int target = -1;
    /** Si ya se ha esquivado el ataque y corre la cuenta atrás. */
    public boolean dodged;
    /** Segundos que quedan de la cuenta atrás. */
    public int left;

    private final Random random;
    private final boolean slow;
    /** Números puestos y con cuántos llega el ataque; segundos que faltan para él o para que dé en el blanco. */
    private int placed, when, wait, last = -1;
    /** Celda que se atacó y el número que tiene que mostrar. */
    private int spot = -1, shown;

    public Sakki(Game g, boolean slow, Random r) {
        game = g;
        random = r;
        this.slow = slow;
        when = FIRST + r.nextInt(g.count(0) - REST - FIRST + 1);
        wait = 1 + r.nextInt(8);
    }

    /** Rellena el tablero hasta dejar vacías como mucho esas celdas. */
    static void fill(Game g, int empty, Random r) {
        List<Integer> l = new ArrayList<>();
        for (int c = 0; c < 81; c++) if (g.val[c] == 0) l.add(c);
        java.util.Collections.shuffle(l, r);
        for (int c : l.subList(Math.min(empty, l.size()), l.size())) g.val[c] = g.solution[c];
    }

    /** Pasa un segundo. Devuelve true si hay que volver a dibujar el tablero. */
    public boolean tick() {
        if (state != RUNNING) return false;
        if (dodged) {
            if (--left > 0) return false;
            state = LATE;
            return true;
        }
        // Solo llega a quien está jugando, nunca a quien espera.
        if (target < 0 && placed < when || --wait > 0) return false;
        if (target >= 0) state = HIT;
        // Al principio puede no haber todavía ningún cambio que no choque: espera al siguiente número.
        else if (changes(false).isEmpty() && game.count(0) > REST) return false;
        else strike();
        return true;
    }

    /** Cambios de un número del jugador por otro incorrecto que no choca, o que choca, con los que se ven. */
    private List<int[]> changes(boolean clash) {
        List<int[]> l = new ArrayList<>();
        for (int c = 0; c < 81; c++) {
            // El último número puesto no: parecería un error propio.
            if (game.given(c) || game.val[c] == 0 || c == last) continue;
            for (int d = 1; d <= 9; d++) if (d != game.solution[c] && game.clashes(c, d) == clash) l.add(new int[]{c, d});
        }
        return l;
    }

    private void strike() {
        List<int[]> l = changes(false);
        if (l.isEmpty()) l = changes(true);
        int[] a = l.get(random.nextInt(l.size()));
        target = spot = a[0];
        shown = a[1];
        keep();
        wait = slow ? SLOW : WINDOW;
    }

    /** Deshacer o volver a un punto guardado no puede quitar el cambio, ni traerlo de vuelta. */
    public void keep() { if (spot >= 0) game.val[spot] = shown; }

    /** Se ha intentado poner un número donde no va. Durante la cuenta atrás se acaba el reto. */
    public void miss() { if (state == RUNNING && dodged) state = ERROR; }

    /** Se acaba de poner un número correcto. */
    public void placed(int c) {
        placed++;
        last = c;
        if (game.done) state = WON;
        else if (spot < 0 && placed > game.count(0) && changes(false).size() <= FEW) when = wait = 1;
    }

    /** Señala un número propio: esquiva el ataque si es el cambiado y, si no, se acaba el reto. */
    public void dodge(int c) {
        if (state != RUNNING || dodged || game.given(c) || game.val[c] == 0) return;
        if (c != target) { state = FLINCH; return; }
        shown = game.solution[c];
        keep();
        target = -1;
        dodged = true;
        // Proporcional al avance: cuanto más falta, más tiempo.
        left = Math.max(SHORTEST, game.count(0) * (slow ? SLOW_PER_CELL : PER_CELL));
    }
}
