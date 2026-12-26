package app.sudokunueve.engine;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Un sudoku en un código corto para compartirlo: SN, nivel, guion y el tablero, con una letra por cada grupo de vacías (a = 1, b = 2...). */
public final class Code {
    private static final Pattern CODE = Pattern.compile("SN(\\d)-([1-9a-z]{17,81})(?![1-9a-z])");

    private Code() {}

    public static String write(int level, int[] puzzle) {
        StringBuilder sb = new StringBuilder("SN").append(level).append('-');
        int gap = 0;
        for (int i = 0; i <= 81; i++) {
            if (i < 81 && puzzle[i] == 0 && gap < 26) { gap++; continue; }
            if (gap > 0) sb.append((char) ('a' + gap - 1));
            gap = i < 81 && puzzle[i] == 0 ? 1 : 0;
            if (i < 81 && puzzle[i] != 0) sb.append(puzzle[i]);
        }
        return sb.toString();
    }

    /** Partida nueva con el primer código válido que haya en el texto, o null. */
    public static Game find(String text) {
        for (Matcher m = CODE.matcher(text); m.find(); ) {
            int level = m.group(1).charAt(0) - '0', n = 0;
            int[] p = new int[81];
            boolean ok = level < Logic.LEVELS.length;
            for (char c : m.group(2).toCharArray()) {
                if (c >= 'a') n += c - 'a' + 1;
                else if (n < 81) p[n++] = c - '0';
                else ok = false;
            }
            if (ok && n == 81 && consistent(p) && Grid.solve(p, 2, null, null) == 1) return new Game(p, level, "");
        }
        return null;
    }

    private static boolean consistent(int[] p) {
        for (int i = 0; i < 81; i++) if (p[i] != 0) for (int j : Grid.PEERS[i]) if (p[j] == p[i]) return false;
        return true;
    }
}
