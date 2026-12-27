package app.sudokunueve.engine;

import java.util.Random;

/** Posición de práctica: un tablero en el que la siguiente técnica necesaria es la de la lección. */
public final class Drill {
    public final int lesson;
    public final Game game;
    private final int[] cand;

    public Drill(int lesson, int[] val, int[] cand) {
        this.lesson = lesson;
        this.cand = cand;
        game = new Game(val, Lesson.ALL[lesson].level, "");
        int[] all = Grid.candidates(val);
        for (int i = 0; i < 81; i++) game.elim[i] = all[i] & ~cand[i];
        // Para colocar números se juega sin notas: con ellas la respuesta saltaría a la vista.
        game.autoNotes = !Lesson.ALL[lesson].places;
    }

    /** Un paso de ejemplo, el que elegiría el motor. */
    public Step step() { return Logic.next(game.val, cand); }

    public boolean valid() {
        Step s = step();
        return s != null && s.name.equals(Lesson.ALL[lesson].name);
    }

    public boolean candidate(int cell, int d) { return (cand[cell] & Grid.bit(d)) != 0; }

    /** Una copia de los candidatos que quedan. */
    int[] notes() { return cand.clone(); }

    /** El paso de esta técnica que justifica la respuesta, o null. Vale cualquier caso, no solo el del ejemplo. */
    public Step answer(int cell, int d) { return answer(lesson, cell, d); }

    /** Lo mismo con la técnica de otra lección. */
    Step answer(int lesson, int cell, int d) { return Logic.find(Lesson.ALL[lesson].name, game.val, cand, cell, d); }

    /** El grupo que forman esas celdas en una fila, columna o bloque, o null si no permite descartar nada. */
    public Step group(int unit, int[] cells) { return Logic.group(game.val, cand, unit, cells); }

    /**
     * Esfuerzo aproximado de encontrar la respuesta: crece con los candidatos que hay que mirar y con el tamaño del patrón,
     * y baja cuantas más respuestas valen.
     */
    public double effort() {
        int notes = 0, answers = 0;
        for (int c = 0; c < 81; c++) for (int d = 1; d <= 9; d++) if (candidate(c, d)) {
            notes++;
            if (answer(c, d) != null) answers++;
        }
        Step s = step();
        return notes * Math.max(s.cells.length, s.chain.length) / Math.sqrt(answers);
    }

    /** Variante con otro aspecto y la misma técnica. */
    public Drill shuffled(Random r) {
        for (int i = 0; i < 8; i++) {
            int[][] s = Grid.shuffle(game.val, cand, r);
            Drill d = new Drill(lesson, s[0], s[1]);
            // El camino de una cadena puede depender del orden de búsqueda.
            if (d.valid()) return d;
        }
        return this;
    }

    /** Lección, tablero y, por cada celda con descartes previos: fila, columna y máscara octal de tres cifras. */
    public String format() {
        StringBuilder sb = new StringBuilder().append(lesson).append('|').append(Grid.format(game.val)).append('|');
        for (int i = 0; i < 81; i++) if (game.elim[i] != 0) {
            int m = game.elim[i];
            sb.append(i / 9).append(i % 9).append(m >> 6).append(m >> 3 & 7).append(m & 7);
        }
        return sb.toString();
    }

    public static int lessonOf(String line) { return Integer.parseInt(line.substring(0, line.indexOf('|'))); }

    public static Drill parse(String line) {
        String[] p = line.split("\\|", -1);
        int[] val = Grid.parse(p[1]), cand = Grid.candidates(val);
        for (int k = 0; k < p[2].length(); k += 5) {
            int c = (p[2].charAt(k) - '0') * 9 + p[2].charAt(k + 1) - '0';
            cand[c] &= ~Integer.parseInt(p[2].substring(k + 2, k + 5), 8);
        }
        return new Drill(Integer.parseInt(p[0]), val, cand);
    }
}
