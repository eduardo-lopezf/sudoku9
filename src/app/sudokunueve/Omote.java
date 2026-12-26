package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Drill;
import app.sudokunueve.engine.Faces;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Step;

import java.util.Arrays;

/** Las dos caras, examen final de nidan: tocar las celdas de un grupo y elegir su cara. */
final class Omote extends Exam {
    private int at, hits, errors, unit;
    private int[] plan;
    private int[] chosen = {};
    private Drill drill;
    /** Grupo que se explica: el señalado o, si no valía, el del ejercicio. Null mientras se busca. */
    private Step shown;
    private boolean right;

    Omote(MainActivity a) { super(a); }

    @Override int level() { return Grade.NIDAN; }
    @Override String title() { return "Las dos caras"; }
    @Override Game game() { return drill == null ? null : drill.game; }
    @Override boolean running() { return drill != null && shown == null; }
    @Override boolean timed() { return false; }
    @Override void reset() { drill = null; }
    @Override void place(int c, int d) { }

    private void start() {
        plan = Faces.plan(random);
        at = hits = errors = 0;
        deal();
    }

    private void deal() {
        drill = a.academy.any(plan[at]);
        unit = Faces.unit(drill.step());
        chosen = new int[0];
        shown = null;
        message = t("Busca el grupo en {0}: toca sus celdas y elige su cara.", Logic.unitName(unit));
        begin();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("表裏", "Omote (表) es la cara visible de las cosas y ura (裏), la que queda detrás. En las artes marciales japonesas se usan para hablar de lo evidente y de lo oculto de una técnica. En el sudoku, un mismo grupo de números puede verse de frente o por detrás, y conviene saber mirar las dos caras.");
        section(b, "Omote (表): grupo desnudo", "Miras las celdas. Si dos solo admiten los mismos dos números, o tres se reparten tres, esos números son suyos y se descartan en las demás.");
        section(b, "Ura (裏): grupo oculto", "Miras los números. Si dos solo caben en las mismas dos celdas, o tres en las mismas tres, los demás candidatos de esas celdas sobran.");
        section(b, "La prueba", "La app sombrea una fila, una columna o un bloque. Toca las celdas que forman el grupo y elige si es desnudo u oculto. Puedes resaltar un número con el teclado.");
        section(b, "Cómo se supera", t("Con {0} aciertos. Puedes fallar una vez; al segundo fallo, se empieza de nuevo. No hay límite de tiempo.", Faces.GOAL));
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    @Override
    void tapCell(int c) {
        if (!running()) return;
        boolean inside = false;
        for (int x : Grid.UNITS[unit]) inside |= x == c;
        if (!inside || drill.game.val[c] != 0) { a.sounds.play(Sounds.BLOCKED); return; }
        a.buzz(board);
        a.sounds.play(Sounds.CELL);
        int[] n = new int[chosen.length + 1];
        int k = 0;
        for (int x : chosen) if (x != c) n[k++] = x;
        if (k == chosen.length) n[k++] = c;
        chosen = Arrays.copyOf(n, k);
        Arrays.sort(chosen);
        fill();
    }

    /** El teclado solo resalta. */
    @Override
    void tapDigit(int d) {
        if (!running()) return;
        a.sounds.play(Sounds.CLICK);
        digit = digit == d ? 0 : d;
        fill();
    }

    private void answer(boolean hidden) {
        if (chosen.length < 2) {
            a.sounds.play(Sounds.BLOCKED);
            a.toast("Toca antes las celdas del grupo: dos o más.");
            return;
        }
        Step s = drill.group(unit, chosen);
        right = s != null && Faces.hidden(s) == hidden;
        shown = s != null ? s : drill.step();
        String face = t(Faces.hidden(shown) ? "Es ura, un grupo oculto." : "Es omote, un grupo desnudo.");
        message = (right ? face : s != null ? t("Las celdas son esas, pero es la otra cara.") + " " + face
                : t("Esas celdas no forman un grupo que sirva para descartar.") + " " + t("Mira este.") + " " + face) + " " + shown.where + " " + shown.why;
        if (right) hits++; else errors++;
        boolean won = hits == Faces.GOAL;
        a.sounds.play(won ? Sounds.PERFECT : right ? Sounds.NOTE : Sounds.ERROR);
        if (won) save(1);
        digit = 0;
        fill();
    }

    @Override
    void fill() {
        boolean on = running(), won = hits == Faces.GOAL, lost = errors > Faces.SPARE;
        board.zone = Grid.UNITS[unit];
        board.multi = on ? chosen : null;
        board.hint = shown;
        board.hintSolved = true;
        LinearLayout words = a.box(true);
        words.addView(a.text(t("Aciertos: {0} de {1}", hits, Faces.GOAL) + (errors > 0 ? " · " + t("Fallos: {0}", errors) : ""), 14, a.pal.muted, true));
        words.addView(a.bar(hits, Faces.GOAL, on), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        if (!on) words.addView(a.text(won ? "Prueba superada: ves las dos caras" : right ? "¡Bien visto!" : lost ? "Segundo fallo: toca empezar de nuevo" : "No era ese",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        say(words);
        if (won) unsaved(words);
        LinearLayout l = panel(words);
        if (on) {
            LinearLayout row = a.box(false);
            LinearLayout.LayoutParams p = MainActivity.lp(0, WRAP, 1), q = MainActivity.lp(0, WRAP, 1);
            p.rightMargin = q.leftMargin = a.dp(4);
            row.addView(face("Omote · desnudo", false), p);
            row.addView(face("Ura · oculto", true), q);
            l.addView(row, a.lpm(MATCH, WRAP, 0, 0, 0, 4));
            keys(l, 150);
            return;
        }
        // Salen donde estaba el teclado: al principio no responden, por si se tocaba otra vez.
        long wait = SystemClock.uptimeMillis() + 600;
        if (!won) l.addView(a.button(lost ? "Empezar de nuevo" : "Siguiente", true, () -> {
            if (SystemClock.uptimeMillis() < wait) return;
            if (lost) start();
            else { at++; deal(); }
        }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        l.addView(a.button("Volver a la senda", won, () -> { if (SystemClock.uptimeMillis() > wait) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
    }

    private TextView face(String name, boolean hidden) {
        TextView b = a.button(name, true, () -> answer(hidden));
        b.setAlpha(chosen.length < 2 ? .4f : 1);
        b.setPadding(a.dp(4), 0, a.dp(4), 0);
        return b;
    }
}
