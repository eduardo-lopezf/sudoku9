package app.sudokunueve;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import static app.sudokunueve.engine.Tr.t;

import app.sudokunueve.engine.Drill;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Lesson;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Skill;
import app.sudokunueve.engine.Step;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Aprender: lista de técnicas, lección con ejemplo y práctica. */
final class Academy {
    /** Aciertos sin ayuda para dar una técnica por aprendida. */
    static final int GOAL = 5;
    private static final String RULE = "Para completar la lección, resuelve {0} ejercicios sin pistas.";
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private final MainActivity a;
    private final Random random = new Random();
    private final List<List<String>> bank = new ArrayList<>();

    private int lesson, last, listScroll, from = MainActivity.ACADEMY;
    private Drill example, drill;
    /** Paso explicado: el que ha encontrado el jugador o el de la solución. Null mientras busca. */
    private Step shown;
    private int cell, digit;
    private boolean helped, revealed, learned;
    private String message;

    private BoardView board;
    private FrameLayout panel;

    Academy(MainActivity a) { this.a = a; }

    /** Al cambiar de idioma: descarta lo ya redactado. */
    void forget() {
        example = null;
        if (drill != null) deal();
    }

    private List<String> positions(int i) {
        if (bank.isEmpty()) {
            for (int k = 0; k < Lesson.ALL.length; k++) bank.add(new ArrayList<>());
            try (BufferedReader r = new BufferedReader(new InputStreamReader(a.getAssets().open("practice.txt")))) {
                for (String s; (s = r.readLine()) != null; ) bank.get(Drill.lessonOf(s)).add(s);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
        return bank.get(i);
    }

    /** El ejemplo de una técnica. */
    Drill first(int i) { return Drill.parse(positions(i).get(0)); }

    /** Una posición cualquiera de una técnica, barajada. */
    Drill any(int i) {
        List<String> l = positions(i);
        return Drill.parse(l.get(random.nextInt(l.size()))).shuffled(random);
    }

    static String key(int i) { return "drill_" + Lesson.ALL[i].name; }

    private int solved(int i) { return a.store.num(key(i)); }

    private int learnedCount() {
        int n = 0;
        for (int i = 0; i < Lesson.ALL.length; i++) if (solved(i) >= GOAL) n++;
        return n;
    }

    /** Resumen para la senda. */
    String progress() { return t("{0} de {1} técnicas", learnedCount(), Lesson.ALL.length); }

    // ---- Lista ----

    View list() {
        LinearLayout b = a.box(true);
        b.addView(a.text(t("{0} de {1} técnicas aprendidas. Aprendes una al resolver {2} ejercicios sin pistas, del más sencillo al más difícil.",
                learnedCount(), Lesson.ALL.length, GOAL), 15, a.pal.muted, false), a.lpm(MATCH, WRAP, 4, 0, 4, 4));
        if (a.locked(Logic.LEVELS.length - 1)) b.addView(a.text("Las lecciones se desbloquean al avanzar por las sendas.", 15, a.pal.muted, false),
                a.lpm(MATCH, WRAP, 4, 4, 4, 4));
        ScrollView[] sv = new ScrollView[1];
        b.addView(a.text("Jugar más rápido", 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 4, 14, 0, 8));
        for (int i = 0; i < HowTo.NAME.length; i++) {
            int n = i;
            if (i == Grade.SKILLS[Grade.SHODAN][0]) b.addView(a.text("Aprende a usar el tablero", 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 4, 14, 0, 8));
            b.addView(row(HowTo.NAME[i], a.store.num(HowTo.key(i)), Skill.STEPS, Grade.skillTrail(i), () -> {
                listScroll = sv[0].getScrollY();
                a.howto.open(n, MainActivity.ACADEMY);
            }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
        for (int i = 0; i < Lesson.ALL.length; i++) {
            int n = i;
            Lesson l = Lesson.ALL[i];
            boolean first = i == 0 || l.level != Lesson.ALL[i - 1].level && l.level > 1;
            if (first) b.addView(a.text(l.level < 2 ? "Primeros pasos" : l.level == Logic.EXTREME ? "Para los Extremos"
                    : t("Para {0}", Logic.levelName(l.level)), 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 4, 14, 0, 8));
            View row = row(l.name, solved(i), GOAL, Grade.trailOf(i), () -> {
                listScroll = sv[0].getScrollY();
                open(n, MainActivity.ACADEMY);
            });
            b.addView(row, a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
        LinearLayout page = (LinearLayout) a.page("Todas las lecciones", () -> { listScroll = 0; a.show(MainActivity.SENDA); }, b);
        sv[0] = (ScrollView) page.getChildAt(1);
        sv[0].post(() -> sv[0].scrollTo(0, listScroll));
        return page;
    }

    /** Fila de una lección o un reto, con lo que se lleva hecho. Con trail -1 no depende de ninguna senda. Si su senda aún no toca se ve desactivada, salvo lo ya completado. */
    View row(String name, int done, int goal, int trail, Runnable r) {
        LinearLayout row = a.box(false);
        row.setMinimumHeight(a.dp(54));
        row.setPadding(a.dp(16), a.dp(8), a.dp(16), a.dp(8));
        a.background(row, a.pal.surface, 14);
        row.addView(a.text(name, 16, a.pal.text, true), MainActivity.lp(0, WRAP, 1));
        boolean ok = done >= goal, locked = !ok && trail >= 0 && a.locked(trail);
        if (locked) row.addView(a.icon(R.drawable.ic_lock, null, a.pal.muted, null), MainActivity.lp(a.dp(24), a.dp(24), 0));
        else if (ok) row.addView(a.icon(R.drawable.ic_check, null, a.pal.accent, null), MainActivity.lp(a.dp(24), a.dp(24), 0));
        else row.addView(a.text(done + " / " + goal, 14, a.pal.muted, false));
        row.setContentDescription(t(name) + ", " + (ok ? t("aprendida") : locked ? a.unlock(trail) : t("{0} de {1}", done, goal)));
        if (locked) row.setAlpha(.55f);
        row.setOnClickListener(v -> {
            if (locked) { a.sounds.play(Sounds.BLOCKED); a.toast(a.unlock(trail)); return; }
            a.sounds.play(Sounds.CLICK);
            r.run();
        });
        return row;
    }

    // ---- Lección ----

    /** Abre una lección; al volver se regresa a la pantalla {@code from}. */
    void open(int n, int from) {
        lesson = n;
        this.from = from;
        example = null;
        a.show(MainActivity.LESSON);
    }

    void leaveLesson() { a.show(from); }

    View lesson() {
        Lesson l = Lesson.ALL[lesson];
        if (example == null) example = Drill.parse(positions(lesson).get(0));
        LinearLayout b = a.box(true);
        section(b, "La idea", l.idea);
        section(b, "Cómo encontrarla", l.how);
        Step s = example.step();
        BoardView e = view(example);
        e.hint = s;
        e.hintSolved = true;
        e.setContentDescription(t("Ejemplo.") + " " + s.where + " " + s.why);
        b.addView(e, a.lpm(MATCH, WRAP, 0, 0, 0, 10));
        section(b, "En este ejemplo", s.where + " " + s.why);
        if (solved(lesson) < GOAL) b.addView(a.text(t(RULE, GOAL), 14, a.pal.muted, false), a.lpm(MATCH, WRAP, 0, 0, 0, 10));
        b.addView(a.button(t("Practicar") + " · " + (solved(lesson) >= GOAL ? t("aprendida") : t("ejercicio {0} de {1}", solved(lesson) + 1, GOAL)), true,
                () -> { deal(); a.show(MainActivity.DRILL); }), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(l.name, this::leaveLesson, b);
    }

    private void section(LinearLayout b, String title, String body) {
        b.addView(a.text(title, 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        TextView t = a.text(body, 17, a.pal.text, false);
        t.setLineSpacing(0, 1.15f);
        b.addView(t, a.lpm(MATCH, WRAP, 0, 0, 0, 16));
    }

    private BoardView view(Drill d) {
        BoardView v = new BoardView(a);
        v.game = d.game;
        v.pal = a.pal;
        v.showSame = true;
        return v;
    }

    // ---- Práctica ----

    /**
     * Reparte otro ejercicio, distinto del ejemplo de la lección y del anterior. Las posiciones van de la más sencilla a la
     * más difícil y cada acierto sin ayuda pasa al tramo siguiente; con la técnica aprendida salen de los dos últimos.
     */
    private void deal() {
        List<String> l = positions(lesson);
        int done = solved(lesson), rest = l.size() - 1;
        int from = 1 + (done >= GOAL ? GOAL - 2 : done) * rest / GOAL, to = 1 + Math.min(done + 1, GOAL) * rest / GOAL, n;
        do n = from + random.nextInt(to - from); while (n == last && to - from > 1);
        last = n;
        drill = Drill.parse(l.get(n)).shuffled(random);
        shown = null;
        cell = -1;
        digit = 0;
        helped = revealed = learned = false;
        message = t(Lesson.ALL[lesson].places
                ? "Busca un caso de «{0}». Elige la celda y el número que va en ella."
                : "Busca un caso de «{0}». Elige una celda y el candidato que permite descartar.", t(Lesson.ALL[lesson].name));
    }

    View drill() {
        board = view(drill);
        board.onCell = c -> {
            if (shown != null) return;
            a.buzz(board);
            a.sounds.play(Sounds.CELL);
            cell = cell == c ? -1 : c;
            fill();
        };
        panel = new FrameLayout(a);
        View v = layout(Lesson.ALL[lesson].name, () -> a.show(MainActivity.LESSON), board, panel);
        fill();
        return v;
    }

    /** Barra con el título, tablero y panel, en vertical o en horizontal. */
    View layout(String title, Runnable back, BoardView board, View panel) {
        LinearLayout bar = a.box(false);
        bar.addView(a.icon(R.drawable.ic_back, "Volver", a.pal.text, back),
                MainActivity.lp(a.dp(48), a.dp(48), 0));
        TextView t = a.text(title, a.narrow() ? 15 : 18, a.pal.text, true);
        t.setMaxLines(2);
        bar.addView(t, MainActivity.lp(0, WRAP, 1));

        LinearLayout l;
        if (a.landscape()) {
            l = a.box(false);
            LinearLayout side = a.box(true);
            side.addView(bar, MainActivity.lp(MATCH, a.dp(48), 0));
            side.addView(panel, MainActivity.lp(MATCH, 0, 1));
            LinearLayout.LayoutParams bp = a.lpm(WRAP, MATCH, 10, 8, 10, 8), sp = MainActivity.lp(0, MATCH, 1);
            if (a.store.on(Store.LEFTY)) { l.addView(side, sp); l.addView(board, bp); }
            else { l.addView(board, bp); l.addView(side, sp); }
        } else {
            l = a.box(true);
            l.addView(bar, a.lpm(MATCH, a.dp(52), 4, 2, 4, 2));
            int size = Math.min(a.getResources().getDisplayMetrics().widthPixels - a.dp(12),
                    a.dp(a.getResources().getConfiguration().screenHeightDp * .5f));
            l.addView(board, MainActivity.lp(size, size, 0));
            LinearLayout.LayoutParams p = a.lpm(MATCH, 0, 0, 8, 0, 10);
            p.weight = 1;
            l.addView(panel, p);
        }
        return l;
    }

    private void fill() {
        board.selected = cell;
        // Una celda con número resalta el suyo; si no, se resalta el elegido en el teclado.
        board.activeDigit = cell >= 0 && drill.game.val[cell] != 0 ? 0 : digit;
        board.hint = shown;
        board.hintSolved = true;
        board.invalidate();

        LinearLayout l = a.box(true);
        l.setPadding(a.dp(10), 0, a.dp(10), 0);
        LinearLayout words = a.box(true);
        words.addView(steps(), a.lpm(MATCH, WRAP, 0, 2, 0, 10));
        if (shown != null) words.addView(a.text(learned ? "Técnica aprendida" : revealed ? "Solución" : "¡Bien visto!",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        TextView t = a.text(message, 16, a.pal.text, false);
        t.setLineSpacing(0, 1.1f);
        t.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        words.addView(t, MainActivity.lp(MATCH, WRAP, 0));
        ScrollView sv = new ScrollView(a);
        sv.addView(words);
        l.addView(sv, a.lpm(MATCH, 0, 6, 0, 6, 6));
        ((LinearLayout.LayoutParams) sv.getLayoutParams()).weight = 1;

        LinearLayout row = a.box(false);
        if (shown != null) {
            row.addView(a.button("Siguiente", true, () -> { deal(); a.show(MainActivity.DRILL); }), MainActivity.lp(0, WRAP, 1));
        } else {
            int cols = a.landscape() || a.compact() ? 5 : 3, h = a.getResources().getConfiguration().screenHeightDp;
            l.addView(a.keypad(cols, n -> {
                a.sounds.play(Sounds.CLICK);
                digit = digit == n ? 0 : n;
                fill();
            }, null), a.lpm(MATCH, a.dp(cols > 3 ? 100 : h < 760 ? 144 : 162), -4, 0, -4, 6));
            a.paintKeys(drill.game, digit, false);
            boolean places = Lesson.ALL[lesson].places, ready = cell >= 0 && digit != 0 && drill.game.val[cell] == 0;
            LinearLayout.LayoutParams p = MainActivity.lp(0, WRAP, 2), q = MainActivity.lp(0, WRAP, 3);
            p.rightMargin = q.leftMargin = a.dp(4);
            row.addView(a.button(helped ? "Solución" : "Pista", false, this::help), p);
            TextView go = a.button(!ready ? places ? "Colocar" : "Descartar"
                    : t(places ? "Colocar {0} en {1}" : "Descartar {0} en {1}", digit, Logic.cellName(cell)), true, this::check);
            go.setEnabled(ready);
            go.setAlpha(ready ? 1 : .4f);
            go.setPadding(a.dp(4), 0, a.dp(4), 0);
            row.addView(go, q);
        }
        l.addView(row, MainActivity.lp(MATCH, WRAP, 0));
        panel.removeAllViews();
        panel.addView(l, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    /** Por qué ejercicio va, de los cinco que hacen falta, con un tramo de barra por cada uno. */
    private View steps() {
        int done = Math.min(solved(lesson), GOAL);
        boolean free = done == GOAL && !learned;
        LinearLayout b = a.box(true);
        b.addView(a.text(free ? "Técnica aprendida · práctica libre"
                : shown == null ? t(helped ? "Ejercicio {0} de {1} · Con pista no sumará" : "Ejercicio {0} de {1} · Para completarla, hazlo sin pistas", done + 1, GOAL)
                : revealed || helped ? t("Con pista no suma: llevas {0} de {1}", done, GOAL)
                : t("Llevas {0} de {1}", done, GOAL), 14, a.pal.muted, true), MainActivity.lp(MATCH, WRAP, 0));
        if (free) return b;
        b.addView(bar(done, GOAL, shown == null), a.lpm(MATCH, WRAP, 0, 5, 0, 0));
        return b;
    }

    /** Un tramo por ejercicio: los hechos, el que toca y los que faltan. */
    View bar(int done, int goal, boolean playing) {
        LinearLayout bar = a.box(false);
        for (int i = 0; i < goal; i++) {
            View v = new View(a);
            a.background(v, i < done ? a.pal.accent : i == done && playing ? a.pal.same : a.pal.line, 3);
            LinearLayout.LayoutParams p = MainActivity.lp(0, a.dp(6), 1);
            if (i > 0) p.leftMargin = a.dp(4);
            bar.addView(v, p);
        }
        return bar;
    }

    /** Primero dice dónde mirar; después enseña la solución. */
    private void help() {
        a.sounds.play(Sounds.HINT);
        Step s = drill.step();
        if (!helped) {
            helped = true;
            message = s.where;
        } else {
            shown = s;
            revealed = true;
            cell = -1;
            message = s.why;
        }
        fill();
    }

    private void check() {
        String name = t(Lesson.ALL[lesson].name), at = Logic.cellName(cell);
        boolean places = Lesson.ALL[lesson].places, solution = drill.game.solution[cell] == digit;
        Step s = drill.answer(cell, digit);
        if (s != null) {
            shown = s;
            message = s.why;
            if (!helped) {
                a.store.num(key(lesson), solved(lesson) + 1);
                learned = solved(lesson) == GOAL;
                if (learned) a.award();
            }
            cell = -1;
            a.sounds.play(learned ? Sounds.PERFECT : places ? Sounds.DIGIT : Sounds.NOTE);
        } else {
            a.sounds.play(Sounds.BLOCKED);
            message = t(places ? solution ? "El {0} en {1} es correcto, pero no se deduce con «{2}». Busca otra celda."
                    : "El {0} en {1} no es correcto. Prueba otra vez."
                    : !drill.candidate(cell, digit) ? "El {0} no es candidato en {1}."
                    : solution ? "El {0} en {1} no se puede descartar. Revisa el patrón."
                    : "El {0} en {1} no se descarta con «{2}». Busca otro.", digit, at, name);
        }
        fill();
    }
}
