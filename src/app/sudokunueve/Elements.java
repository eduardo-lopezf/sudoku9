package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Element;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Logic;

/** Los cinco elementos, examen final de jūgodan: cinco pruebas cortas que se superan en orden. */
final class Elements extends Exam {
    private static final String[] KANJI = {"地", "水", "火", "風", "空"},
            NAMES = {"Tierra: firmeza", "Agua: adaptación", "Fuego: decisión", "Viento: ligereza", "Vacío: percepción"},
            SYMBOL = {
            "La tierra (地, chi) es lo sólido y estable. Simboliza la firmeza: mantenerse en el sitio y responder de cada decisión. En el sudoku, es no escribir un número hasta estar seguro.",
            "El agua (水, sui) toma la forma de lo que encuentra y sigue su camino. Simboliza la adaptación: cambiar de plan sin perder la calma. En el sudoku, es reconocer el mismo problema aunque cambie de forma.",
            "El fuego (火, ka) es energía que avanza. Simboliza la decisión: actuar sin dudar cuando el camino está claro. En el sudoku, es ver la jugada y hacerla.",
            "El viento (風, fū) se mueve con libertad. Simboliza la ligereza: avanzar sin cargar con lo que no hace falta. En el sudoku, es encontrar el camino sin apoyarte en notas.",
            "El vacío (空, kū) es lo que no se ve y contiene todo lo demás. Simboliza la percepción: captar más de lo que muestran los ojos. En el sudoku, es llevar el tablero en la mente."},
            WON = {
            "No has dado ni un paso en falso.",
            "Has seguido la corriente sin perder el rumbo.",
            "Has actuado sin dudar.",
            "Has recorrido todo el tablero sin una sola nota.",
            "Has visto lo que ya no estaba a la vista."},
            CHANGES = {"El tablero ha girado a la derecha.", "El tablero ha girado a la izquierda.", "El tablero se ha reflejado de lado a lado.",
            "El tablero se ha reflejado de arriba abajo.", "Los bloques se han corrido a la derecha.", "Los bloques se han corrido hacia abajo.",
            "Cada número se ha transformado en otro."};

    /** Prueba abierta, o -1 en la lista de las cinco. */
    private int kind = -1;
    private Element element;
    private boolean slow, pencil;
    private TextView clock;

    Elements(MainActivity a) { super(a); }

    private int done() { return Math.min(Element.COUNT, a.store.num(KEY[level() - Grade.FIRST_EXAM])); }

    @Override int level() { return Grade.GODAN + 2; }
    @Override String title() { return kind < 0 ? NAME[level() - Grade.FIRST_EXAM] : NAMES[kind]; }
    @Override Game game() { return element == null ? null : element.game; }
    @Override boolean running() { return element != null && element.state == Element.RUNNING; }
    /** El agua es larga y no tiene límite de tiempo: puede esperar a que el jugador vuelva. */
    @Override boolean timed() { return Element.timed(kind) && kind != Element.WATER; }
    @Override void reset() { element = null; }

    /** Del tablero a su explicación, de ahí a la lista y de la lista a la senda. */
    @Override
    void leave() {
        if (running() && element.placed > 0) {
            Element e = element;
            a.confirm("¿Abandonar el reto?", "Se perderá lo que llevas de este tablero.", "Abandonar", () -> { if (element == e) close(); });
        } else close();
    }

    private void close() {
        stopped = false;
        if (element != null) element = null;
        else if (kind >= 0) kind = -1;
        else { a.openTrail(); return; }
        a.show(MainActivity.EXAM);
    }

    private void open(int k) {
        kind = k;
        element = null;
        stopped = false;
        a.show(MainActivity.EXAM);
    }

    private void start(boolean slow) {
        this.slow = slow;
        pencil = false;
        element = new Element(kind, a.store.newGame(Element.level(kind)), slow, random);
        message = t(kind == Element.EARTH ? "Coloca cada número solo cuando estés seguro."
                : kind == Element.WATER ? "Resuelve el sudoku mientras cambia de forma."
                : kind == Element.FIRE ? "Pon un número tras otro para que el fuego no se apague."
                : kind == Element.WIND ? "Resuelve el tablero entero sin notas."
                : "Memoriza el tablero: sus números se van a ocultar.");
        begin();
    }

    // ---- Explicación ----

    @Override
    View intro() {
        if (kind >= 0) return rules();
        LinearLayout b = meaning("五大", "Godai (五大) son los cinco elementos de la tradición japonesa: tierra, agua, fuego, viento y vacío. En algunas escuelas de artes ninja se asocian a los grados más altos. Cada uno representa una forma de responder a lo que ocurre, y dominar el camino es saber cuál pide cada momento.");
        section(b, "La prueba", "Supera cinco pruebas cortas, una por elemento y en orden. Tu avance se guarda y puedes repetir cada una las veces que quieras.");
        int done = done();
        for (int i = 0; i < Element.COUNT; i++) {
            int n = i;
            View r = a.academy.row(KANJI[i] + "  " + t(NAMES[i]), i < done ? 1 : 0, 1, -1, () -> {
                if (Store.TESTING || n <= done()) open(n); else a.toast(t("Supera antes la prueba anterior"));
            });
            if (i > done && !Store.TESTING) r.setAlpha(.55f);
            b.addView(r, a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
        return a.page(title(), this::leave, b);
    }

    private View rules() {
        LinearLayout b = meaning(KANJI[kind], SYMBOL[kind]);
        section(b, "La prueba", kind == Element.EARTH ? t("Termina un tablero empezado. Lo que escribes se queda: no se puede borrar ni deshacer, y el primer error acaba la prueba.")
                : kind == Element.WATER ? t("Resuelve un sudoku {0} entero que cambia de forma cada {1} números, o a los {2} segundos: gira, se refleja, mueve sus bloques o transforma sus números. Sigue siendo el mismo sudoku, y tus notas cambian con él. Al segundo error termina.", Logic.levelName(Element.level(kind)), Element.STEPS, Element.CHANGE)
                : kind == Element.FIRE ? t("Termina un sudoku {0} empezado, con {1} números por poner. El fuego se apaga en {2} segundos si no lo alimentas: cada número añade {3}, sin pasar de {2}, y cada error quita {4}.", Logic.levelName(Element.level(kind)), Element.empties(kind), Element.CLOCK, Element.FEED, Element.BURN)
                : kind == Element.WIND ? t("Resuelve un sudoku Medio entero sin escribir ninguna nota. Al tercer error termina.")
                : t("Tienes {0} segundos para memorizar un sudoku {1} empezado. Después, sus números se ocultan y debes poner los {2} que faltan. Puedes volver a mirar {3} veces, {4} segundos cada una, pero solo se escribe con el tablero oculto. Al tercer error termina.", Element.MEMORIZE, Logic.levelName(Element.level(kind)), Element.empties(kind), Element.LOOKS, Element.LOOK));
        b.addView(a.button("Empezar", true, () -> start(false)), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        if (Element.timed(kind)) b.addView(a.button("Empezar con más tiempo", false, () -> start(true)), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    // ---- Tablero ----

    /** Lo que muestra el reloj o la cuenta de cada prueba. */
    private String status() {
        switch (kind) {
            case Element.WATER: return element.steps == 1 ? t("Faltan {0} · Cambia en 1 número o {1} s", element.empty(), element.left)
                    : t("Faltan {0} · Cambia en {1} números o {2} s", element.empty(), element.steps, element.left);
            case Element.FIRE: return t("El fuego se apaga en {0} s · Faltan {1}", element.left, element.empty());
            case Element.VOID: return element.veiled() ? t("Faltan {0} · Te quedan {1} miradas", element.empty(), element.looks) : t("Se oculta en {0} s", element.left);
            default: return t("Faltan {0} números", element.empty());
        }
    }

    @Override
    void tick() {
        if (!running()) return;
        boolean changed = element.tick();
        if (!running()) finish();
        else if (changed && kind == Element.WATER) flowed();
        if (changed) fill(); else clock.setText(status());
    }

    /** El agua acaba de cambiar la forma del tablero. */
    private void flowed() {
        // Lo que estaba elegido ya no está en el mismo sitio.
        cell = -1;
        digit = 0;
        message = t(CHANGES[element.change]);
        a.sounds.play(Sounds.HINT);
        board.setAlpha(.1f);
        board.animate().alpha(1).setDuration(500);
    }

    @Override
    void place(int c, int d) {
        if (pencil && kind == Element.WATER) {
            element.game.toggleNote(c, d);
            a.sounds.play(Sounds.PENCIL);
            return;
        }
        if (kind == Element.VOID && !element.veiled()) {
            message = t("Memoriza ahora: podrás escribir cuando se oculte.");
            return;
        }
        int flows = element.flows;
        boolean ok = element.place(c, d);
        if (ok) cell = -1;
        if (!running()) { finish(); return; }
        if (element.flows != flows) { flowed(); return; }
        a.sounds.play(ok ? Sounds.DIGIT : Sounds.BLOCKED);
        message = ok ? t("Bien. Sigue.") : t("Ahí no va el {0}. Busca otra celda.", d)
                + (kind == Element.FIRE ? "" : " " + (element.spare() > 0 ? t("Puedes fallar una vez más.") : t("El próximo error acaba la prueba.")));
    }

    private void finish() {
        cell = -1;
        boolean won = element.state == Element.WON;
        message = t(won ? WON[kind] : kind == Element.FIRE ? "El fuego se ha apagado." : kind == Element.EARTH ? "Ese número no iba ahí." : kind == Element.WATER ? "Has cometido dos errores." : "Has cometido tres errores.");
        a.sounds.play(won ? Sounds.PERFECT : Sounds.ERROR);
        if (won) save(kind + 1);
    }

    @Override
    void fill() {
        boolean on = running(), won = element.state == Element.WON, veiled = element.veiled();
        if (!on) digit = 0;
        board.veil = veiled ? element.initial : null;
        // Resaltar los iguales delataría los ocultos.
        board.showSame = !veiled && a.store.on(Store.SAME);
        LinearLayout words = a.box(true);
        clock = a.text(on ? status() : won ? "Prueba superada" : "Prueba no superada", on ? 16 : 19, on ? a.pal.muted : a.pal.accent, true);
        words.addView(clock, a.lpm(MATCH, WRAP, 0, 0, 0, 6));
        say(words);
        if (won) unsaved(words);
        LinearLayout l = panel(words);
        if (on) {
            if (veiled && element.looks > 0) l.addView(a.button("Mirar", false, () -> {
                if (element != null && element.look()) { a.sounds.play(Sounds.HINT); fill(); }
            }), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
            if (kind == Element.WATER) l.addView(a.button(pencil ? "Escribir números" : "Escribir notas", pencil, () -> {
                pencil = !pencil;
                a.sounds.play(Sounds.PENCIL);
                fill();
            }), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
            keys(l);
        } else {
            boolean last = kind + 1 == Element.COUNT;
            if (!won) l.addView(a.button("Intentarlo otra vez", true, () -> start(slow)), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
            else if (!last) l.addView(a.button("Siguiente elemento", true, () -> open(kind + 1)), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
            l.addView(a.button(won && last ? "Volver a la senda" : "Ver los cinco elementos", won && last, () -> {
                kind = -1;
                element = null;
                if (won && last) a.openTrail(); else a.show(MainActivity.EXAM);
            }), MainActivity.lp(MATCH, WRAP, 0));
        }
    }
}
