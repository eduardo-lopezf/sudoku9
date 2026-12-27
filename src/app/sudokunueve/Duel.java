package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Sakki;

import java.util.Locale;

/** El reto sakki, examen final de godan. Se juega en la pantalla de una partida normal, sin ayudas. */
final class Duel extends Exam {
    Sakki sakki;
    private boolean slow;

    Duel(MainActivity a) { super(a); }

    @Override int level() { return Grade.GODAN; }
    @Override String title() { return "El ataque silencioso"; }
    /** El tablero no se muestra aquí, sino en la pantalla de juego. */
    @Override Game game() { return null; }
    @Override boolean running() { return sakki != null && sakki.state == Sakki.RUNNING; }
    @Override void reset() { sakki = null; }
    @Override void fill() { }
    @Override void place(int c, int d) { }

    private void start(boolean slow) {
        this.slow = slow;
        stopped = false;
        do sakki = new Sakki(a.store.sample(Sakki.LEVEL), slow, random); while (!sakki.fits());
        sakki.game.practice = true;
        a.sounds.play(Sounds.NEW_GAME);
        a.duel(this, sakki.game);
    }

    @Override
    View intro() {
        LinearLayout b = meaning("殺気", "Sakki (殺気) es la intención de atacar. En una prueba de las artes ninja, el aspirante se sienta de espaldas y debe esquivar un golpe que no ve venir. No se trata de adivinar, sino de estar tan presente que notas el peligro antes de verlo. En el sudoku, es pensar en un detalle sin perder de vista el conjunto.");
        section(b, "El reto", t("Juega un sudoku {0}, como en una partida normal. En cualquier momento, mientras escribes en otra parte, uno de los números que has puesto cambiará por otro incorrecto, sin sonido ni aviso, y no chocará con ningún otro a la vista.", Logic.levelName(Sakki.LEVEL)));
        section(b, "Cómo se esquiva", t("Cuando notes el cambio, toca ese número y pulsa «Esquivar». Tienes {0} segundos. Si señalas un número correcto, el reto termina.", Sakki.WINDOW));
        section(b, "La cuenta atrás", "Si lo descubres, empieza una cuenta atrás para terminar el sudoku: cuanto más te falte, más tiempo tendrás. Desde ese momento no puedes fallar ni una vez, ni salir de la app.");
        section(b, "Las reglas", "Puedes usar notas, marcas y Deshacer, pero no hay Pista ni Auto. Antes del ataque, un número que no va ahí no se escribe, y al tercer error el reto termina. Puedes repetir el reto las veces que quieras, siempre con otro tablero.");
        b.addView(a.button("Empezar", true, () -> start(false)), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        b.addView(a.button("Empezar con más tiempo", false, () -> start(true)), MainActivity.lp(MATCH, WRAP, 0));
        return a.page(title(), this::leave, b);
    }

    String time() { return String.format(Locale.US, "%d:%02d", sakki.left / 60, sakki.left % 60); }

    /** Suena y guarda el resultado al terminar. */
    void finish() {
        boolean won = sakki.state == Sakki.WON;
        a.sounds.play(won ? Sounds.PERFECT : Sounds.ERROR);
        if (won) save(1);
    }

    /** Resultado, en el sitio del teclado. */
    View panel() {
        boolean won = sakki.state == Sakki.WON;
        LinearLayout l = a.box(true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(a.dp(20), 0, a.dp(20), 0);
        TextView h = a.text(won ? "Reto superado" : sakki.dodged || sakki.state == Sakki.SPENT ? "Reto no superado" : "Te ha alcanzado", 24, a.pal.text, true);
        h.setTag("title");
        h.setGravity(Gravity.CENTER);
        l.addView(h);
        TextView m = a.text(won ? "Has esquivado el ataque y has terminado el sudoku sin perder la calma."
                : sakki.state == Sakki.LATE ? "Se ha acabado la cuenta atrás."
                : sakki.state == Sakki.ERROR ? "Ese número no iba ahí, y durante la cuenta atrás no se puede fallar."
                : sakki.state == Sakki.SPENT ? t("Has cometido tres errores.") + (sakki.target >= 0 ? " " + t("Además, el número marcado había cambiado.") : "")
                : sakki.state == Sakki.HIT ? "No has visto a tiempo el número marcado, que había cambiado."
                : sakki.target >= 0 ? "Ese número era correcto. El que había cambiado es el marcado."
                : "Ese número era correcto: aún no había ningún ataque.", 16, a.pal.muted, false);
        m.setGravity(Gravity.CENTER);
        l.addView(m, a.lpm(MATCH, WRAP, 0, 6, 0, 0));
        if (won) unsaved(l);
        View gap = new View(a);
        l.addView(gap, MainActivity.lp(MATCH, a.dp(16), 0));
        // Salen donde estaba el teclado: al principio no responden, por si se estaba tocando un número.
        long ready = android.os.SystemClock.uptimeMillis() + 1000;
        if (!won) l.addView(a.button("Intentarlo otra vez", true, () -> { if (android.os.SystemClock.uptimeMillis() > ready) start(slow); }), a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        l.addView(a.button("Volver a la senda", won, () -> { if (android.os.SystemClock.uptimeMillis() > ready) leave(); }), MainActivity.lp(MATCH, WRAP, 0));
        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        sv.addView(l);
        return sv;
    }
}
