package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * El ataque silencioso, examen final de godan, inspirado en la prueba del sakki: una partida normal en la que uno de los números
 * del jugador cambia sin avisar por otro que no choca con ninguno a la vista. El golpe llega por la espalda: justo al escribir
 * otro número y lejos de él. Si lo descubre a tiempo, empieza una cuenta atrás para terminar el sudoku sin errores.
 */
public final class Sakki {
    /** El mismo nivel que los sudokus de la senda. */
    public static final int LEVEL = Grade.GODAN;
    /** Segundos para esquivar el ataque y segundos de la cuenta atrás por cada celda vacía, también con más tiempo. */
    public static final int WINDOW = 30, SLOW = 60, PER_CELL = 20, SLOW_PER_CELL = 45, SHORTEST = 60;
    /** Errores que se perdonan antes de esquivar el ataque. */
    public static final int SPARE = 2;
    /** Números que se pueden poner, como poco, antes del último paso extremo: con menos habría muy pocos que vigilar. */
    public static final int EARLY = 8;
    /** Filas o columnas que separan, como poco, el ataque del número que se está escribiendo. */
    public static final int FAR = 4;
    /** Con tan pocas celdas vacías, si aún no ha habido ataque, vale también un cambio que choque. */
    private static final int REST = 8;

    /** El ataque da en el blanco, se señala un número correcto, se acaba la cuenta atrás, se falla durante ella o se falla demasiado antes. */
    public static final int RUNNING = 0, WON = 1, HIT = 2, FLINCH = 3, LATE = 4, ERROR = 5, SPENT = 6;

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
    /** Celdas vacías al empezar y números que se pueden poner antes de que haga falta el último paso extremo. */
    private final int empty, hard;
    /** Con cuántos números puestos llega el ataque, segundos que faltan para que dé en el blanco y errores cometidos antes de esquivarlo. */
    private int when, wait, misses;
    /** Celda que se atacó y el número que tiene que mostrar. */
    private int spot = -1, shown;

    public Sakki(Game g, boolean slow, Random r) { this(g, slow, r, beforeHard(g.puzzle)); }

    /** Con la cuenta de {@link #beforeHard} ya hecha, que es lo que más tarda. */
    public Sakki(Game g, boolean slow, Random r, int hard) {
        game = g;
        random = r;
        this.slow = slow;
        empty = g.count(0);
        this.hard = hard;
        // En la segunda mitad de ese tramo: ya hay números que vigilar y todavía queda lo más difícil.
        if (fits()) when = hard - r.nextInt(hard / 2 + 1);
    }

    /** Si el tablero sirve: antes del último paso extremo se pueden poner bastantes números. */
    public boolean fits() { return hard >= EARLY; }

    /**
     * Números que se pueden poner antes del último paso extremo, o -1 si no hay ninguno. Los demás no se pueden deducir sin él, así que
     * quien aún no ha pasado de esa cuenta tiene lo más difícil por delante, los ponga en el orden que los ponga.
     */
    public static int beforeHard(int[] puzzle) {
        int[] val = puzzle.clone(), cand = Grid.candidates(val);
        int n = 0, last = -1;
        for (Step s; (s = Logic.next(val, cand)) != null; s.apply(val, cand)) {
            if (s.level >= Logic.EXTREME) last = n;
            if (s.places()) n++;
        }
        return last;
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
        if (target < 0 || --wait > 0) return false;
        state = HIT;
        return true;
    }

    /**
     * Cambios de un número del jugador por otro incorrecto que no choca, o que choca, con los que se ven. El que se acaba de poner no
     * cambia: parecería un error propio. Los lejanos tampoco usan su cifra, que puede estar resaltada en todo el tablero.
     */
    private List<int[]> changes(int now, boolean clash, boolean far) {
        List<int[]> l = new ArrayList<>();
        for (int c = 0; c < 81; c++) {
            if (game.given(c) || game.val[c] == 0 || c == now) continue;
            if (far && (Math.max(Math.abs(Grid.row(c) - Grid.row(now)), Math.abs(Grid.col(c) - Grid.col(now))) < FAR || game.val[c] == game.val[now])) continue;
            for (int d = 1; d <= 9; d++) if (d != game.solution[c] && game.clashes(c, d) == clash && !(far && d == game.val[now])) l.add(new int[]{c, d});
        }
        return l;
    }

    /** Ataca si ya toca, justo cuando se escribe otro número. Si no hay un buen cambio, espera al siguiente. */
    private void strike(int now) {
        int own = empty - game.count(0);
        if (own < when) return;
        List<int[]> l = changes(now, false, true);
        // Última ocasión antes del paso más difícil: vale también uno cercano.
        if (l.isEmpty() && own >= hard) l = changes(now, false, false);
        if (l.isEmpty() && game.count(0) <= REST) l = changes(now, true, false);
        if (l.isEmpty()) return;
        int[] a = l.get(random.nextInt(l.size()));
        target = spot = a[0];
        shown = a[1];
        keep();
        wait = slow ? SLOW : WINDOW;
    }

    /** Deshacer o volver a un punto guardado no puede quitar el cambio, ni traerlo de vuelta. */
    public void keep() { if (spot >= 0) game.val[spot] = shown; }

    /** Se ha intentado poner un número donde no va. Durante la cuenta atrás se acaba el reto; antes, al tercero. */
    public void miss() {
        if (state != RUNNING) return;
        if (dodged) state = ERROR;
        else if (++misses > SPARE) state = SPENT;
    }

    /** Errores que aún se perdonan antes de esquivar el ataque. */
    public int spare() { return SPARE - misses; }

    /** Se acaba de poner un número correcto: es el momento en que puede llegar el ataque. */
    public void placed(int c) {
        if (game.done) state = WON;
        else if (spot < 0) strike(c);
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
