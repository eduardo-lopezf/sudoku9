import app.sudokunueve.engine.Tour;

import java.util.*;

/** Las partidas nuevas no repiten sudoku hasta haber sacado todos los de su nivel. */
public class TourTest {
    static void check(boolean ok, Object o) { if (!ok) throw new AssertionError(o); }

    /** Saca varios seguidos, apuntándolos en out, y devuelve lo que queda guardado. */
    static String draw(String seen, int n, int times, Random r, List<Integer> out) {
        for (int i = 0; i < times; i++) {
            Tour t = new Tour(seen, n, r);
            check(t.index >= 0 && t.index < n, "Fuera del banco: " + t.index);
            check(t.seen.matches("[0-9a-f]+"), "No se puede guardar: " + t.seen);
            out.add(t.index);
            seen = t.seen;
        }
        return seen;
    }

    static void distinct(List<Integer> l, String msg) { check(new HashSet<>(l).size() == l.size(), msg); }

    public static void main(String[] a) {
        int n = 300;
        Set<Integer> first = new HashSet<>();
        Set<List<Integer>> orders = new HashSet<>();
        for (int seed = 0; seed < 200; seed++) {
            Random r = new Random(seed);
            List<Integer> l = new ArrayList<>();
            draw("", n, n + 5 * (n - 1), r, l);
            distinct(l.subList(0, n), "Repite antes de sacar los 300");
            // Cada vuelta siguiente trae los otros 299 antes de volver al último de la anterior.
            for (int k = n; k < l.size(); k += n - 1) distinct(l.subList(k - 1, k + n - 1), "Repite en otra vuelta");
            orders.add(new ArrayList<>(l.subList(0, n)));
            check(!l.subList(0, n).equals(l.subList(n - 1, 2 * n - 1)), "Mismo orden en dos vueltas");
        }
        check(orders.size() == 200, "Órdenes repetidos");
        for (int seed = 0; seed < 6000; seed++) first.add(new Tour("", n, new Random(seed * 7919L)).index);
        check(first.size() == n, "Hay sudokus que nunca salen los primeros: " + first.size());

        // Si el banco crece, los ya vistos siguen sin repetirse; si mengua, no se atasca.
        List<Integer> l = new ArrayList<>();
        Random r = new Random(9);
        String seen = draw("", n, 120, r, l);
        draw(seen, 1000, 880, r, l);
        distinct(l, "Repite al ampliar el banco");
        draw(draw("", n, 299, r, new ArrayList<>()), 40, 200, r, new ArrayList<>());
        draw("", 1, 5, r, new ArrayList<>());
        System.out.println("OK recorridos sin repetir");
    }
}
