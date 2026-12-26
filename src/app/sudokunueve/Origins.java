package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Wisdom;

/** Los fundamentos, examen final de kyū: tres preguntas sencillas sobre el sudoku y su camino. No usa tablero. */
final class Origins extends Exam {
    private Wisdom.Question[] plan;
    private int[] order;
    /** Pregunta actual, aciertos y respuesta elegida, o -1. */
    private int at, right, chosen;

    Origins(MainActivity a) { super(a); }

    @Override int level() { return Grade.KYU; }
    @Override String title() { return "Los fundamentos"; }
    @Override Game game() { return null; }
    @Override boolean running() { return plan != null && !over(); }
    @Override boolean timed() { return false; }
    @Override void reset() { plan = null; }
    @Override void place(int c, int d) { }
    @Override void fill() { }

    private boolean over() { return chosen >= 0 && at + 1 == Wisdom.QUESTIONS; }

    private void start() {
        plan = Wisdom.exam(a.store.num(Store.WISDOM), random);
        at = right = 0;
        a.sounds.play(Sounds.NEW_GAME);
        deal();
    }

    private void deal() {
        order = Wisdom.order(plan[at], random);
        chosen = -1;
        a.show(MainActivity.EXAM);
    }

    @Override View view() { return plan == null ? intro() : question(); }

    @Override
    View intro() {
        LinearLayout b = meaning("基本", "Kihon (基本) son los fundamentos: lo primero que se aprende y lo que nunca se deja de practicar. Conocer de dónde viene un arte también es parte de la base. En el sudoku, es saber qué significa su nombre y por qué se resuelve con lógica.");
        section(b, "La prueba", t("Responde {0} preguntas sencillas sobre el sudoku. Cada una tiene tres respuestas y solo una es correcta.", Wisdom.QUESTIONS));
        section(b, "Cómo se supera", t("Acierta las {0}. No hay límite de tiempo y puedes repetirla las veces que quieras.", Wisdom.QUESTIONS));
        section(b, "Un consejo", "Cada Fácil que completas sin errores ni ayudas te regala una frase. Léelas: ahí están las respuestas.");
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    private void answer(int k) {
        if (chosen >= 0) return;
        chosen = k;
        if (k == 0) right++;
        boolean passed = over() && right == Wisdom.QUESTIONS;
        a.sounds.play(passed ? Sounds.PERFECT : k == 0 ? Sounds.DIGIT : Sounds.ERROR);
        if (passed) save(1);
        a.show(MainActivity.EXAM);
    }

    private View question() {
        Wisdom.Question q = plan[at];
        boolean told = chosen >= 0, over = over(), won = over && right == Wisdom.QUESTIONS;
        LinearLayout b = a.box(true);
        b.addView(a.text(t("Pregunta {0} de {1} · Aciertos: {2}", at + 1, Wisdom.QUESTIONS, right), 14, a.pal.muted, true));
        b.addView(a.bar(at + (told ? 1 : 0), Wisdom.QUESTIONS, !told), a.lpm(MATCH, WRAP, 0, 5, 0, 20));
        b.addView(a.text(q.ask, 21, a.pal.text, true), a.lpm(MATCH, WRAP, 0, 0, 0, 16));
        for (int k : order) {
            TextView v = a.button(q.answers[k], told && k == 0, () -> answer(k));
            if (told) {
                v.setEnabled(false);
                if (k != 0) v.setAlpha(k == chosen ? .75f : .45f);
                v.setContentDescription(t(q.answers[k]) + (k == 0 ? ", " + t("respuesta correcta") : k == chosen ? ", " + t("tu respuesta") : ""));
            }
            b.addView(v, a.lpm(MATCH, WRAP, 0, 0, 0, 10));
        }
        if (told) {
            LinearLayout words = a.box(true);
            message = t(chosen == 0 ? "¡Correcto!" : "No es esa.") + " " + t(Wisdom.FACTS[q.fact]);
            say(words);
            if (over) words.addView(a.text(won ? "Conoces los fundamentos: prueba superada" : t("Has acertado {0} de {1}. Vuelve a intentarlo cuando quieras.", right, Wisdom.QUESTIONS),
                    19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 14, 0, 0));
            if (won) unsaved(words);
            b.addView(words, a.lpm(MATCH, WRAP, 0, 10, 0, 18));
            if (over) {
                if (!won) b.addView(a.button("Intentarlo otra vez", true, this::start), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
                b.addView(a.button("Volver a la senda", won, this::leave), MainActivity.lp(MATCH, WRAP, 0));
            } else b.addView(a.button("Siguiente", true, () -> { at++; deal(); }), MainActivity.lp(MATCH, WRAP, 0));
        }
        return a.page(title(), this::leave, b);
    }
}
