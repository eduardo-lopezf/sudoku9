package app.sudokunueve.engine;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Recorre los sudokus de un nivel al azar y sin repetir hasta haberlos sacado todos.
 * Lo ya visto se apunta por la posición en el banco: si el banco crece por el final, solo se añaden sudokus por ver.
 */
public final class Tour {
    /** Posición del sudoku que toca. */
    public final int index;
    /** Los ya vistos, incluido este: un bit por sudoku, en hexadecimal. */
    public final String seen;

    /** @param seen lo que dejó el sorteo anterior, o "" si es el primero */
    public Tour(String seen, int n, Random r) {
        BigInteger s = seen.isEmpty() ? BigInteger.ZERO : new BigInteger(seen, 16);
        List<Integer> left = left(s, n);
        if (left.isEmpty()) left = left(s = BigInteger.ZERO, n);
        index = left.get(r.nextInt(left.size()));
        // Al sacar el último empieza otra vuelta, con él ya visto para que no salga dos veces seguidas.
        this.seen = (left.size() == 1 ? BigInteger.ZERO : s).setBit(index).toString(16);
    }

    private static List<Integer> left(BigInteger seen, int n) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < n; i++) if (!seen.testBit(i)) l.add(i);
        return l;
    }
}
