package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.sudokunueve.engine.Element;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Stages;

import java.util.Random;

/** Examen final de un grado: primero explica qué simboliza y después se juega. */
abstract class Exam {
    /** Progreso guardado, lo que hace falta y cómo se llama cada examen, en el orden de {@link Grade#trial}. */
    static final String[] KEY = {"origins", "guard", "faces", "shuhari", "wall", "sakki", "teach", "elements", "zanshin"};
    static final int[] GOAL = {1, 1, 1, Stages.COUNT, 1, 1, 1, Element.COUNT, 1};
    static final String[] NAME = {"Los fundamentos: conocer el sudoku", "La guardia: prepararse antes de actuar", "Las dos caras: desnudo y oculto", "Shuhari: las tres etapas", "El muro: la paciencia de esperar", "Reto sakki: el ataque silencioso", "El alumno: corregir también es enseñar", "Los cinco elementos", "Después del final: la atención que permanece"},
            NOUN = {"los fundamentos", "la guardia", "las dos caras", "el shuhari", "el muro", "el reto sakki", "la prueba del alumno", "los cinco elementos", "la prueba de zanshin"};
    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    final MainActivity a;
    final Random random = new Random();
    /** Si el último intento se anuló al salir de la app. */
    boolean stopped;
    int cell = -1, digit;
    String message;
    BoardView board;
    FrameLayout panel;

    Exam(MainActivity a) { this.a = a; }

    static Exam of(MainActivity a, int level) {
        return level == Grade.KYU ? new Origins(a) : level == Grade.SHODAN ? new Kamae(a) : level == Grade.NIDAN ? new Omote(a) : level == Grade.SANDAN ? new Shuhari(a) : level == Grade.YONDAN ? new Nintai(a) : level == Grade.GODAN ? new Duel(a) : level == Grade.GODAN + 1 ? new Zanshin(a) : level == Grade.JUDAN ? new Master(a) : new Elements(a);
    }

    static boolean passed(Store s, int level) {
        int i = Grade.trial(level);
        return s.num(KEY[i]) >= GOAL[i];
    }

    /** Si toca hacerlo ya. Solo puede ser false en el modo de prueba. */
    boolean real() {
        int l = level();
        return a.store.earned(l) || a.store.earned(l - 1) && a.store.ready(l);
    }

    /** Guarda el avance y da el grado si toca. En el modo de prueba, un examen adelantado no cuenta. */
    void save(int value) {
        String k = KEY[Grade.trial(level())];
        if (!real() || a.store.num(k) >= value) return;
        a.store.num(k, value);
        a.award();
    }

    void unsaved(LinearLayout words) {
        if (!real()) words.addView(a.text("Modo de prueba: no cuenta para el grado.", 14, a.pal.muted, true), a.lpm(MATCH, WRAP, 0, 8, 0, 0));
    }

    /** Grado del examen. */
    abstract int level();
    abstract String title();
    abstract View intro();
    /** El tablero que se está usando, o null mientras se lee la explicación. */
    abstract Game game();
    abstract boolean running();
    /** Vuelve a la explicación. */
    abstract void reset();
    /** Rehace el tablero y el panel. */
    abstract void fill();
    abstract void place(int c, int d);

    /** Si no puede esperar a que el jugador vuelva a la app. */
    boolean timed() { return true; }

    void tick() { }

    void leave() {
        reset();
        a.openTrail();
    }

    void pause() {
        if (!running() || !timed()) return;
        reset();
        stopped = true;
        a.show(MainActivity.EXAM);
    }

    /** Muestra el tablero de un intento nuevo. */
    void begin() {
        game().practice = true;
        stopped = false;
        cell = -1;
        digit = 0;
        a.sounds.play(Sounds.NEW_GAME);
        a.show(MainActivity.EXAM);
    }

    View view() {
        if (game() == null) return intro();
        board = new BoardView(a);
        board.game = game();
        board.pal = a.pal;
        board.showSame = a.store.on(Store.SAME);
        board.showPeers = a.store.on(Store.PEERS);
        board.onCell = this::tapCell;
        panel = new FrameLayout(a);
        View v = a.layout(title(), this::leave, board, panel);
        fill();
        return v;
    }

    // ---- Explicación ----

    /** Cabecera de la explicación: el aviso de intento anulado, los kanji y qué simboliza. */
    LinearLayout meaning(String kanji, String symbol) {
        LinearLayout b = a.box(true);
        if (stopped) b.addView(a.text("El reto se ha interrumpido al salir. Puedes empezar otro.", 16, a.pal.accent, true), a.lpm(MATCH, WRAP, 0, 0, 0, 16));
        TextView k = a.text(kanji, 64, a.pal.accent, false);
        k.setGravity(Gravity.CENTER);
        k.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        b.addView(k, a.lpm(MATCH, WRAP, 0, 0, 0, 10));
        section(b, "Qué simboliza", symbol);
        return b;
    }

    void section(LinearLayout b, String title, String body) {
        b.addView(a.text(title, 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        TextView t = a.text(body, 17, a.pal.text, false);
        t.setLineSpacing(0, 1.15f);
        b.addView(t, a.lpm(MATCH, WRAP, 0, 0, 0, 16));
    }

    // ---- Tablero ----

    void tapCell(int c) {
        if (!running()) return;
        a.buzz(board);
        a.sounds.play(Sounds.CELL);
        if (game().val[c] == 0) {
            if (digit != 0) place(c, digit);
            else cell = cell == c ? -1 : c;
        }
        fill();
    }

    /** Con una celda elegida escribe el número; sin ella, lo deja fijado para llenar casillas. */
    void tapDigit(int d) {
        if (!running()) return;
        a.sounds.play(Sounds.CLICK);
        if (cell >= 0) place(cell, d);
        else digit = digit == d ? 0 : d;
        fill();
    }

    private void hold(int d) {
        if (!running()) return;
        a.sounds.play(Sounds.HOLD);
        cell = -1;
        digit = d;
        fill();
    }

    /** Textos arriba, con desplazamiento si no caben, y debajo los controles que se añadan. */
    LinearLayout panel(LinearLayout words) {
        board.selected = cell;
        board.activeDigit = digit;
        board.invalidate();
        LinearLayout l = a.box(true);
        l.setPadding(a.dp(10), 0, a.dp(10), 0);
        ScrollView sv = new ScrollView(a);
        sv.addView(words);
        LinearLayout.LayoutParams p = a.lpm(MATCH, 0, 6, 0, 6, 6);
        p.weight = 1;
        l.addView(sv, p);
        panel.removeAllViews();
        panel.addView(l, new FrameLayout.LayoutParams(MATCH, MATCH));
        return l;
    }

    void say(LinearLayout words) {
        TextView m = a.text(message, 16, a.pal.text, false);
        m.setLineSpacing(0, 1.1f);
        m.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        words.addView(m, MainActivity.lp(MATCH, WRAP, 0));
    }

    void keys(LinearLayout l) { keys(l, 190); }

    /** Teclado con esa altura como mucho, para dejar sitio a los textos largos. */
    void keys(LinearLayout l, int tall) {
        int cols = a.landscape() || a.compact() ? 5 : 3, h = a.getResources().getConfiguration().screenHeightDp;
        l.addView(a.keypad(cols, this::tapDigit, this::hold), a.lpm(MATCH, a.dp(cols > 3 ? 100 : Math.min(tall, h < 760 ? 144 : 190)), -4, 0, -4, 0));
        a.paintKeys(game(), digit, false);
    }
}
