package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Drill;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Lesson;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Step;
import app.sudokunueve.engine.Teaching;

/** Enseñar, examen final de jūdan: decir qué técnica justifica cada jugada. */
final class Master extends Exam {
    private Drill drill;
    private Step step;
    private int[] plan, options;
    /** Jugada actual, aciertos y respuesta elegida, o -1. */
    private int at, right, chosen;

    Master(MainActivity a) { super(a); }

    @Override int level() { return Grade.GODAN + 1; }
    @Override String title() { return "Enseñar"; }
    @Override Game game() { return drill == null ? null : drill.game; }
    @Override boolean running() { return drill != null && !over(); }
    @Override boolean timed() { return false; }
    @Override void reset() { drill = null; }
    @Override void place(int c, int d) { }
    @Override void tapCell(int c) { }

    private int wrong() { return at + (chosen >= 0 ? 1 : 0) - right; }

    /** Se han acabado las jugadas o ya no se puede aprobar. */
    private boolean over() { return chosen >= 0 && (at + 1 == Teaching.QUESTIONS || wrong() > Teaching.QUESTIONS - Teaching.PASS); }

    private void start() {
        plan = Teaching.plan(random);
        at = right = 0;
        deal();
    }

    private void deal() {
        drill = a.academy.any(plan[at]);
        step = drill.step();
        options = Teaching.options(drill, step, random);
        chosen = -1;
        begin();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("師範", "Shihan (師範) es el maestro que sirve de ejemplo. En muchas artes marciales, llegar a lo más alto no es vencer a más rivales, sino transmitir lo aprendido. Quien enseña necesita entender el porqué de cada movimiento. En el sudoku, es saber explicar una jugada, no solo hacerla.");
        section(b, "La prueba", t("Verás {0} jugadas ya hechas, cada una de una técnica distinta. En cada una, elige la técnica que la justifica.", Teaching.QUESTIONS));
        section(b, "Cómo se supera", t("Acierta al menos {0} de las {1}. No hay límite de tiempo y puedes repetirla las veces que quieras.", Teaching.PASS, Teaching.QUESTIONS));
        section(b, "Un consejo", "Mira primero las celdas marcadas y pregúntate qué tienen en común. Después, qué número desaparece y dónde.");
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    /** Lo que se ve en el tablero, también para quien usa un lector de pantalla. */
    private String play() {
        StringBuilder cells = new StringBuilder(), gone = new StringBuilder();
        for (int c : step.cells) cells.append(cells.length() > 0 ? ", " : "").append(Logic.cellName(c));
        for (int d = 1; d <= 9; d++) {
            StringBuilder in = new StringBuilder();
            for (int c = 0; c < 81; c++) if ((step.elim[c] & Grid.bit(d)) != 0) in.append(in.length() > 0 ? ", " : "").append(Logic.cellName(c));
            if (in.length() > 0) gone.append(gone.length() > 0 ? "; " : "").append(t("el {0} en {1}", d, in));
        }
        return t("Por las celdas {0} se descarta {1}. ¿Qué técnica lo justifica?", cells, gone);
    }

    private void answer(int lesson) {
        if (chosen >= 0) return;
        chosen = lesson;
        if (lesson == drill.lesson) right++;
        boolean passed = over() && right >= Teaching.PASS;
        a.sounds.play(passed ? Sounds.PERFECT : lesson == drill.lesson ? Sounds.DIGIT : Sounds.ERROR);
        if (passed) save(1);
        fill();
    }

    @Override
    void fill() {
        board.hint = step;
        board.hintSolved = true;
        boolean told = chosen >= 0, over = over(), ok = chosen == drill.lesson;
        LinearLayout words = a.box(true);
        words.addView(a.text(t("Jugada {0} de {1} · Aciertos: {2}", at + 1, Teaching.QUESTIONS, right), 14, a.pal.muted, true));
        words.addView(a.bar(at + (told ? 1 : 0), Teaching.QUESTIONS, !told), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        if (over) words.addView(a.text(right >= Teaching.PASS ? "Ya puedes enseñar: prueba superada" : "Aún no: repasa las lecciones y vuelve",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 6));
        if (told) words.addView(a.text(t(ok ? "¡Bien explicado! Es «{0}»." : "No es esa. Es «{0}».", t(Lesson.ALL[drill.lesson].name)),
                17, over ? a.pal.text : a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        message = told ? step.where + " " + step.why : play();
        say(words);
        if (over && right >= Teaching.PASS) unsaved(words);
        LinearLayout l = panel(words);
        if (over) {
            boolean won = right >= Teaching.PASS;
            if (!won) l.addView(a.button("Intentarlo otra vez", true, this::start), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
            l.addView(a.button("Volver a la senda", won, this::leave), MainActivity.lp(MATCH, WRAP, 0));
        } else if (told) l.addView(a.button("Siguiente", true, () -> { at++; deal(); }), MainActivity.lp(MATCH, WRAP, 0));
        else for (int i = 0; i < options.length; i += 2) {
            LinearLayout row = a.box(false);
            for (int k = i; k < Math.min(i + 2, options.length); k++) {
                int n = options[k];
                TextView v = a.button(Lesson.ALL[n].name, false, () -> answer(n));
                v.setPadding(a.dp(4), 0, a.dp(4), 0);
                v.setTextSize(15);
                LinearLayout.LayoutParams p = MainActivity.lp(0, WRAP, 1);
                p.setMargins(a.dp(4), a.dp(4), a.dp(4), a.dp(4));
                row.addView(v, p);
            }
            l.addView(row, MainActivity.lp(MATCH, WRAP, 0));
        }
    }
}
