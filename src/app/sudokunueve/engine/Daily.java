package app.sudokunueve.engine;

import java.util.List;
import java.util.Random;

/**
 * El sudoku de cada fecha, igual en todos los teléfonos. Sale de su propio banco, assets/daily.txt, que no se toca:
 * cambiar su tamaño, su orden, la semilla o {@link Grid#shuffle} cambiaría los retos de todas las fechas. Lo vigila DailyTest.
 */
public final class Daily {
    /** Lunes a domingo. */
    private static final int[] LEVEL = {0, 1, 1, 2, 2, 3, 4};

    private Daily() {}

    public static int level(LocalDate d) { return LEVEL[d.getDayOfWeek() - 1]; }

    /** @param bank los sudokus de daily.txt del nivel que toca ese día */
    public static int[] board(List<String> bank, LocalDate d) {
        Random r = new Random(d.toEpochDay() * 7919);
        return Grid.shuffle(Grid.parse(bank.get(r.nextInt(bank.size()))), r);
    }
}
