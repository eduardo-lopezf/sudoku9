package app.sudokunueve;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;

import app.sudokunueve.engine.Backup;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.LocalDate;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Skill;
import app.sudokunueve.engine.Streak;
import app.sudokunueve.engine.Wisdom;
import app.sudokunueve.engine.YearMonth;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Ajustes, partidas guardadas, estadísticas y banco de sudokus. Todo queda en el teléfono. */
final class Store {
    /** Modo de prueba: abre sendas, exámenes y temas sin que los exámenes cuenten. Tiene que estar en false en la versión normal. */
    static final boolean TESTING = true;

    static final String TIMER = "timer", ERRORS = "errors", PEERS = "peers", SAME = "same",
            CLEAN = "clean", HAPTIC = "haptic", LEFTY = "lefty", SOUND = "sound", ANIM = "anim",
            AUTOTHEME = "autotheme", HELPS = "helps";
    /** Un bit por cada frase de Fácil de {@link Wisdom} ya vista; los demás niveles añaden «_» y su número. */
    static final String WISDOM = "wisdom";
    /** Lunes a domingo. */
    private static final int[] DAILY_LEVEL = {0, 1, 1, 2, 2, 3, 4};

    final SharedPreferences p;
    private final AssetManager assets;
    private final List<List<String>> bank = new ArrayList<>();

    Store(Context c) {
        p = c.getSharedPreferences("sudoku", Context.MODE_PRIVATE);
        assets = c.getAssets();
        // Automático de serie, pero sin cambiar el aspecto a quien ya usaba la app.
        if (!p.contains(AUTOTHEME)) set(AUTOTHEME, p.getAll().isEmpty());
        gradeRules();
        // Hasta la 1.6 había una sola partida normal, guardada en "game_".
        Game old = Game.load(p.getString("game_", ""));
        if (old != null) save(old);
        if (p.contains("game_")) p.edit().remove("game_").apply();
    }

    // ---- Tema ----

    /** Tema que toca: el elegido o, en automático, el de día o el de noche. */
    int theme(boolean night) {
        int i = !on(AUTOTHEME) ? num("theme") : p.getInt(night ? "theme_night" : "theme_day", night ? 4 : 0);
        if (unlocked(i)) return i;
        // Lo elegido se conserva y vuelve al conseguir su grado.
        return !on(AUTOTHEME) || !night ? 0 : unlocked(Palette.PLUM) ? Palette.PLUM : theme(false);
    }

    /** Los temas se desbloquean con los grados. */
    boolean unlocked(int theme) {
        return TESTING || theme <= 0 || theme >= Palette.GRADE.length || earned(Palette.GRADE[theme]);
    }

    /** Si aparece marcado en los ajustes; en automático hay dos. */
    boolean chosen(int i) { return theme(Palette.dark(i)) == i; }

    void choose(int i) { num(!on(AUTOTHEME) ? "theme" : Palette.dark(i) ? "theme_night" : "theme_day", i); }

    /** Al activarlo, el tema actual pasa a ser el de su mitad del día; al quitarlo, se queda el que se ve. */
    void autoTheme(boolean on, boolean night) {
        int now = theme(night);
        set(AUTOTHEME, on);
        choose(now);
    }

    boolean on(String key) { return p.getBoolean(key, !key.equals(LEFTY)); }
    void set(String key, boolean v) { p.edit().putBoolean(key, v).apply(); }
    int num(String key) { return p.getInt(key, 0); }
    void num(String key, int v) { p.edit().putInt(key, v).apply(); }

    // ---- Partidas ----

    /** El banco se lee la primera vez que hace falta: el widget y continuar una partida no lo necesitan. */
    private void load() {
        for (int i = 0; i < Logic.LEVELS.length; i++) bank.add(new ArrayList<>());
        try (BufferedReader r = new BufferedReader(new InputStreamReader(assets.open("puzzles.txt")))) {
            for (String s; (s = r.readLine()) != null; ) bank.get(s.charAt(0) - '0').add(s.substring(1));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private Game pick(int level, Random r, String daily) {
        if (bank.isEmpty()) load();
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

    /** Partida normal guardada de un nivel, o null. */
    Game saved(int level) { return Game.load(p.getString("game_n" + level, "")); }

    /** Si hay una partida normal a medias en ese nivel. */
    boolean pending(int level) { return Game.pending(p.getString("game_n" + level, "")); }

    /** La última partida normal que se abrió, o null. */
    Game current() { return saved(num("last")); }

    /** Una partida normal por nivel y una por cada fecha de reto. */
    void save(Game g) {
        if (g.practice) return;
        SharedPreferences.Editor e = p.edit();
        if (g.daily.isEmpty()) e.putString("game_n" + g.level, g.save()).putInt("last", g.level);
        else e.putString("game_" + g.daily, g.save());
        e.apply();
    }

    /** 0 pendiente, 1 completado, 2 completado sin errores ni pistas. */
    int dayState(LocalDate d) { return num("day_" + d); }

    /** Racha de retos completados en fechas seguidas. */
    Streak streak() {
        List<Long> days = new ArrayList<>();
        for (Map.Entry<String, ?> e : p.getAll().entrySet())
            if (e.getKey().startsWith("day_") && e.getValue() instanceof Integer && (Integer) e.getValue() > 0)
                days.add(LocalDate.parse(e.getKey().substring(4)).toEpochDay());
        return new Streak(days, LocalDate.now().toEpochDay());
    }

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

    private static final int MAX_HISTORY = 100;

    /** Victorias de un nivel, de la más antigua a la más reciente: "aaaa-mm-dd=segundos". */
    List<String> history(int level) {
        List<String> l = new ArrayList<>();
        for (String s : p.getString(key(level, "history"), "").split(",")) if (!s.isEmpty()) l.add(s);
        return l;
    }

    void started(Game g) { if (!g.practice) add(g.level, "played", 1); }

    void abandoned(Game g) { num(key(g.level, "streak"), 0); }

    /** Devuelve true si es un nuevo mejor tiempo. Con pistas no cuenta: bastaría pedirlas todas para batirlo. */
    boolean won(Game g) {
        int l = g.level;
        boolean perfect = g.mistakes == 0 && g.hints == 0;
        add(l, "won", 1);
        add(l, "time", g.seconds);
        List<String> h = history(l);
        h.add(LocalDate.now() + "=" + g.seconds);
        while (h.size() > MAX_HISTORY) h.remove(0);
        p.edit().putString(key(l, "history"), String.join(",", h)).apply();
        if (perfect) add(l, "perfect", 1);
        if (perfect && g.auto != Game.USED) add(l, "clean", 1);
        add(l, "streak", 1);
        num(key(l, "beststreak"), Math.max(num(key(l, "beststreak")), num(key(l, "streak"))));
        if (!g.daily.isEmpty()) num("day_" + g.daily, perfect ? 2 : 1);
        if (g.hints > 0) return false;
        int best = num(key(l, "best"));
        if (best != 0 && best <= g.seconds) return false;
        num(key(l, "best"), Math.max(1, g.seconds));
        return true;
    }

    /** La idea del nivel que se gana al completar una partida sin errores, Pista ni Auto, o -1 si no toca. */
    int wisdom(Game g) {
        if (g.practice || g.mistakes + g.hints > 0 || g.auto == Game.USED) return -1;
        int seen = wisdom(g.level), i = Wisdom.pick(seen, Wisdom.of(g.level).length, new Random());
        num(wisdomKey(g.level), seen | 1 << i);
        return i;
    }

    /** Ideas ya ganadas en un nivel, un bit por cada una. */
    int wisdom(int level) { return num(wisdomKey(level)); }

    private static String wisdomKey(int level) { return level == 0 ? WISDOM : WISDOM + "_" + level; }

    /** Partidas ganadas en todos los niveles. */
    int wins() {
        int n = 0;
        for (int i = 0; i < Logic.LEVELS.length; i++) n += num(key(i, "won"));
        return n;
    }

    // ---- Grados ----

    /** Desde la 2.13 los grados se ganan en orden: quien ya jugaba vuelve a mukyū y lo ganado antes no cuenta para los demás. */
    private void gradeRules() {
        if (num("rules") >= 2) return;
        SharedPreferences.Editor e = p.edit().putInt("rules", 2).putInt("grades", num("grades") != 0 || wins() > 0 ? 1 : 0);
        for (int i = 0; i < Logic.LEVELS.length; i++) if (num(key(i, "won")) > 0) e.putInt(key(i, "base"), num(key(i, "won")));
        e.commit();
    }

    boolean earned(int level) { return (num("grades") >> level & 1) == 1; }

    /** Lo que se lleva hecho para un grado, de {@link Grade#need}. Cuentan las partidas normales y los retos diarios. */
    int toward(int level) {
        if (level == 0) {
            // Mukyū se gana con cualquier nivel.
            int n = 0;
            for (int i = 0; i < Logic.LEVELS.length; i++) n += num(key(i, "won")) - num(key(i, "base"));
            return n;
        }
        return before(level) + (Grade.exam(level) && Exam.passed(this, level) ? 1 : 0);
    }

    /** Lo mismo sin el examen final: lecciones obligatorias y sudokus sin errores ni ayudas. */
    int before(int level) {
        int n = Math.min(Grade.puzzles(level), num(key(level == Grade.KYU ? 0 : level, "clean")));
        if (Grade.required(level)) for (int i = Grade.TRAIL[level][0]; i < Grade.TRAIL[level][1]; i++) if (num(Academy.key(i)) >= Academy.GOAL) n++;
        for (int i = Grade.SKILLS[level][0]; i < Grade.SKILLS[level][1]; i++) if (num(HowTo.key(i)) >= Skill.STEPS) n++;
        return n;
    }

    /** Si ya se puede hacer el examen final de un grado. */
    boolean ready(int level) { return before(level) >= Grade.before(level); }

    /** Apunta los grados que se acaban de conseguir y los devuelve, del menor al mayor. */
    List<Integer> award() {
        int[] done = new int[Logic.LEVELS.length];
        for (int i = 0; i < done.length; i++) done[i] = toward(i);
        int had = num("grades"), now = Grade.award(had, done);
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < done.length; i++) if (((now ^ had) >> i & 1) == 1) l.add(i);
        if (now != had) num("grades", now);
        return l;
    }

    /** Sustituye todos los datos por los de la copia, de una vez. */
    boolean restore(Backup b) {
        SharedPreferences.Editor e = p.edit().clear();
        for (Map.Entry<String, Object> x : b.data.entrySet()) {
            Object v = x.getValue();
            if (v instanceof Integer) e.putInt(x.getKey(), (Integer) v);
            else if (v instanceof Boolean) e.putBoolean(x.getKey(), (Boolean) v);
            else e.putString(x.getKey(), (String) v);
        }
        if (!b.data.containsKey(AUTOTHEME)) e.putBoolean(AUTOTHEME, false);
        boolean ok = e.commit();
        gradeRules();
        return ok;
    }

    /** Los grados conseguidos se conservan, como los trofeos. */
    void resetStats() {
        SharedPreferences.Editor e = p.edit();
        for (String k : p.getAll().keySet()) if (k.matches("st\\d_.*")) e.remove(k);
        e.apply();
    }
}
