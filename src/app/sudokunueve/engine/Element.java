package app.sudokunueve.engine;

import java.util.Random;

/** Una de las cinco pruebas cortas de los elementos, examen final de jūgodan. */
public final class Element {
    public static final int EARTH = 0, WATER = 1, FIRE = 2, WIND = 3, VOID = 4, COUNT = 5;
    /** Nivel del tablero, celdas vacías al empezar y errores que se perdonan. En el fuego, cada error resta tiempo. */
    private static final int[] LEVEL = {1, 4, 2, 1, 2}, EMPTY = {30, 81, 45, 81, 24}, ERRORS = {0, 1, Integer.MAX_VALUE, 2, 2};
    /** Agua: números puestos o segundos hasta que el tablero cambia de forma. */
    public static final int STEPS = 4, CHANGE = 60, SLOW_CHANGE = 150;
    /** Agua: los cambios de 0 a 5 mueven las celdas; este transforma los números. */
    public static final int DIGITS = 6;
    /** Fuego: segundos que arde como mucho sin poner nada, los que añade cada número y los que quita un error. */
    public static final int CLOCK = 60, SLOW_CLOCK = 150, FEED = 8, SLOW_FEED = 20, BURN = 15;
    /** Vacío: segundos para memorizar, veces que se puede volver a mirar y segundos de cada una. Con más tiempo, el doble. */
    public static final int MEMORIZE = 30, LOOKS = 8, LOOK = 5;

    public static final int RUNNING = 0, WON = 1, LOST = 2;

    public final int kind;
    public final Game game;
    public int state = RUNNING, errors, placed;
    /** Agua y fuego: segundos que quedan. Vacío: segundos que el tablero seguirá a la vista. */
    public int left;
    /** Agua: último cambio de forma, o -1; cuántos ha habido y números que faltan para el siguiente. */
    public int change = -1, flows, steps = STEPS;
    /** Vacío: veces que aún se puede mirar. */
    public int looks = LOOKS;
    /** Celdas que ya tenían número al empezar: las que oculta el vacío. */
    public final boolean[] initial = new boolean[81];

    private final boolean slow;
    private final Random random;

    /** Nivel del que tiene que ser el tablero de una prueba. */
    public static int level(int kind) { return LEVEL[kind]; }

    /** Celdas vacías al empezar una prueba. */
    public static int empties(int kind) { return EMPTY[kind]; }

    /** Pruebas con reloj, que se pueden hacer con más tiempo. */
    public static boolean timed(int kind) { return kind == WATER || kind == FIRE || kind == VOID; }

    public Element(int kind, Game g, boolean slow, Random r) {
        this.kind = kind;
        this.slow = slow;
        game = g;
        random = r;
        Sakki.fill(g, EMPTY[kind], r);
        for (int c = 0; c < 81; c++) initial[c] = g.val[c] != 0;
        if (kind == WATER) left = slow ? SLOW_CHANGE : CHANGE;
        if (kind == FIRE) left = slow ? SLOW_CLOCK : CLOCK;
        if (kind == VOID) left = slow ? 2 * MEMORIZE : MEMORIZE;
    }

    /** Errores que aún se perdonan. */
    public int spare() { return ERRORS[kind] - errors; }

    /** Celdas por llenar. */
    public int empty() { return game.count(0); }

    public boolean veiled() { return kind == VOID && state == RUNNING && left == 0; }

    /** Pasa un segundo. Devuelve true si cambia algo más que el reloj. */
    public boolean tick() {
        if (state != RUNNING || left == 0 || --left > 0) return false;
        if (kind == WATER) flow();
        if (kind == FIRE) state = LOST;
        return true;
    }

    /** Vuelve a mostrar el tablero del vacío unos segundos. */
    public boolean look() {
        if (!veiled() || looks == 0) return false;
        looks--;
        left = slow ? 2 * LOOK : LOOK;
        return true;
    }

    /** Pone un número en una celda vacía. False si no va ahí: entonces no se escribe y cuenta como error. */
    public boolean place(int c, int d) {
        // En el vacío solo se escribe de memoria.
        if (state != RUNNING || game.val[c] != 0 || kind == VOID && !veiled()) return false;
        if (game.solution[c] != d) {
            errors++;
            if (kind == FIRE) left = Math.max(0, left - BURN);
            if (spare() < 0 || kind == FIRE && left == 0) state = LOST;
            return false;
        }
        game.val[c] = d;
        game.manual[c] = 0;
        for (int p : Grid.PEERS[c]) game.manual[p] &= ~Grid.bit(d);
        placed++;
        if (kind == FIRE) left = Math.min(slow ? SLOW_CLOCK : CLOCK, left + (slow ? SLOW_FEED : FEED));
        if (game.full()) state = WON;
        else if (kind == WATER && --steps == 0) flow();
        return true;
    }

    /** El tablero toma otra forma, nunca dos veces seguidas la misma clase de cambio. Sigue siendo el mismo sudoku. */
    private void flow() {
        int before = change;
        do change = random.nextInt(2) == 0 ? DIGITS : random.nextInt(DIGITS); while (change == before);
        int[] src = new int[81], digits = new int[10];
        for (int c = 0; c < 81; c++) src[c] = change == DIGITS ? c : from(change, Grid.row(c), Grid.col(c));
        for (int d = 1; d <= 9; d++) digits[d] = d;
        // Todos los números pasan a ser otro.
        if (change == DIGITS) {
            boolean fixed;
            do {
                int[] p = Grid.perm(9, random);
                fixed = false;
                for (int d = 1; d <= 9; d++) fixed |= (digits[d] = p[d - 1] + 1) == d;
            } while (fixed);
        }
        game.transform(src, digits);
        flows++;
        steps = STEPS;
        left = slow ? SLOW_CHANGE : CHANGE;
    }

    /** Celda de la que viene la de esa fila y columna: dos giros, dos reflejos y dos corrimientos de bloques. */
    private static int from(int change, int r, int c) {
        switch (change) {
            case 0: return (8 - c) * 9 + r;
            case 1: return c * 9 + 8 - r;
            case 2: return r * 9 + 8 - c;
            case 3: return (8 - r) * 9 + c;
            case 4: return r * 9 + (c + 6) % 9;
            default: return (r + 6) % 9 * 9 + c;
        }
    }
}
