package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Drill;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Lesson;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Stages;
import app.sudokunueve.engine.Step;

/** Shuhari, examen final de sandan: tres etapas con cada vez menos ayuda. El avance de cada etapa se guarda. */
final class Shuhari extends Exam {
    private static final String[] NAMES = {"Shu (守): seguir la forma", "Ha (破): romper la forma", "Ri (離): dejar la forma"};

    private int stage, at, errors;
    private int[] plan, allowed;
    private Drill drill;
    /** Paso que se explica: el encontrado o, si se pierde la etapa, el del ejercicio. Null mientras se busca. */
    private Step shown;
    private boolean lost;
    /** Lo que se pide, a la vista también después de un fallo. */
    private String task;

    Shuhari(MainActivity a) {
        super(a);
        // Si ya está superado, se puede repetir desde el principio.
        stage = real() ? a.store.num(KEY[level() - Grade.FIRST_EXAM]) % Stages.COUNT : 0;
    }

    @Override int level() { return Grade.SANDAN; }
    @Override String title() { return "Shuhari"; }
    @Override Game game() { return drill == null ? null : drill.game; }
    @Override boolean running() { return drill != null && shown == null; }
    @Override boolean timed() { return false; }
    @Override void reset() { drill = null; }
    @Override void place(int c, int d) { }

    private void start() {
        plan = Stages.plan(stage, random);
        at = errors = 0;
        deal();
    }

    private void deal() {
        drill = a.academy.any(plan[at]);
        allowed = Stages.allowed(stage, plan[at], random);
        shown = null;
        lost = false;
        message = "";
        task = stage == Stages.SHU ? t("Busca un caso de «{0}» y descarta un candidato.", t(Lesson.ALL[plan[at]].name))
                : stage == Stages.HA ? t("Funciona al menos una: {0}.", names())
                : t("Descarta cualquier candidato que puedas justificar con una técnica.");
        begin();
    }

    private String names() {
        StringBuilder sb = new StringBuilder();
        for (int i : allowed) sb.append(sb.length() > 0 ? ", " : "").append(t(Lesson.ALL[i].name));
        return sb.toString();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("守破離", "Shuhari (守破離) describe las tres etapas del aprendizaje en las artes tradicionales japonesas. Primero sigues la forma tal como te la enseñan (守, shu). Después la rompes para adaptarla (破, ha). Al final la dejas atrás, porque ya es tuya (離, ri). En el sudoku, es pasar de repetir una técnica a verla sin que nadie te la nombre.");
        section(b, "La prueba", t("Son tres etapas de {0} ejercicios. En todos hay que descartar un candidato, cada vez con menos ayuda.", Stages.EACH));
        section(b, NAMES[0], "La app te dice qué técnica usar.");
        section(b, NAMES[1], "Te da tres técnicas y tú descubres cuál funciona.");
        section(b, NAMES[2], "No te dice nada: vale cualquier descarte que se pueda justificar.");
        section(b, "Cómo se supera", "Puedes fallar una vez en cada etapa. Al segundo fallo la repites, sin perder las anteriores. No hay límite de tiempo.");
        if (stage > 0) b.addView(a.text(t("Te toca la etapa {0} de {1}", stage + 1, Stages.COUNT), 16, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 12));
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    /** Aquí elegir no es responder: hay que confirmarlo con el botón. */
    @Override
    void tapCell(int c) {
        if (!running()) return;
        a.buzz(board);
        a.sounds.play(Sounds.CELL);
        cell = cell == c ? -1 : c;
        fill();
    }

    @Override
    void tapDigit(int d) {
        if (!running()) return;
        a.sounds.play(Sounds.CLICK);
        digit = digit == d ? 0 : d;
        fill();
    }

    private void check() {
        String where = Logic.cellName(cell);
        if (!drill.candidate(cell, digit)) {
            a.sounds.play(Sounds.BLOCKED);
            message = t("El {0} no es candidato en {1}.", digit, where);
            fill();
            return;
        }
        Step s = Stages.answer(drill, allowed, cell, digit);
        if (s != null) {
            shown = s;
            message = t("Es «{0}».", t(s.name)) + " " + s.why;
            boolean end = at + 1 == Stages.EACH;
            a.sounds.play(end ? Sounds.PERFECT : Sounds.NOTE);
            if (end) save(stage + 1);
        } else {
            String no = t(drill.game.solution[cell] == digit ? "El {0} en {1} no se puede descartar: es el que va ahí."
                    : stage == Stages.RI ? "Ninguna técnica de las lecciones descarta el {0} en {1}." : "El {0} en {1} no se descarta así.", digit, where);
            if (++errors > Stages.SPARE) {
                lost = true;
                shown = drill.step();
                message = no + " " + t("Aquí funcionaba «{0}».", t(shown.name)) + " " + shown.where + " " + shown.why;
                a.sounds.play(Sounds.ERROR);
            } else {
                message = no + " " + t("Si fallas otra vez, repites la etapa.");
                a.sounds.play(Sounds.BLOCKED);
            }
        }
        if (shown != null) { cell = -1; digit = 0; }
        fill();
    }

    @Override
    void fill() {
        boolean on = running(), end = !on && !lost && at + 1 == Stages.EACH, won = end && stage + 1 == Stages.COUNT;
        board.hint = shown;
        board.hintSolved = true;
        LinearLayout words = a.box(true);
        words.addView(a.text(t(NAMES[stage]) + " · " + t("{0} de {1}", at + 1, Stages.EACH), 14, a.pal.muted, true));
        words.addView(a.bar(at + (on || lost ? 0 : 1), Stages.EACH, on), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        if (!on) words.addView(a.text(won ? "Prueba superada: la forma ya es tuya" : end ? "Etapa superada" : lost ? "Repite esta etapa" : "¡Bien visto!",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        if (on) {
            TextView what = a.text(task, 16, a.pal.text, true);
            what.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            words.addView(what, a.lpm(MATCH, WRAP, 0, 0, 0, 2));
        }
        if (!message.isEmpty()) say(words);
        if (won) unsaved(words);
        LinearLayout l = panel(words);
        // Una celda con número resalta el suyo; si no, se resalta el elegido en el teclado.
        if (cell >= 0 && drill.game.val[cell] != 0) board.activeDigit = 0;
        if (on) {
            boolean ready = cell >= 0 && digit != 0 && drill.game.val[cell] == 0;
            TextView go = a.button(ready ? t("Descartar {0} en {1}", digit, Logic.cellName(cell)) : t("Descartar"), true, this::check);
            go.setEnabled(ready);
            go.setAlpha(ready ? 1 : .4f);
            l.addView(go, a.lpm(MATCH, WRAP, 0, 0, 0, 4));
            keys(l, 150);
            return;
        }
        // Salen donde estaba el teclado: al principio no responden, por si se tocaba otra vez.
        long wait = SystemClock.uptimeMillis() + 600;
        if (!won) l.addView(a.button(lost ? "Repetir la etapa" : end ? "Siguiente etapa" : "Siguiente", true, () -> {
            if (SystemClock.uptimeMillis() < wait) return;
            if (lost) { start(); return; }
            if (at + 1 < Stages.EACH) { at++; deal(); return; }
            stage++;
            start();
        }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        l.addView(a.button("Volver a la senda", won, () -> { if (SystemClock.uptimeMillis() > wait) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
    }
}
