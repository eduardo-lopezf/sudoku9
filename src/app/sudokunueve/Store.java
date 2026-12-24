package app.sudokunueve;

import android.content.Context;
import android.content.SharedPreferences;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.LocalDate;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.YearMonth;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Ajustes, partidas guardadas, estadísticas y banco de sudokus. Todo queda en el teléfono. */
final class Store {
    static final String TIMER = "timer", ERRORS = "errors", PEERS = "peers", SAME = "same",
            CLEAN = "clean", HAPTIC = "haptic", LEFTY = "lefty", QUICK = "quick", SOUND = "sound";
    /** Lunes a domingo. */
    private static final int[] DAILY_LEVEL = {0, 1, 1, 2, 2, 3, 4};

    final SharedPreferences p;
    private final List<List<String>> bank = new ArrayList<>();

    Store(Context c) {
        p = c.getSharedPreferences("sudoku", Context.MODE_PRIVATE);
        for (int i = 0; i < Logic.LEVELS.length; i++) bank.add(new ArrayList<>());
        try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open("puzzles.txt")))) {
            for (String s; (s = r.readLine()) != null; ) bank.get(s.charAt(0) - '0').add(s.substring(1));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    boolean on(String key) { return p.getBoolean(key, !key.equals(LEFTY) && !key.equals(QUICK)); }
    void set(String key, boolean v) { p.edit().putBoolean(key, v).apply(); }
    int num(String key) { return p.getInt(key, 0); }
    void num(String key, int v) { p.edit().putInt(key, v).apply(); }

    // ---- Partidas ----

    private Game pick(int level, Random r, String daily) {
        List<String> l = bank.get(level);
        return new Game(Grid.shuffle(Grid.parse(l.get(r.nextInt(l.size()))), r), level, daily);
    }

    Game newGame(int level) { return pick(level, new Random(), ""); }

    static int dailyLevel(LocalDate d) { return DAILY_LEVEL[d.getDayOfWeek() - 1]; }

    /** El mismo sudoku para la misma fecha; retoma lo guardado si existe. */
    Game daily(LocalDate d) {
        Game g = Game.load(p.getString("game_" + d, ""));
        return g != null ? g : pick(dailyLevel(d), new Random(d.toEpochDay() * 7919), d.toString());
    }

    Game current() { return Game.load(p.getString("game_", "")); }

    void save(Game g) { p.edit().putString("game_" + g.daily, g.save()).apply(); }

    /** 0 pendiente, 1 completado, 2 completado sin errores ni pistas. */
    int dayState(LocalDate d) { return num("day_" + d); }

    /** Retos completados de un mes: {completados, sin errores ni pistas}. El trofeo se gana con todos los días. */
    int[] month(YearMonth m) {
        int[] n = new int[2];
        for (int i = 1; i <= m.lengthOfMonth(); i++) {
            int st = dayState(m.atDay(i));
            if (st > 0) n[0]++;
            if (st == 2) n[1]++;
        }
        return n;
    }

    // ---- Estadísticas ----

    static String key(int level, String name) { return "st" + level + "_" + name; }

    private void add(int level, String name, int n) { num(key(level, name), num(key(level, name)) + n); }

    void started(Game g) { add(g.level, "played", 1); }

    void abandoned(Game g) { num(key(g.level, "streak"), 0); }

    /** Devuelve true si es un nuevo mejor tiempo. */
    boolean won(Game g) {
        int l = g.level;
        boolean perfect = g.mistakes == 0 && g.hints == 0;
        add(l, "won", 1);
        add(l, "time", g.seconds);
        if (perfect) add(l, "perfect", 1);
        add(l, "streak", 1);
        num(key(l, "beststreak"), Math.max(num(key(l, "beststreak")), num(key(l, "streak"))));
        if (!g.daily.isEmpty()) num("day_" + g.daily, perfect ? 2 : 1);
        int best = num(key(l, "best"));
        if (best != 0 && best <= g.seconds) return false;
        num(key(l, "best"), Math.max(1, g.seconds));
        return true;
    }

    void resetStats() {
        SharedPreferences.Editor e = p.edit();
        for (String k : p.getAll().keySet()) if (k.matches("st\\d_.*")) e.remove(k);
        e.apply();
    }
}
