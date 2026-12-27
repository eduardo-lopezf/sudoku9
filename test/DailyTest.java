import app.sudokunueve.engine.*;

import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** El reto de cada fecha no puede cambiar entre versiones: DailyTest daily.txt */
public class DailyTest {
    /** Huella de los retos de 2020 a 2035, sacada de la 2.41. Si no coincide, hay que deshacer el cambio, no actualizarla. */
    static final String PRINT = "776c79e705dedc5f975a3bdc6250102eeb1f94c418d248ba2227c2018358a9b1";

    static void check(boolean ok, Object o) { if (!ok) throw new AssertionError(o); }

    public static void main(String[] a) throws Exception {
        Map<Integer, List<String>> bank = new TreeMap<>();
        for (String s : Files.readAllLines(Path.of(a[0]))) {
            bank.computeIfAbsent(s.charAt(0) - '0', k -> new ArrayList<>()).add(s.substring(1));
            check(Grid.solve(Grid.parse(s.substring(1)), 2, null, null) == 1, "Solución no única " + s);
        }
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        int n = 0;
        for (java.time.LocalDate j = java.time.LocalDate.of(2020, 1, 1); j.getYear() < 2036; j = j.plusDays(1), n++) {
            LocalDate d = LocalDate.parse(j.toString());
            int level = Daily.level(d);
            sha.update((d + " " + level + " " + Grid.format(Daily.board(bank.get(level), d)) + "\n").getBytes("US-ASCII"));
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : sha.digest()) hex.append(String.format("%02x", b));
        check(hex.toString().equals(PRINT), "Han cambiado los retos diarios: " + hex);
        System.out.println("OK " + n + " retos diarios");
    }
}
