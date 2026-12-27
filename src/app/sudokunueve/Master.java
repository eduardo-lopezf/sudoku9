package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Drill;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Pupil;
import app.sudokunueve.engine.Teaching;

/** El alumno, examen final de jūdan: explica sus jugadas y hay que decir si están bien o tocar la celda donde fallan. */
final class Master extends Exam {
    private Pupil pupil;
    private int[] plan;
    private boolean[] good;
    /** Jugada actual y aciertos. */
    private int at, right;
    /** Si ya se ha respondido, y si se ha acertado. */
    private boolean told, ok;
    /** Celda señalada en la respuesta, o -1 si se dio por buena. */
    private int said;

    Master(MainActivity a) { super(a); }

    @Override int level() { return Grade.JUDAN; }
    @Override String title() { return "El alumno"; }
    @Override Game game() { return pupil == null ? null : pupil.drill.game; }
    @Override boolean running() { return pupil != null && !told; }
    @Override boolean timed() { return false; }
    @Override void reset() { pupil = null; }
    @Override void place(int c, int d) { }

    /** Se han acabado las jugadas o ya no se puede aprobar. */
    private boolean over() { return told && (at + 1 == Teaching.QUESTIONS || at + 1 - right > Teaching.QUESTIONS - Teaching.PASS); }

    private void start() {
        plan = Teaching.plan(random);
        good = Teaching.good(random);
        at = right = 0;
        deal();
    }

    private void deal() {
        do {
            Drill d = a.academy.any(plan[at]);
            pupil = good[at] ? Pupil.good(d) : Pupil.bad(d, random);
        } while (pupil == null);
        told = false;
        begin();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("師範", "Shihan (師範) es el maestro que sirve de ejemplo. En muchas artes marciales, llegar a lo más alto no es vencer a más rivales, sino transmitir lo aprendido. Quien enseña necesita entender el porqué de cada movimiento. En el sudoku, es ver dónde falla la jugada de otro, no solo acertar con la tuya.");
        section(b, "La prueba", t("Un alumno te explica {0} jugadas, cada una de una técnica distinta. Unas están bien y otras tienen un solo fallo. Decide si la jugada vale o toca la celda donde falla.", Teaching.QUESTIONS));
        section(b, "Dónde puede fallar", "Unas veces no ha visto un candidato que rompe el patrón: toca la celda que lo tiene. Otras, el patrón es bueno, pero descarta de más: toca el descarte que sobra.");
        section(b, "Cómo se supera", t("Acierta al menos {0} de las {1}. No hay límite de tiempo y puedes repetirla las veces que quieras.", Teaching.PASS, Teaching.QUESTIONS));
        section(b, "Un consejo", "Comprueba en las notas cada cosa que dice, sin dar nada por hecho. Después, mira uno por uno los candidatos tachados.");
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    /** Señalar una celda no es responder: hay que confirmarlo con el botón. */
    @Override
    void tapCell(int c) {
        if (!running() || game().val[c] != 0) return;
        a.buzz(board);
        a.sounds.play(Sounds.CELL);
        cell = cell == c ? -1 : c;
        fill();
    }

    private void answer(int c) {
        if (told) return;
        told = true;
        said = c;
        ok = c == pupil.cell;
        if (ok) right++;
        cell = pupil.cell;
        boolean passed = over() && right >= Teaching.PASS;
        a.sounds.play(passed ? Sounds.PERFECT : ok ? Sounds.DIGIT : Sounds.ERROR);
        if (passed) save(1);
        fill();
    }

    /** Los descartes del alumno, también para quien usa un lector de pantalla. */
    private String gone() {
        StringBuilder gone = new StringBuilder();
        for (int d = 1; d <= 9; d++) {
            StringBuilder in = new StringBuilder();
            for (int c = 0; c < 81; c++) if ((pupil.step.elim[c] & Grid.bit(d)) != 0) in.append(in.length() > 0 ? ", " : "").append(Logic.cellName(c));
            if (in.length() > 0) gone.append(gone.length() > 0 ? "; " : "").append(t("el {0} en {1}", d, in));
        }
        return t("Descarta {0}.", gone);
    }

    private String verdict() {
        if (pupil.kind == Pupil.GOOD) return ok ? "Bien visto: la jugada es correcta" : "La jugada era correcta";
        return ok ? "Bien corregido" : said < 0 ? "Se te ha escapado un fallo" : "El fallo estaba en otra celda";
    }

    @Override
    void fill() {
        board.hint = told ? pupil.fixed : pupil.step;
        board.hintSolved = true;
        board.pointing = true;
        boolean over = over(), won = over && right >= Teaching.PASS;
        LinearLayout words = a.box(true);
        words.addView(a.text(t("Jugada {0} de {1} · Aciertos: {2}", at + 1, Teaching.QUESTIONS, right), 14, a.pal.muted, true));
        words.addView(a.bar(at + (told ? 1 : 0), Teaching.QUESTIONS, !told), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        if (over) words.addView(a.text(won ? "Ya puedes enseñar: prueba superada" : "Aún no: repasa las lecciones y vuelve",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 6));
        words.addView(a.text(told ? verdict() : t("El alumno ve «{0}»", t(pupil.step.name)), 17, over ? a.pal.text : a.pal.accent, true),
                a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        message = told ? pupil.why() : pupil.step.where + " " + pupil.step.why + " " + gone();
        say(words);
        if (!told) words.addView(a.text("¿Vale la jugada? Si no, toca la celda que rompe el patrón o el descarte que sobra.", 14, a.pal.muted, false),
                a.lpm(MATCH, WRAP, 0, 8, 0, 0));
        if (won) unsaved(words);
        LinearLayout l = panel(words);
        if (!told) {
            LinearLayout row = a.box(false);
            row.addView(half("Está bien", false, () -> answer(-1)), side());
            int c = cell;
            TextView bad = half(c >= 0 ? t("Falla en {0}", Logic.cellName(c)) : "Falla en…", true, () -> answer(c));
            bad.setEnabled(c >= 0);
            bad.setAlpha(c >= 0 ? 1 : .4f);
            row.addView(bad, side());
            l.addView(row, MainActivity.lp(MATCH, WRAP, 0));
            return;
        }
        // Salen donde estaban las respuestas: al principio no responden, por si se tocaba dos veces.
        long ready = SystemClock.uptimeMillis() + 600;
        if (!over) {
            l.addView(a.button("Siguiente", true, () -> { if (SystemClock.uptimeMillis() > ready) { at++; deal(); } }), a.lpm(MATCH, WRAP, 4, 4, 4, 4));
            return;
        }
        if (!won) l.addView(a.button("Intentarlo otra vez", true, () -> { if (SystemClock.uptimeMillis() > ready) start(); }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        l.addView(a.button("Volver a la senda", won, () -> { if (SystemClock.uptimeMillis() > ready) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
    }

    private TextView half(String text, boolean main, Runnable r) {
        TextView v = a.button(text, main, r);
        v.setPadding(a.dp(4), 0, a.dp(4), 0);
        return v;
    }

    private LinearLayout.LayoutParams side() {
        LinearLayout.LayoutParams p = MainActivity.lp(0, WRAP, 1);
        p.setMargins(a.dp(4), a.dp(4), a.dp(4), a.dp(4));
        return p;
    }
}
