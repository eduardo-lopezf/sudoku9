package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Calm;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Logic;

import java.util.Collection;
import java.util.TreeSet;

/** Después del final, examen final de Rokudan: terminar un sudoku y seguir atento por si algo cambia un momento. */
final class Zanshin extends Exam {
    private Calm calm;
    private int hits, errors;
    private final TreeSet<Integer> marked = new TreeSet<>();
    private TextView clock;

    Zanshin(MainActivity a) { super(a); }

    @Override int level() { return Grade.GODAN + 1; }
    @Override String title() { return "Después del final"; }
    @Override Game game() { return calm == null ? null : calm.game; }
    @Override boolean running() { return calm != null && calm.state < Calm.RIGHT; }
    /** Fuera de la app la calma se detiene, así que puede esperar. */
    @Override boolean timed() { return false; }
    @Override void reset() { calm = null; }

    private void start() {
        hits = errors = 0;
        deal();
    }

    private void deal() {
        calm = new Calm(a.store.sample(Calm.LEVEL), a.reader(), random);
        marked.clear();
        message = t("Pon los últimos {0} números.", Calm.EMPTY);
        begin();
    }

    @Override
    void leave() {
        if (running() && hits > 0) {
            Calm c = calm;
            a.confirm("¿Abandonar el reto?", "Se perderán los tableros que llevas superados.", "Abandonar", () -> { if (calm == c) super.leave(); });
        } else super.leave();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("残心", "Zanshin (残心) une «permanecer» y «corazón». Es la atención que sigue despierta cuando la acción ya ha terminado: el arquero mantiene la postura después de soltar la flecha. En el sudoku, es no bajar la guardia al poner el último número.");
        // Con un lector de pantalla los cambios se quedan, porque no se puede ver el momento en que ocurren.
        boolean stay = a.reader();
        section(b, "La prueba", t(stay ? "Pon los últimos {0} números de un sudoku {1}. Cuando el tablero esté completo, empieza un momento de calma de {2} segundos. En silencio pueden cambiar uno o dos números, de cualquier celda. O ninguno."
                : "Pon los últimos {0} números de un sudoku {1}. Cuando el tablero esté completo, empieza un momento de calma de {2} segundos. En silencio, uno o dos números de cualquier celda pueden cambiar durante {3} segundos y volver a ser los de antes. O ninguno.",
                Calm.EMPTY, Logic.levelName(Calm.LEVEL), Calm.WATCH, Calm.HOLD));
        section(b, "Cómo se responde", !stay ? "Al terminar la calma, toca las celdas donde has visto un cambio y pulsa «Comprobar», o responde «Todo sigue en calma». Para entonces no queda ningún rastro: solo lo sabe quien no ha dejado de mirar. Responde sin prisa." : "Al terminar la calma, toca los números que han cambiado y pulsa «Comprobar», o responde «Todo sigue en calma». No hace falta recordar el tablero: un número cambiado se repite en su fila, en su columna y en su bloque. Tómate el tiempo que necesites.");
        section(b, "Cómo se supera", t("Acierta en {0} tableros. Puedes fallar una vez; al segundo fallo se empieza de nuevo.", Calm.GOAL));
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    @Override
    void tapCell(int c) {
        if (!running() || calm.state == Calm.WAIT) return;
        if (calm.state == Calm.FILL) { super.tapCell(c); return; }
        a.buzz(board);
        a.sounds.play(Sounds.CELL);
        if (!marked.remove(c)) marked.add(c);
        fill();
    }

    @Override
    void place(int c, int d) {
        if (calm.state != Calm.FILL) return;
        boolean ok = calm.place(c, d);
        a.sounds.play(ok ? Sounds.DIGIT : Sounds.BLOCKED);
        if (ok) cell = -1;
        message = calm.state == Calm.WAIT ? t("El sudoku está completo. Mantén la atención.") : ok ? t("Bien. Sigue.") : t("Ahí no va el {0}. Busca otra celda.", d);
    }

    @Override
    void tick() {
        if (calm == null || calm.state != Calm.WAIT) return;
        // Sin sonido ni aviso.
        if (calm.tick() && calm.state == Calm.WAIT) board.invalidate();
        if (calm.state == Calm.WAIT) { clock.setText(status()); return; }
        message = t(calm.stay ? "¿Ha cambiado algo? Toca los números que ya no son los correctos." : "¿Ha cambiado algo? Toca las celdas donde has visto un cambio.");
        a.sounds.play(Sounds.HINT);
        fill();
    }

    private String status() {
        return calm.state == Calm.FILL ? t("Faltan {0} números", calm.game.count(0)) : calm.state == Calm.WAIT ? t("Calma: {0} s", calm.left) : t("Celdas tocadas: {0}", marked.size());
    }

    private void check() {
        if (calm == null || calm.state != Calm.ASK) return;
        calm.answer(marked);
        boolean right = calm.state == Calm.RIGHT;
        if (right) hits++; else errors++;
        StringBuilder sb = new StringBuilder();
        for (int c : calm.changed.keySet()) sb.append(sb.length() > 0 ? " " : "").append(t(calm.stay ? "En {0} había un {1} y ahora hay un {2}." : "En {0}, el {1} ha sido un {2} por un momento.",
                Logic.cellName(c), calm.game.solution[c], calm.changed.get(c)));
        message = sb.length() > 0 ? sb.toString() : t("No había cambiado ningún número.");
        boolean won = hits == Calm.GOAL;
        a.sounds.play(won ? Sounds.PERFECT : right ? Sounds.NOTE : Sounds.ERROR);
        if (won) save(1);
        fill();
    }

    @Override
    void fill() {
        boolean on = running(), right = calm.state == Calm.RIGHT, won = hits == Calm.GOAL, lost = errors > Calm.SPARE;
        if (calm.state != Calm.FILL) {
            cell = -1;
            digit = 0;
        }
        // Resaltar los iguales delataría los repetidos.
        board.showSame = calm.state == Calm.FILL && a.store.on(Store.SAME);
        board.showErrors = !on;
        board.multi = calm.state < Calm.ASK ? null : cells(on ? marked : calm.changed.keySet());
        LinearLayout words = a.box(true);
        words.addView(a.text(t("Tableros: {0} de {1}", hits, Calm.GOAL) + (errors > 0 ? " · " + t("Fallos: {0}", errors) : ""), 14, a.pal.muted, true));
        words.addView(a.bar(hits, Calm.GOAL, on), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        clock = a.text(on ? status() : won ? "Prueba superada: tu atención permanece" : right ? "Tu atención sigue ahí" : lost ? "Segundo fallo: toca empezar de nuevo" : "La atención se ha ido un momento",
                on ? 16 : 19, on ? a.pal.muted : a.pal.accent, true);
        words.addView(clock, a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        say(words);
        if (won) unsaved(words);
        LinearLayout l = panel(words);
        if (calm.state == Calm.FILL) { keys(l); return; }
        if (calm.state == Calm.WAIT) return;
        // Salen donde se estaba tocando: al principio no responden.
        long wait = SystemClock.uptimeMillis() + (on ? 0 : 600);
        if (on) {
            l.addView(a.button(marked.isEmpty() ? "Todo sigue en calma" : "Comprobar", true, this::check), MainActivity.lp(MATCH, WRAP, 0));
            return;
        }
        if (!won) l.addView(a.button(lost ? "Empezar de nuevo" : "Siguiente", true, () -> {
            if (SystemClock.uptimeMillis() < wait) return;
            if (lost) start(); else deal();
        }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        l.addView(a.button("Volver a la senda", won, () -> { if (SystemClock.uptimeMillis() > wait) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
    }

    private static int[] cells(Collection<Integer> s) {
        int[] r = new int[s.size()];
        int n = 0;
        for (int c : s) r[n++] = c;
        return r;
    }
}
