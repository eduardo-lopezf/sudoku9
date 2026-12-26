package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Guard;
import app.sudokunueve.engine.Logic;

import java.util.List;

/** La guardia, examen final de shodan: escribir todas las notas de una zona, sin que falte ni sobre ninguna. */
final class Kamae extends Exam {
    private static final int GOAL = Guard.EMPTY.length, SHOWN = 4;

    private Game game;
    private int unit, hits, errors, fault;
    private boolean checked, right;

    Kamae(MainActivity a) { super(a); }

    @Override int level() { return Grade.SHODAN; }
    @Override String title() { return "La guardia"; }
    @Override Game game() { return game; }
    @Override boolean running() { return game != null && !checked; }
    @Override boolean timed() { return false; }
    @Override void reset() { game = null; }

    private void start() {
        hits = errors = 0;
        deal();
    }

    private void deal() {
        int[] p;
        do {
            p = a.store.newGame(Guard.LEVEL).puzzle;
            unit = Guard.unit(p, Guard.EMPTY[hits], random);
        } while (unit < 0);
        game = new Game(p, Guard.LEVEL, "");
        checked = false;
        fault = -1;
        message = t("Escribe todas las notas posibles en {0}.", Logic.unitName(unit));
        begin();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("構え", "Kamae (構え) es la guardia: la postura desde la que empieza todo. No es solo colocar el cuerpo, también es preparar la mente antes de moverse. En el sudoku, la guardia son las notas: si están completas y bien puestas, la siguiente jugada se ve sola.");
        section(b, "La prueba", "La app sombrea una fila, una columna o un bloque. Escribe en cada celda vacía todos los números que no estén ya en su fila, su columna ni su bloque. No descartes nada más, aunque veas cómo hacerlo.");
        section(b, "Cómo se escribe", "Toca una celda y después sus números. O elige primero un número y toca todas las celdas donde cabe. Si te equivocas, repite el toque para quitar la nota.");
        section(b, "Cómo se supera", t("Completa {0} zonas, cada una con más celdas vacías que la anterior. Pulsa «Comprobar» cuando estés seguro: puedes fallar una vez y, al segundo fallo, se empieza de nuevo. No hay límite de tiempo.", GOAL));
        b.addView(a.button("Empezar", true, this::start), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    @Override
    void tapCell(int c) {
        if (!running()) return;
        if (!inside(c)) { a.sounds.play(Sounds.BLOCKED); return; }
        super.tapCell(c);
    }

    private boolean inside(int c) {
        for (int x : Grid.UNITS[unit]) if (x == c) return game.val[c] == 0;
        return false;
    }

    @Override
    void place(int c, int d) {
        game.toggleNote(c, d);
        a.sounds.play(Sounds.PENCIL);
    }

    private void check() {
        for (int c : Grid.UNITS[unit]) if (game.val[c] == 0 && game.manual[c] == 0) {
            a.sounds.play(Sounds.BLOCKED);
            a.toast("Aún hay celdas sin notas.");
            return;
        }
        List<Integer> wrong = Guard.wrong(game.val, game.manual, unit);
        int[] cand = Grid.candidates(game.val);
        checked = true;
        right = wrong.isEmpty();
        cell = -1;
        digit = 0;
        if (right) {
            hits++;
            message = t("No falta ni sobra ninguna nota.");
        } else {
            errors++;
            fault = wrong.get(0);
            message = faults(wrong, cand) + " " + t("En el tablero ya están corregidas.");
            for (int c : wrong) game.manual[c] = cand[c];
        }
        boolean won = hits == GOAL;
        a.sounds.play(won ? Sounds.PERFECT : right ? Sounds.NOTE : Sounds.ERROR);
        if (won) save(1);
        fill();
    }

    /** Las primeras notas que faltan o sobran, y cuántas más hay. */
    private String faults(List<Integer> wrong, int[] cand) {
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (int c : wrong) for (int d = 1; d <= 9; d++) {
            int bit = Grid.bit(d);
            if (((cand[c] ^ game.manual[c]) & bit) == 0 || n++ >= SHOWN) continue;
            sb.append(sb.length() > 0 ? " " : "").append(t((cand[c] & bit) != 0 ? "En {0} falta el {1}." : "En {0} sobra el {1}.", Logic.cellName(c), d));
        }
        if (n > SHOWN) sb.append(" ").append(t("Y hay más: {0}.", n - SHOWN));
        return sb.toString();
    }

    @Override
    void fill() {
        boolean on = running(), won = hits == GOAL, lost = errors > Guard.SPARE;
        board.zone = Grid.UNITS[unit];
        // En rojo delataría las notas que sobran.
        board.plainNotes = true;
        board.errorCell = fault;
        LinearLayout words = a.box(true);
        words.addView(a.text(t("Zonas: {0} de {1}", hits, GOAL) + (errors > 0 ? " · " + t("Fallos: {0}", errors) : ""), 14, a.pal.muted, true));
        words.addView(a.bar(hits, GOAL, on), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        if (!on) words.addView(a.text(won ? "Prueba superada: estás en guardia" : right ? "Guardia perfecta" : lost ? "Segundo fallo: toca empezar de nuevo" : "Una guardia con huecos",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        say(words);
        if (won) unsaved(words);
        LinearLayout l = panel(words);
        if (on) {
            l.addView(a.button("Comprobar", true, this::check), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
            keys(l);
            a.paintKeys(game, digit, true);
            return;
        }
        // Salen donde estaba el teclado: al principio no responden, por si se tocaba otra vez.
        long wait = SystemClock.uptimeMillis() + 600;
        if (!won) l.addView(a.button(lost ? "Empezar de nuevo" : "Siguiente", true, () -> {
            if (SystemClock.uptimeMillis() < wait) return;
            if (lost) start(); else deal();
        }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        l.addView(a.button("Volver a la senda", won, () -> { if (SystemClock.uptimeMillis() > wait) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
    }
}
