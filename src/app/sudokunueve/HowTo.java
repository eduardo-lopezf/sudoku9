package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Drill;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Skill;
import app.sudokunueve.engine.Step;

import java.util.Arrays;
import java.util.Random;

/** Lecciones de manejo: se aprende a usar el tablero en la misma pantalla de una partida, con un ejercicio en lugar del reloj. */
final class HowTo {
    static final String[] NAME = {"Notas rápidas", "Llenar casillas rápido", "Usar las Marcas", "Ubicar casillas"};
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final String[][] TASK = {{
            "Pon la nota {0} en las tres celdas de color de una vez: arrastra el dedo por ellas y toca el {0}.",
            "Ahora las celdas están separadas. Enciende «Notas», mantén pulsado el {0} y toca cada celda de color.",
            "Las notas también se quitan de una vez: arrastra el dedo por las tres celdas de color y toca el {0}."}, {
            "Mantén pulsado el {0}: queda elegido. Después toca todas las celdas de color y se llenarán con un solo toque.",
            "Dos números seguidos: elige el {0} y llena las celdas azules. Luego toca la tecla {1} para cambiar y llena las verdes.",
            "Sin colores: mantén pulsado el {0}, mira dónde está ya y llena todas las celdas que le faltan."}, {
            "Abre «Marcas», elige el azul y colorea todas las celdas del bloque {2} donde cabe el {0}.",
            "En {2}, el {0} solo cabe en dos celdas: irá en una o en la otra. Abre «Marcas» y pinta una de azul y la otra de verde.",
            "Prueba una idea sin miedo. Primero abre «Marcas» y pulsa «Guardar punto»."}, {
            "Toca la celda {2}.", "Toca cualquier celda del bloque {2}.", "Escribe el {0} en {2}."}};

    private final MainActivity a;
    private final Random random = new Random();
    private int kind, from;
    int step;
    boolean finished;
    /** Aviso tras una jugada que no sirve para lo que se practica, o null. */
    String message;
    private Skill skill;

    HowTo(MainActivity a) { this.a = a; }

    static String key(int kind) { return "howto_" + kind; }

    /** Empieza por el ejercicio que toca; si la lección ya está completa, desde el primero. */
    void open(int kind, int from) {
        this.kind = kind;
        this.from = from;
        int done = a.store.num(key(kind));
        step = done < Skill.STEPS ? done : 0;
        if (kind >= Skill.MARKS) a.show(MainActivity.HOWTO); else deal();
    }

    /** Pantalla desde la que se abrió la lección. */
    int from() { return from; }

    /** Reparte un tablero para el ejercicio actual. */
    void deal() {
        do skill = Skill.make(a.store.newGame(Skill.LEVEL[kind]), kind, step, random); while (skill == null);
        skill.game.practice = true;
        finished = false;
        message = null;
        a.practice(skill.game);
    }

    void next() {
        if (step + 1 == Skill.STEPS) { a.leaveGame(); return; }
        step++;
        deal();
    }

    String name() { return NAME[kind]; }

    String task() {
        if (checkpoint() && skill.game.hasCheckpoint()) return skill.tried() ? t("Ahora abre «Marcas» y pulsa «Volver al punto»: el tablero quedará como antes.")
                : t("Punto guardado. Toca «Marcas» para volver al teclado y escribe el {0} en la celda naranja.", skill.digits[0]);
        if (kind < Skill.MARKS) return t(TASK[kind][step], skill.digits[0], skill.digits[skill.digits.length - 1]);
        if (kind == Skill.MARKS) return t(TASK[kind][step], skill.digits[0], 0, step == 0 ? skill.unit - 17 : step == 1 ? Logic.unitName(skill.unit) : "");
        int i = Math.min(skill.at, skill.cells.length - 1), c = skill.cells[i][0];
        return t("{0} de {1}", i + 1, skill.cells.length) + ". " + t(TASK[kind][step], skill.digits[i], 0, step == 1 ? Grid.box(c) + 1 : Logic.cellName(c));
    }

    /** Si hacen falta las Marcas. */
    boolean marks() { return kind == Skill.MARKS; }

    /** Ejercicio del punto de control: de las Marcas solo hace falta esa parte. */
    boolean checkpoint() { return kind == Skill.MARKS && step == 2; }

    /** Aquí no se pintan celdas. */
    void askPoint() {
        a.sounds.play(Sounds.BLOCKED);
        message = skill.game.hasCheckpoint() ? null : t("Primero abre «Marcas» y pulsa «Guardar punto».");
    }

    /** Se ha vuelto al punto de control. */
    void back() { skill.back(); }

    /** Toque en un ejercicio de localizar celdas: dice cuál es y si era la que se pedía. False si es otro ejercicio. */
    boolean names(int c) {
        if (kind != Skill.NAMES || step == 2) return false;
        boolean ok = skill.tap(c, step == 1);
        String at = step == 1 ? t("está en el bloque {0}", Grid.box(c) + 1) : where(c);
        message = ok ? t("Bien: {0} {1}.", Logic.cellName(c), at) : t("Esa no: {0} {1}.", Logic.cellName(c), at);
        a.sounds.play(ok ? Sounds.DIGIT : Sounds.BLOCKED);
        return true;
    }

    private static String where(int c) { return t("está en la fila {0} y la columna {1}", Grid.row(c) + 1, Grid.col(c) + 1); }

    // ---- Explicación con ejemplos ----

    View intro() {
        LinearLayout b = a.box(true);
        if (kind == Skill.MARKS) marksIntro(b); else namesIntro(b);
        int done = a.store.num(key(kind));
        b.addView(a.button(t("Practicar") + " · " + (done >= Skill.STEPS ? t("aprendida") : t("ejercicio {0} de {1}", done + 1, Skill.STEPS)), true, this::deal),
                a.lpm(MATCH, WRAP, 0, 4, 0, 0));
        return a.page(NAME[kind], () -> a.show(from), b);
    }

    private void marksIntro(LinearLayout b) {
        section(b, "Para qué sirven", "Las Marcas pintan celdas de cuatro colores. No cambian el sudoku ni cuentan como ayuda: sirven para ver mejor lo que estás pensando.");
        // X-Wing: el número va en una diagonal del rectángulo o en la otra.
        Drill d = a.academy.first(9);
        Step s = d.step();
        int n = Integer.numberOfTrailingZeros(s.digits) + 1, c0 = s.cells[0];
        for (int c = 0; c < 81; c++) d.game.manual[c] = d.candidate(c, n) ? Grid.bit(n) : 0;
        d.game.autoNotes = false;
        for (int c : s.cells) d.game.color[c] = (Grid.row(c) == Grid.row(c0)) == (Grid.col(c) == Grid.col(c0)) ? 1 : 2;
        BoardView v = example(d.game);
        v.showSame = true;
        v.activeDigit = n;
        picture(b, "Dos opciones, dos colores", v, t("Aquí el {0} irá en las dos celdas azules o en las dos verdes, nunca en una de cada. Con los colores se ve de un vistazo.", n));
        // Pareja desnuda.
        d = a.academy.first(5);
        s = d.step();
        for (int c : s.cells) d.game.color[c] = 3;
        n = Integer.numberOfTrailingZeros(s.digits) + 1;
        picture(b, "Recordar algo importante", example(d.game),
                t("Las dos celdas naranjas forman una pareja: entre ellas se reparten el {0} y el {1}. Marcadas, no tendrás que volver a buscarla.", n, 32 - Integer.numberOfLeadingZeros(s.digits)));
        section(b, "Cómo se usan", "Toca «Marcas», elige un color y toca las celdas, o arrastra el dedo por varias. Repite el toque para quitar el color. Para volver al teclado, toca otra vez «Marcas».");
        section(b, "El punto de control", "En el mismo panel, «Guardar punto» recuerda el tablero tal como está. Prueba una idea y, si no sale bien, «Volver al punto» lo deja todo como antes.");
    }

    private void namesIntro(LinearLayout b) {
        section(b, "Para qué sirve", "Las pistas y las lecciones llaman a cada celda por su fila y su columna. Con este código las encontrarás enseguida.");
        Game g = blank();
        for (int i = 0; i < 9; i++) g.val[i] = g.puzzle[i] = g.val[i * 9] = g.puzzle[i * 9] = i + 1;
        int c = 2 * 9 + 4;
        g.color[c] = 1;
        BoardView v = example(g);
        v.zone = new int[17];
        int k = 0;
        for (int i = 0; i < 81; i++) if (Grid.row(i) == Grid.row(c) || Grid.col(i) == Grid.col(c)) v.zone[k++] = i;
        picture(b, "Fila y columna", v, t("La celda azul es {0}: fila 3, columna 5. Las filas se cuentan de arriba abajo y las columnas, de izquierda a derecha. La F es de fila y la C, de columna.", Logic.cellName(c)));
        g = blank();
        for (int i = 0; i < 9; i++) { int at = (i / 3 * 3 + 1) * 9 + i % 3 * 3 + 1; g.val[at] = g.puzzle[at] = i + 1; }
        v = example(g);
        v.zone = Grid.UNITS[18 + 5];
        picture(b, "Los bloques", v, "Los nueve bloques se numeran como se lee: de izquierda a derecha y de arriba abajo. El sombreado es el bloque 6.");
        section(b, "Un ejemplo", t("«El 7 va en {0}» quiere decir: busca la fila 8, avanza hasta la columna 2 y escribe un 7.", Logic.cellName(7 * 9 + 1)));
    }

    /** Tablero vacío para dibujar encima. */
    private Game blank() {
        Game g = a.store.newGame(0);
        Arrays.fill(g.puzzle, 0);
        Arrays.fill(g.val, 0);
        return g;
    }

    private BoardView example(Game g) {
        BoardView v = new BoardView(a);
        v.game = g;
        v.pal = a.pal;
        return v;
    }

    private void picture(LinearLayout b, String title, BoardView v, String words) {
        b.addView(a.text(title, 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 0, 0, 0, 6));
        v.setContentDescription(t("Ejemplo.") + " " + t(words));
        b.addView(v, a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        body(b, words);
    }

    private void section(LinearLayout b, String title, String words) {
        b.addView(a.text(title, 15, a.pal.muted, true), a.lpm(MATCH, WRAP, 0, 0, 0, 4));
        body(b, words);
    }

    private void body(LinearLayout b, String words) {
        TextView v = a.text(words, 17, a.pal.text, false);
        v.setLineSpacing(0, 1.15f);
        b.addView(v, a.lpm(MATCH, WRAP, 0, 0, 0, 18));
    }

    // ---- Ejercicios ----

    /** Lo que se ha aprendido, al terminar un ejercicio. */
    String praise() {
        return step + 1 < Skill.STEPS ? "Pasa al siguiente ejercicio."
                : kind == Skill.MARKS ? "Ya sabes pintar celdas y probar ideas sin miedo a perder el tablero."
                : kind == Skill.NAMES ? "Ya sabes encontrar cualquier celda por su nombre."
                : kind == Skill.NOTES ? "Ya sabes poner y quitar notas en varias celdas a la vez."
                : "Ya sabes llenar un número entero sin volver al teclado.";
    }

    /** Ejercicios en los que hay que arrastrar. Con un lector de pantalla no se puede: vale cualquier forma de hacerlo. */
    boolean drags() { return kind == Skill.NOTES && step != 1 && !a.reader(); }

    /** Qué falla en lo que se ha pintado, o null si va bien. */
    private String paint() {
        boolean out = false, other = false;
        for (int c = 0; c < 81; c++) {
            boolean in = false;
            for (int x : skill.cells[0]) in |= x == c;
            int k = skill.game.color[c];
            out |= k != 0 && !in;
            other |= k > (step == 0 ? 1 : 2);
        }
        int[] two = skill.cells[0];
        return out ? t("Has pintado una celda de más. Tócala otra vez para quitarle el color.")
                : other ? t(step == 0 ? "Píntalas todas de azul." : "Usa el azul y el verde.")
                : step == 1 && skill.game.color[two[0]] != 0 && skill.game.color[two[0]] == skill.game.color[two[1]] ? t("Usa un color distinto para cada una.") : null;
    }

    /** Pide arrastrar primero. */
    void askDrag() {
        a.sounds.play(Sounds.BLOCKED);
        message = t("Primero arrastra el dedo por las celdas de color, sin levantarlo.");
    }

    /** Si la jugada no sirve para lo que se practica, lo avisa y devuelve true. */
    boolean stops(int c, int d, boolean fixed, boolean pencil) {
        if (skill.game.val[c] == d) return false;
        if (drags()) { askDrag(); return true; }
        if (kind >= Skill.MARKS) {
            message = wrong(c, d, pencil);
            if (message != null) a.sounds.play(Sounds.BLOCKED);
            return message != null;
        }
        if (!fixed && !a.reader()) message = t("Primero mantén pulsado un número para elegirlo.");
        else if (kind == Skill.NOTES && !pencil) message = t("Enciende «Notas» para escribir notas.");
        else if (!pencil && skill.game.solution[c] != d) message = t("Ahí no va el {0}. Busca otra celda.", d);
        else return false;
        a.sounds.play(Sounds.BLOCKED);
        return true;
    }

    /** Por qué no se puede escribir eso en una lección de Marcas o de nombres, o null si es lo que se pide. */
    private String wrong(int c, int d, boolean pencil) {
        if (step < 2) return t(kind == Skill.MARKS ? "Aquí no hay que escribir números: abre «Marcas»." : "Aquí no hay que escribir: solo toca la celda.");
        if (pencil) return t("Apaga «Notas» para escribir el número.");
        int i = kind == Skill.MARKS ? 0 : skill.at, target = skill.cells[i][0];
        if (kind == Skill.MARKS && !skill.game.hasCheckpoint()) return t("Primero abre «Marcas» y pulsa «Guardar punto».");
        if (c != target) return t("Esa no: {0} {1}.", Logic.cellName(c), where(c));
        return d != skill.digits[i] ? t("La celda es esa, pero toca escribir el {0}.", skill.digits[i]) : null;
    }

    /** Tras cada jugada: si el ejercicio está hecho, guarda el progreso y devuelve true. */
    boolean check() {
        if (finished) return false;
        if (!skill.done(kind, step)) {
            if (kind == Skill.MARKS && step < 2) message = paint();
            return false;
        }
        message = null;
        finished = true;
        if (a.store.num(key(kind)) <= step) {
            a.store.num(key(kind), step + 1);
            if (step + 1 == Skill.STEPS) { a.sounds.play(Sounds.PERFECT); a.award(); }
        }
        return true;
    }
}
