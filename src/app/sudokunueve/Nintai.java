package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Wall;

/** El muro, examen final de yondan: encontrar el número que se puede deducir cuando ya no hay jugadas sencillas. */
final class Nintai extends Exam {
    /** Muros seguidos superados, para poder dejarlo y volver otro día. */
    private static final String RUN = "wallrun";
    private static final int PLAYING = 0, RIGHT = 1, WRONG = 2;

    private Wall wall;
    private Game game;
    /** Momento en que acaba la pausa tras un fallo. Sigue contando aunque se salga del examen. */
    private static long until;
    private int state, run;
    private boolean pencil;
    private TextView again;

    Nintai(MainActivity a) {
        super(a);
        run = real() ? a.store.num(RUN) : 0;
    }

    @Override int level() { return Grade.YONDAN; }
    @Override String title() { return "El muro"; }
    @Override Game game() { return game; }
    @Override boolean running() { return game != null && state == PLAYING; }
    @Override boolean timed() { return false; }
    @Override void reset() { game = null; }

    private int left() { return (int) Math.max(0, (until - SystemClock.elapsedRealtime() + 999) / 1000); }

    private boolean passed() { return run >= Wall.GOAL; }

    private void run(int n) {
        run = n;
        // Al superarlo se vuelve a empezar de cero, por si se quiere repetir.
        if (real()) a.store.num(RUN, n >= Wall.GOAL ? 0 : n);
    }

    private void deal() {
        if (left() > 0) return;
        if (passed()) run = 0;
        do wall = Wall.find(a.store.newGame(Wall.LEVEL).puzzle); while (wall == null);
        game = new Game(wall.val.clone(), Wall.LEVEL, "");
        // Escribir a mano todos los candidatos no es el reto.
        System.arraycopy(Grid.candidates(wall.val), 0, game.manual, 0, 81);
        state = PLAYING;
        pencil = false;
        message = t("Encuentra un número que se pueda deducir. Solo tienes un intento.");
        begin();
    }

    @Override
    View intro() {
        LinearLayout b = meaning("忍耐", "Nintai (忍耐) es la perseverancia. Su primer carácter, 忍, es también el de «ninja»: une una hoja (刃) y un corazón (心), y suele explicarse como mantener el corazón sereno bajo el filo. No es quedarse quieto, sino resistir el impulso hasta ver el camino. En el sudoku, es no adivinar cuando te atascas.");
        section(b, "La prueba", t("Verás un sudoku {0} detenido en un muro: ya no queda ninguna jugada sencilla. Con tiempo y técnica, siempre hay un número que se puede deducir. Encuéntralo y escríbelo.", Logic.levelName(Wall.LEVEL)));
        section(b, "Cómo se supera", t("Supera {0} muros seguidos. Solo tienes un intento en cada uno, y si fallas vuelves a empezar la cuenta después de {1} segundos de pausa. No hay límite de tiempo y tu avance se guarda.", Wall.GOAL, Wall.BREATH));
        section(b, "Un consejo", "Las notas ya están puestas. Quita con «Escribir notas» las que vayas descartando hasta que una celda, o un número en su fila, columna o bloque, se quede con una sola opción.");
        if (run > 0 && !passed()) b.addView(a.text(t("Llevas {0} de {1} muros seguidos", run, Wall.GOAL), 16, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 12));
        again = a.button("Empezar", true, this::deal);
        b.addView(again, MainActivity.lp(MATCH, WRAP, 0));
        showWait();
        return a.page(title(), this::leave, b);
    }

    private void showWait() {
        if (again == null) return;
        again.setText(left() > 0 ? t("Respira: {0} s", left()) : t(game == null ? "Empezar" : state == WRONG ? "Intentarlo otra vez" : "Siguiente muro"));
        again.setAlpha(left() > 0 ? .55f : 1);
    }

    @Override
    void tick() {
        if (!running()) showWait();
    }

    @Override
    void place(int c, int d) {
        if (pencil) {
            game.toggleNote(c, d);
            a.sounds.play(Sounds.PENCIL);
            return;
        }
        boolean ok = game.solution[c] == d;
        state = ok ? RIGHT : WRONG;
        cell = -1;
        run(ok ? run + 1 : 0);
        if (!ok) until = SystemClock.elapsedRealtime() + Wall.BREATH * 1000L;
        // La explicación necesita los candidatos que quedaban en ese paso.
        System.arraycopy(wall.cand, 0, game.manual, 0, 81);
        a.sounds.play(!ok ? Sounds.ERROR : passed() ? Sounds.PERFECT : Sounds.DIGIT);
        message = (ok ? t("El {0} va en {1}.", d, Logic.cellName(c)) : t("En {0} no va el {1}.", Logic.cellName(c), d)) + " "
                + t("Una forma de abrir el muro es «{0}».", t(wall.key.name)) + " " + wall.key.where + " " + wall.key.why;
        if (passed()) save(1);
    }

    @Override
    void fill() {
        boolean on = running();
        if (!on) digit = 0;
        board.hint = on ? null : wall.key;
        board.hintSolved = true;
        LinearLayout words = a.box(true);
        words.addView(a.text(t("Muros seguidos: {0} de {1}", run, Wall.GOAL), 14, a.pal.muted, true));
        words.addView(a.bar(run, Wall.GOAL, on), a.lpm(MATCH, WRAP, 0, 5, 0, 10));
        if (!on) words.addView(a.text(passed() ? "Prueba superada: has sabido esperar" : state == RIGHT ? "Has abierto el muro" : "El muro sigue en pie",
                19, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 6));
        say(words);
        if (!on && passed()) unsaved(words);
        LinearLayout l = panel(words);
        if (on) {
            l.addView(a.button(pencil ? "Escribir números" : "Escribir notas", pencil, () -> {
                pencil = !pencil;
                a.sounds.play(Sounds.PENCIL);
                fill();
            }), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
            keys(l);
            return;
        }
        again = null;
        // Salen donde estaba el teclado: al principio no responden, por si se tocaba un número.
        long ready = SystemClock.uptimeMillis() + 600;
        if (!passed()) {
            again = a.button("", true, () -> { if (SystemClock.uptimeMillis() > ready) deal(); });
            l.addView(again, a.lpm(MATCH, WRAP, 0, 0, 0, 8));
            showWait();
        }
        l.addView(a.button("Volver a la senda", passed(), () -> { if (SystemClock.uptimeMillis() > ready) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
    }
}
