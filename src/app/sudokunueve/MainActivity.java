package app.sudokunueve;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import static app.sudokunueve.engine.Tr.t;

import app.sudokunueve.engine.Backup;
import app.sudokunueve.engine.Code;
import app.sudokunueve.engine.Daily;
import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.LocalDate;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Lesson;
import app.sudokunueve.engine.Review;
import app.sudokunueve.engine.Skill;
import app.sudokunueve.engine.Step;
import app.sudokunueve.engine.Streak;
import app.sudokunueve.engine.Wisdom;
import app.sudokunueve.engine.YearMonth;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class MainActivity extends Activity {
    static final int HOME = 0, GAME = 1, DAILY = 2, STATS = 3, SETTINGS = 4, TROPHIES = 5, ACADEMY = 6, LESSON = 7, DRILL = 8, REVIEW = 9, TRAIL = 10, SENDA = 11, EXAM = 12, HOWTO = 13, SCROLL = 14;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    Store store;
    Palette pal;
    Sounds sounds;
    Academy academy;
    HowTo howto;
    /** Examen final abierto, o null. */
    private Exam exam;
    /** El reto sakki, mientras la partida abierta es la suya. */
    private Duel duel;
    /** Idioma de los textos cargados. */
    private String loaded = "";
    private FrameLayout root;
    private int screen = HOME, settingsFrom = HOME, trophiesFrom = HOME, year;

    private Game game;
    private Review review;
    /** Grado cuya senda se ve y pantalla desde la que se abrió. */
    private int trail, trailFrom = SENDA;
    /** Idea de su nivel ganada con la última partida, o -1. */
    private int fact = -1;
    private boolean paused, pencil, record, trophy;
    /** El grado más alto ganado con esta partida, o -1. */
    private int grade = -1;
    private int selected = -1, activeDigit;
    /** Celdas elegidas arrastrando, o null. */
    private int[] multi;
    /** Panel de marcas abierto: tocar el tablero colorea. */
    private boolean marking;
    private int marker = 1;
    private boolean hintOpen, hintSecond;
    private Step hint;
    private int hintError = -1;

    private BoardView board;
    private FrameLayout controls, frame;
    /** Lo que pide el ejercicio de una lección de manejo. */
    private LinearLayout task;
    /** Cuenta atrás del reto sakki, o null. */
    private TextView countdown;
    /** La partida tal como estaba antes de reiniciarla, hasta la primera jugada de la nueva. Null si no hay nada que recuperar. */
    private static String before;
    private ScrollView settingsView;
    private TextView clock;
    private final TextView[] keyCount = new TextView[10], keyDigit = new TextView[10];
    private final View[] keys = new View[10];

    private LocalDate day = LocalDate.now();
    private YearMonth month = YearMonth.now();

    /** Segundos sin tocar nada a partir de los que se para el reloj, y los que van. */
    private static final int IDLE = 120;
    private int idle;
    /** Si ya se ha explicado en esta sesión qué es un número fijado. Con un toque largo se explica siempre. */
    private boolean told;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (screen == GAME && !paused && game != null && !game.done && idle < IDLE) {
                if (++idle < IDLE) game.seconds++; else store.save(game);
                showClock();
            }
            if (screen == EXAM) exam.tick();
            if (duel != null) sakkiTick();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        sounds = new Sounds(this, store);
        academy = new Academy(this);
        howto = new HowTo(this);
        language();
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        root = new FrameLayout(this);
        setContentView(root);
        game = store.current();
        show(game != null && game.started && !game.done ? GAME : HOME);
        if (b == null) handle(getIntent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, 1000);
        wake();
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        wake();
    }

    /** Hay alguien jugando: el reloj sigue, o vuelve a andar si se había parado solo. */
    private void wake() {
        boolean stopped = idle >= IDLE;
        idle = 0;
        if (stopped && screen == GAME) showClock();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
        sounds.stop();
        if (screen == EXAM) exam.pause();
        // Durante la cuenta atrás no hay pausa.
        if (duel != null && duel.running() && duel.sakki.dodged) duel.pause();
        if (game != null) store.save(game);
        Widget.refresh(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sounds.release();
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        language();
        show(screen);
    }

    @Override
    public void onBackPressed() {
        if (screen == GAME && hintOpen) closeHint();
        else if (screen == GAME && (marking || multi != null)) {
            // Primero se cierra lo que haya abierto; así un gesto de más no saca de la partida.
            marking = false;
            multi = null;
            fillControls();
            refresh();
        } else if (screen == SETTINGS) show(settingsFrom);
        else if (screen == GAME) leaveGame();
        else if (screen == TROPHIES) show(trophiesFrom);
        else if (screen == DRILL) show(LESSON);
        else if (screen == LESSON) academy.leaveLesson();
        else if (screen == TRAIL) show(trailFrom);
        else if (screen == EXAM) exam.leave();
        else if (screen == SCROLL) openTrail();
        else if (screen == HOWTO) show(howto.from());
        else if (screen == ACADEMY) show(SENDA);
        else if (screen == REVIEW) show(GAME);
        else if (screen != HOME) show(HOME);
        else super.onBackPressed();
    }

    void leaveGame() {
        if (duel != null) {
            if (!duel.running()) duel.leave();
            else confirm("¿Abandonar el reto?", "Se perderá lo que llevas de este tablero.", "Abandonar", () -> { if (duel != null) show(EXAM); });
            return;
        }
        if (lesson()) {
            // Vuelve a la partida del jugador, que ha quedado guardada.
            game = store.current();
            show(howto.from());
            return;
        }
        store.save(game);
        show(game.daily.isEmpty() ? HOME : DAILY);
    }

    private void language() {
        String lang = Lang.load(this, store);
        if (lang.equals(loaded)) return;
        loaded = lang;
        // Lo ya redactado está en el idioma anterior.
        review = null;
        hintOpen = false;
        academy.forget();
        if (exam != null && duel == null) exam.reset();
    }

    // ---- Entradas desde fuera ----

    static final String OPEN_DAILY = "app.sudokunueve.DAILY";

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        handle(i);
    }

    /** Toque en el widget o texto compartido desde otra app. */
    private void handle(Intent i) {
        // Al volver desde la lista de recientes, Android repite el último aviso, que ya se atendió.
        if (i == null || (i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;
        if (OPEN_DAILY.equals(i.getAction())) {
            if (game != null) store.save(game);
            today();
        } else if (Intent.ACTION_SEND.equals(i.getAction())) {
            CharSequence s = i.getCharSequenceExtra(Intent.EXTRA_TEXT);
            openCode(s == null ? "" : s.toString());
        }
    }

    private void today() {
        day = LocalDate.now();
        month = YearMonth.from(day);
        show(DAILY);
    }

    // ---- Piezas de interfaz ----

    int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    boolean landscape() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    /** Pantallas bajas: teclado en dos filas y tablero más pequeño cuando hay un panel debajo. */
    boolean compact() {
        return !landscape() && getResources().getConfiguration().screenHeightDp < 680;
    }

    /** Horizontal en un teléfono pequeño: queda poco ancho junto al tablero. */
    boolean narrow() {
        return landscape() && getResources().getConfiguration().screenWidthDp < 720;
    }

    LinearLayout box(boolean vertical) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        l.setGravity(vertical ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    LinearLayout.LayoutParams lpm(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    /** Texto; si está en el diccionario, sale traducido. También los botones y títulos, que se crean aquí. */
    TextView text(String s, float sp, int color, boolean strong) {
        TextView t = new TextView(this);
        t.setText(t(s));
        t.setTextSize(sp);
        t.setTextColor(color);
        if (strong) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    void background(View v, int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(radius));
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(pal.dark ? 0x33FFFFFF : 0x22000000), d, mask));
    }

    TextView button(String s, boolean primary, Runnable r) {
        TextView t = text(s, 16, primary ? pal.onAccent : pal.accent, true);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(52));
        t.setPadding(dp(16), dp(8), dp(16), dp(8));
        background(t, primary ? pal.accent : pal.surface, 14);
        t.setOnClickListener(v -> { sounds.play(Sounds.CLICK); r.run(); });
        return t;
    }

    ImageView icon(int res, String label, int color, Runnable r) {
        ImageView i = new ImageView(this);
        i.setImageResource(res);
        i.setImageTintList(ColorStateList.valueOf(color));
        i.setContentDescription(t(label));
        i.setScaleType(ImageView.ScaleType.CENTER);
        if (r != null) {
            background(i, 0, 24);
            i.setOnClickListener(v -> { sounds.play(Sounds.CLICK); r.run(); });
        }
        return i;
    }

    static String time(int s) {
        return s >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
                : String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60);
    }

    void toast(String s) { Toast.makeText(this, t(s), Toast.LENGTH_SHORT).show(); }

    void buzz(View v) {
        if (store.on(Store.HAPTIC)) v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    void confirm(String title, String msg, String yes, Runnable r) {
        dialog(title, msg)
                .setPositiveButton(t(yes), (d, w) -> r.run())
                .setNegativeButton(t("Cancelar"), null).show();
    }

    private AlertDialog.Builder dialog(String title, String msg) {
        return new AlertDialog.Builder(this, pal.dark ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert).setTitle(t(title)).setMessage(t(msg));
    }

    private boolean night() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    // ---- Accesibilidad ----

    /** Si se explora con un lector de pantalla como TalkBack. */
    boolean reader() {
        return ((AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE)).isTouchExplorationEnabled();
    }

    /** Lo lee en voz alta, si hay un lector de pantalla. */
    private void say(String s) { if (reader()) root.announceForAccessibility(s); }

    /** Etiqueta del botón que tiene el foco del lector dentro de esa vista, o null. */
    private static Object focused(View v) {
        if (v.isAccessibilityFocused()) return v.getTag();
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
            Object t = focused(((ViewGroup) v).getChildAt(i));
            if (t != null) return t;
        }
        return null;
    }

    /** Lleva el foco del lector a la vista con esa etiqueta, si existe. */
    private void focus(View in, Object tag) {
        View v = tag == null ? null : in.findViewWithTag(tag);
        if (v != null) v.post(() -> v.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null));
    }

    // ---- Navegación ----

    void show(int s) {
        if (s != GAME && duel != null) {
            // Vuelve a la partida del jugador, que ha quedado guardada.
            if (s != EXAM || !duel.stopped) duel.reset();
            duel = null;
            game = store.current();
        }
        // Solo se despliega al abrirlo, no al girar el teléfono o cambiar de tema.
        boolean unroll = s != screen && store.on(Store.ANIM);
        screen = s;
        pal = Palette.get(store.theme(night()));
        getWindow().setStatusBarColor(pal.bg);
        // Antes de Android 8 los botones del sistema son siempre blancos.
        getWindow().setNavigationBarColor(Build.VERSION.SDK_INT < 26 && !pal.dark ? 0xFF000000 : pal.bg);
        root.setSystemUiVisibility(pal.dark ? 0
                : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root.setBackgroundColor(pal.bg);
        root.removeAllViews();
        root.setKeepScreenOn(s == GAME || s == DRILL || s == EXAM);
        View v = s == HOME ? home() : s == GAME ? gameScreen() : s == DAILY ? daily() : s == STATS ? stats()
                : s == TROPHIES ? trophies() : s == ACADEMY ? academy.list() : s == LESSON ? academy.lesson()
                : s == DRILL ? academy.drill() : s == REVIEW ? review()
                : s == TRAIL ? trail() : s == EXAM ? exam.view() : s == HOWTO ? howto.intro() : s == SENDA ? senda()
                : s == SCROLL ? Scroll.view(this, trail, unroll) : settings();
        root.addView(v, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    /** Pantalla con título y contenido desplazable. */
    View page(String title, Runnable back, LinearLayout body) {
        LinearLayout l = box(true);
        LinearLayout bar = box(false);
        bar.addView(icon(R.drawable.ic_back, "Volver", pal.text, back), lp(dp(52), dp(52), 0));
        bar.addView(text(title, 22, pal.text, true), lp(0, WRAP, 1));
        l.addView(bar, lpm(MATCH, dp(56), 4, 4, 4, 0));
        l.addView(scroll(body), lp(MATCH, 0, 1));
        return l;
    }

    private View scroll(LinearLayout body) {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout center = box(true);
        int side = Math.max(dp(20), (getResources().getDisplayMetrics().widthPixels - dp(520)) / 2);
        center.setPadding(side, dp(8), side, dp(24));
        center.addView(body, lp(MATCH, WRAP, 0));
        sv.addView(center);
        return sv;
    }

    // ---- Inicio ----

    private View home() {
        LinearLayout b = box(true);
        LinearLayout head = box(false);
        head.setGravity(Gravity.CENTER);
        int rank = rank();
        if (rank >= 0) {
            FrameLayout f = new FrameLayout(this);
            f.addView(badge(rank, false));
            f.setContentDescription(t("Tu grado: {0}", Grade.NAME[rank]));
            f.setOnClickListener(v -> { sounds.play(Sounds.CLICK); show(STATS); });
            LinearLayout.LayoutParams p = lp(dp(50), dp(50), 0);
            p.rightMargin = dp(12);
            head.addView(f, p);
        }
        head.addView(text("Sudoku Nueve", rank >= 0 && getResources().getConfiguration().screenWidthDp < 380 ? 27 : 34, pal.text, true));
        b.addView(head, lpm(MATCH, WRAP, 0, 20, 0, 18));

        Game saved = store.current();
        if (saved != null && saved.started && !saved.done) {
            b.addView(button(t("Continuar") + " · " + Logic.levelName(saved.level)
                    + (store.on(Store.TIMER) ? " · " + time(saved.seconds) : ""), true, () -> open(saved)),
                    lpm(MATCH, WRAP, 0, 0, 0, 12));
        }
        LocalDate now = LocalDate.now();
        int streak = store.streak().current;
        LinearLayout cards = box(false);
        LinearLayout.LayoutParams c1 = lp(0, MATCH, 1), c2 = lp(0, MATCH, 1);
        c1.rightMargin = c2.leftMargin = dp(5);
        cards.addView(card(R.drawable.ic_torii, "Senda del Sudoku", rank + 1 == Grade.COUNT ? t("Todos los grados conseguidos")
                : t("{0} de {1} para {2}", store.toward(rank + 1), Grade.need(rank + 1), Grade.NAME[rank + 1]), () -> show(SENDA)), c1);
        cards.addView(card(R.drawable.ic_star, "Reto de hoy",
                (store.dayState(now) > 0 ? t("Completado") : Logic.levelName(Daily.level(now)))
                        + (streak > 1 ? " · " + t("{0} días", streak) : ""), this::today), c2);
        b.addView(cards, lpm(MATCH, WRAP, 0, 0, 0, 18));
        b.addView(text("Partida nueva", 15, pal.muted, true), lpm(MATCH, WRAP, 4, 0, 0, 8));
        for (int r = 0; r < 3; r++) {
            LinearLayout row = box(false);
            for (int k = 0; k < 3; k++) {
                LinearLayout.LayoutParams p = lp(0, MATCH, 1);
                p.setMargins(k == 0 ? 0 : dp(4), 0, k == 2 ? 0 : dp(4), 0);
                row.addView(level(r * 3 + k), p);
            }
            b.addView(row, lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
        b.addView(text("I: algunas cadenas · II: muchas · III: varios muros", 13, pal.muted, false),
                lpm(MATCH, WRAP, 4, 0, 4, 0));
        b.addView(button("Abrir un sudoku compartido", false, this::askCode), lpm(MATCH, WRAP, 0, 18, 0, 0));
        LinearLayout pair = box(false);
        LinearLayout.LayoutParams p1 = lp(0, WRAP, 1), p2 = lp(0, WRAP, 1);
        p1.rightMargin = p2.leftMargin = dp(5);
        pair.addView(button("Estadísticas", false, () -> show(STATS)), p1);
        pair.addView(button("Trofeos", false, () -> openTrophies(HOME)), p2);
        b.addView(pair, lpm(MATCH, WRAP, 0, 10, 0, 10));
        b.addView(button("Ajustes", false, () -> { settingsFrom = HOME; show(SETTINGS); }), lp(MATCH, WRAP, 0));
        return scroll(b);
    }

    /** Acceso destacado del inicio: icono, título y estado. */
    private View card(int res, String title, String state, Runnable r) {
        LinearLayout l = box(true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(8), dp(14), dp(8), dp(14));
        background(l, pal.surface, 14);
        l.addView(icon(res, null, pal.accent, null), lp(dp(32), dp(32), 0));
        l.addView(centered(text(title, 16, pal.accent, true)), lpm(MATCH, WRAP, 0, 6, 0, 2));
        l.addView(centered(text(state, 13, pal.muted, false)), lp(MATCH, WRAP, 0));
        l.setContentDescription(t(title) + ", " + t(state));
        l.setOnClickListener(v -> { sounds.play(Sounds.CLICK); r.run(); });
        return l;
    }

    /** Nivel del inicio, con la insignia de su grado: atenuada mientras no se consigue. */
    private View level(int level) {
        LinearLayout l = box(true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(4), dp(10), dp(4), dp(8));
        background(l, pal.surface, 14);
        l.addView(badge(Grade.first(level), false), lp(dp(40), dp(40), 0));
        l.addView(centered(text(Logic.LEVELS[level], 14, pal.accent, true)), lpm(MATCH, WRAP, 0, 5, 0, 0));
        boolean pending = store.pending(level);
        if (pending) l.addView(centered(text("A medias", 12, pal.muted, false)), lp(MATCH, WRAP, 0));
        l.setContentDescription(Logic.levelName(level) + (pending ? ", " + t("A medias") : "") + ", " + gradeState(Grade.first(level)));
        l.setOnClickListener(v -> { sounds.play(Sounds.CLICK); choose(level); });
        return l;
    }

    // ---- Grados ----

    private GradeView badge(int level, boolean big) {
        GradeView v = new GradeView(this, pal, level, big);
        if (!store.earned(level)) v.setAlpha(.35f);
        return v;
    }

    /** El grado más alto conseguido, o -1 si aún no hay ninguno. */
    private int rank() {
        int l = Grade.COUNT - 1;
        while (l >= 0 && !store.earned(l)) l--;
        return l;
    }

    /** Para el lector de pantalla. */
    private String gradeState(int level) {
        return t("Grado {0}", Grade.NAME[level]) + ", " + (store.earned(level) ? t("conseguido")
                : t("{0} de {1}", Math.min(store.toward(level), Grade.need(level)), Grade.need(level)));
    }

    /** Felicita por un grado conseguido: qué significa, qué representa y cuál es el paso siguiente. */
    private void congratulate(int level) {
        int next = rank() + 1;
        String msg = t(Grade.MEANING[level]) + "\n\n" + (level == 0 ? t("Para empezar el camino, te regalamos {0} trofeos de sabiduría. Te esperan en el Pergamino de Sabiduría de esta senda.", Integer.bitCount(Wisdom.GIFT)) + "\n\n"
                : Wisdom.gift(level) ? t("Con este grado te regalamos {0} trofeos de sabiduría. Te esperan en el Pergamino de Sabiduría de esta senda.", Scroll.count(store, level)[1]) + "\n\n" : "") + t("Qué suele representar") + ":\n" + t(Grade.STANDS[level]) + ".\n\n";
        for (int i = 1; i < Palette.GRADE.length; i++) if (Palette.GRADE[i] == level)
            msg += t("Has desbloqueado el tema {0}. Elígelo en Ajustes.", t(Palette.NAMES[i])) + "\n\n";
        if (next == Grade.COUNT) msg += t("Has conseguido todos los grados. ¡Enhorabuena!");
        else if (Grade.exam(next))
            msg += t("Completa la senda de {2} ({0} de {1}) y ganarás el grado {2}.", store.toward(next), Grade.need(next), Grade.NAME[next]);
        else msg += t("Completa un sudoku {0} sin errores ni ayudas y ganarás el grado {1}.", Logic.levelName(Grade.level(next)), Grade.NAME[next]);
        AlertDialog.Builder d = dialog(Grade.CHEER[level], msg);
        FrameLayout f = new FrameLayout(this);
        f.setPadding(0, dp(12), 0, 0);
        f.addView(new GradeView(this, pal, level, true), new FrameLayout.LayoutParams(MATCH, dp(120)));
        d.setView(f);
        if (Grade.exam(next)) d.setPositiveButton(t("Ver la senda"), (x, w) -> openTrail(next, SENDA));
        else if (next < Grade.COUNT) d.setPositiveButton(t("Jugar {0}", Logic.levelName(Grade.level(next))), (x, w) -> choose(Grade.level(next)));
        if (Wisdom.gift(level)) d.setNeutralButton(t("Ver mi regalo"), (x, w) -> {
            trail = level;
            trailFrom = SENDA;
            show(SCROLL);
        });
        d.setNegativeButton(t(next == Grade.COUNT ? "Cerrar" : "Ahora no"), null).show();
    }

    /** Los grados, qué significan y cómo se consiguen. */
    private void grades(LinearLayout b) {
        LinearLayout card = section(b, "Grados");
        for (int r = 0; r * 3 < Grade.COUNT; r++) {
            LinearLayout row = box(false);
            for (int k = 0; k < 3; k++) {
                int l = r * 3 + k;
                if (l >= Grade.COUNT) { row.addView(new View(this), lp(0, 0, 1)); continue; }
                boolean ok = store.earned(l);
                LinearLayout cell = box(true);
                cell.addView(badge(l, true), lp(MATCH, dp(100), 0));
                cell.addView(centered(text(l == 0 ? "Cualquier nivel" : l == Grade.KYU ? "Retos" : Logic.LEVELS[Grade.level(l)], 13, pal.text, true)), lpm(MATCH, WRAP, 0, 4, 0, 0));
                cell.addView(centered(text(ok ? "Conseguido" : Math.min(store.toward(l), Grade.need(l)) + " / " + Grade.need(l), 12,
                        ok ? pal.accent : pal.muted, ok)), lp(MATCH, WRAP, 0));
                cell.setContentDescription((l == 0 ? t("Cualquier nivel") : l == Grade.KYU ? t("Retos") : Logic.levelName(Grade.level(l))) + ", " + gradeState(l));
                cell.setFocusable(true);
                if (ok) cell.setOnClickListener(v -> { sounds.play(Sounds.CLICK); congratulate(l); });
                else cell.setOnClickListener(v -> { sounds.play(Sounds.CLICK); openTrail(l, STATS); });
                for (int i = 1; i < 3; i++) cell.getChildAt(i).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(cell, lp(0, MATCH, 1));
            }
            card.addView(row, lpm(MATCH, WRAP, 0, 4, 0, 10));
        }
        note(card, "Los grados se ganan en orden: Mukyū, con cualquier sudoku; Kyū, con lecciones y retos, y los demás, con sudokus de su nivel sin errores ni ayudas. Toca un grado para ver qué significa o cómo conseguirlo.");
        note(card, "Mukyū significa «sin grado» y es el cinturón blanco, el de quien empieza. Kyū es el verde y, desde Shodan, el negro. Shodan significa «primer grado»: no es la meta, sino el comienzo.");
        card.addView(text("Grados simbólicos del juego; no equivalen a grados de ningún arte marcial.", 13, pal.muted, false),
                lpm(MATCH, WRAP, 0, 2, 0, 0));
    }

    /** Abre un nivel. Si tiene una partida a medias, deja elegir entre seguirla o empezar otra. */
    private void choose(int level) { start(level, () -> store.newGame(level)); }

    private void start(int level, Supplier<Game> fresh) {
        Game old = store.pending(level) ? store.saved(level) : null;
        if (old == null) { open(fresh.get()); return; }
        dialog(t("Partida a medias") + " · " + Logic.levelName(level),
                "Si empiezas otra, perderás esta y tu racha en este nivel.")
                .setPositiveButton(t("Continuar"), (d, w) -> open(old))
                .setNegativeButton(t("Empezar otra"), (d, w) -> {
                    store.abandoned(old);
                    open(fresh.get());
                })
                .setNeutralButton(t("Cancelar"), null).show();
    }

    private void open(Game g) {
        fresh(g);
        store.save(g);
        if (!g.started) sounds.play(Sounds.NEW_GAME);
        show(GAME);
    }

    /** Abre el tablero de una lección en la pantalla de juego. */
    void duel(Duel d, Game g) {
        duel = d;
        practice(g);
    }

    /** Si la partida abierta es un ejercicio de manejo. */
    private boolean lesson() { return game.practice && duel == null; }

    private void sakkiTick() {
        if (screen != GAME) return;
        boolean changed = duel.sakki.tick();
        if (!duel.running()) { if (changed) sakkiOver(); }
        else if (changed) board.invalidate();
        else if (duel.sakki.dodged && countdown != null) countdown.setText(duel.time());
    }

    private void sakkiOver() {
        selected = -1;
        activeDigit = 0;
        multi = null;
        marking = false;
        duel.finish();
        fillControls();
        refresh();
    }

    private void dodge() {
        if (duel.sakki.dodged) { toast("Ya has esquivado el ataque: termina el sudoku"); return; }
        if (selected < 0 || game.given(selected) || game.val[selected] == 0) { toast("Toca primero el número tuyo que crees que ha cambiado"); return; }
        duel.sakki.dodge(selected);
        if (!duel.running()) { sakkiOver(); return; }
        sounds.play(Sounds.PERFECT);
        selected = -1;
        fillControls();
        refresh();
    }

    void practice(Game g) {
        if (game != null) store.save(game);
        fresh(g);
        show(GAME);
    }

    private void fresh(Game g) {
        game = g;
        review = null;
        paused = pencil = hintOpen = record = trophy = false;
        grade = fact = -1;
        selected = -1;
        activeDigit = 0;
        multi = null;
        marking = false;
    }

    // ---- Senda del Sudoku ----

    /** Los grados en orden, cada uno con su senda, y el acceso a todas las lecciones. */
    private View senda() {
        LinearLayout b = box(true);
        int next = rank() + 1;
        if (Store.TESTING) b.addView(text("Modo de prueba: todo está desbloqueado y los exámenes no cuentan.", 15, pal.accent, true), lpm(MATCH, WRAP, 4, 0, 4, 10));
        b.addView(text("Cada grado tiene su senda. Recórrelas en orden, desde Mukyū hasta Jūgodan. A partir de Kyū, los sudokus solo cuentan sin errores ni ayudas.", 15, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 10));
        for (int i = 0; i < Grade.COUNT; i++) {
            int l = i;
            boolean ok = store.earned(l);
            LinearLayout r = box(false);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(12), dp(9), dp(16), dp(9));
            background(r, pal.surface, 14);
            if (l == next) {
                GradientDrawable ring = new GradientDrawable();
                ring.setCornerRadius(dp(14));
                ring.setStroke(dp(2), pal.accent);
                r.setForeground(ring);
            }
            LinearLayout.LayoutParams p = lp(dp(42), dp(42), 0);
            p.rightMargin = dp(12);
            r.addView(badge(l, false), p);
            LinearLayout w = box(true);
            w.addView(text(t("Senda de {0}", Grade.NAME[l]), 16, pal.text, true));
            w.addView(text(goal(l), 13, pal.muted, false));
            w.setPadding(0, 0, dp(10), 0);
            r.addView(w, lp(0, WRAP, 1));
            if (ok) r.addView(icon(R.drawable.ic_check, null, pal.accent, null), lp(dp(24), dp(24), 0));
            else if (locked(l)) r.addView(icon(R.drawable.ic_lock, null, pal.muted, null), lp(dp(24), dp(24), 0));
            else r.addView(text(Math.min(store.toward(l), Grade.need(l)) + " / " + Grade.need(l), 14, l == next ? pal.accent : pal.muted, l == next));
            r.setContentDescription(t("Senda de {0}", Grade.NAME[l]) + ", " + goal(l) + ", " + (locked(l) ? unlock(l) : gradeState(l)));
            if (locked(l)) r.setAlpha(.55f);
            r.setOnClickListener(v -> { sounds.play(Sounds.CLICK); openTrail(l, SENDA); });
            b.addView(r, lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
        b.addView(button(t("Todas las lecciones") + " · " + academy.progress(), false, () -> show(ACADEMY)), lpm(MATCH, WRAP, 0, 8, 0, 0));
        return page("Senda del Sudoku", () -> show(HOME), b);
    }

    /** Las sendas se abren de una en una: la primera pendiente es la última abierta. */
    boolean locked(int trail) { return !Store.TESTING && trail > rank() + 1; }

    /** Qué grado abre una senda. */
    String unlock(int trail) { return t("Se desbloquea con el grado {0}", Grade.NAME[trail - 1]); }

    /** Qué hay que hacer para ganar un grado. */
    private String goal(int l) {
        return l == 0 ? t("Completa un sudoku de cualquier nivel") : l == Grade.KYU ? t("Lecciones, retos y examen final")
                : !Grade.exam(l) ? t("Un sudoku {0} sin errores ni ayudas", Logic.levelName(Grade.level(l)))
                : Grade.lessons(l) > 0 ? t("{0} lecciones, {1} sudokus {2} y {3}", Grade.lessons(l), Grade.puzzles(l), Logic.levelName(Grade.level(l)), t(Exam.NOUN[Grade.trial(l)]))
                : Grade.puzzles(l) == 1 ? t("Un sudoku {0} y {1}", Logic.levelName(Grade.level(l)), t(Exam.NOUN[Grade.trial(l)]))
                : t("{0} sudokus {1} y {2}", Grade.puzzles(l), Logic.levelName(Grade.level(l)), t(Exam.NOUN[Grade.trial(l)]));
    }

    /** Vuelve a la última senda abierta. */
    void openTrail() { show(TRAIL); }

    View layout(String title, Runnable back, BoardView board, View panel) { return academy.layout(title, back, board, panel); }

    View bar(int done, int goal, boolean playing) { return academy.bar(done, goal, playing); }

    private void openTrail(int level, int from) {
        trail = level;
        trailFrom = from;
        show(TRAIL);
    }

    /** La senda de un grado: sus lecciones, lo que hay que completar y lo que se lleva hecho. */
    private View trail() {
        LinearLayout b = box(true);
        int l = trail, need = Grade.need(l), done = Math.min(store.toward(l), need), next = rank() + 1;
        boolean ok = store.earned(l), kyu = l == Grade.KYU;
        // Sudokus de su nivel, sin contar el examen final.
        int puzzles = Grade.puzzles(l), clean = l > Grade.KYU ? store.puzzles(l) : Math.min(puzzles, done);
        b.addView(badge(l, true), lpm(MATCH, dp(110), 0, 4, 0, 10));
        b.addView(centered(text(ok ? t("Grado conseguido") : Grade.exam(l) ? t("{0} de {1} retos completados", done, need) : goal(l), 17, ok ? pal.accent : pal.text, true)),
                lpm(MATCH, WRAP, 0, 0, 0, 8));
        if (!ok && need > 1) b.addView(academy.bar(done, need, false), lpm(MATCH, WRAP, 4, 0, 4, 6));
        if (!ok && l > next) b.addView(centered(text(t("Los grados se ganan en orden: ahora toca {0}", Grade.NAME[next]), 14, pal.muted, false)), lpm(MATCH, WRAP, 0, 4, 0, 0));
        b.addView(scrollRow(l), lpm(MATCH, WRAP, 0, 12, 0, 0));
        int[] range = Grade.TRAIL[l];
        if (l == Grade.SHODAN) skills(b, l, "Aprende a usar el tablero");
        if (range[0] < range[1]) heading(b, kyu ? "Aprende tres técnicas" : Grade.required(l) ? "Aprende cuatro técnicas" : "Lecciones para repasar");
        for (int i = range[0]; i < range[1]; i++) {
            int n = i;
            b.addView(academy.row(Lesson.ALL[i].name, store.num(Academy.key(i)), Academy.GOAL, l, () -> academy.open(n, TRAIL)), lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
        if (kyu) skills(b, l, "Aprende a jugar más rápido");
        else if (range[0] < range[1] && !Grade.required(l)) b.addView(text("Ya las aprendiste en la senda de Yondan. Repásalas cuando quieras.", 14, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 0));
        heading(b, l == 0 ? "Da el primer paso" : "Demuestra lo aprendido");
        if (kyu) {
            b.addView(academy.row("Fáciles sin errores ni ayudas", store.num(Store.key(0, "clean")), Grade.CLEAN, l, () -> choose(0)), lpm(MATCH, WRAP, 0, 0, 0, 8));
            b.addView(academy.row("Medio sin errores ni ayudas", store.num(Store.key(1, "clean")), Grade.MEDIUM, l, () -> choose(1)), lpm(MATCH, WRAP, 0, 0, 0, 8));
            b.addView(text("Solo cuentan los que completes sin equivocarte y sin usar Pista ni Auto.", 14, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 0));
        } else b.addView(academy.row(l == 0 ? "Fácil (recomendado)" : Logic.LEVELS[Grade.level(l)], ok ? puzzles : clean, puzzles, l, () -> choose(Grade.level(l))), lpm(MATCH, WRAP, 0, 0, 0, 8));
        if (Grade.follows(l)) b.addView(text(t("Cuenta el primero que completes sin equivocarte y sin usar Pista ni Auto después de ganar el grado {0}.", Grade.NAME[l - 1]), 14, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 0));
        else if (l > Grade.KYU) b.addView(text("Solo cuentan los que completes sin equivocarte y sin usar Pista ni Auto.", 14, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 0));
        if (Grade.exam(l)) {
            int e = Grade.trial(l);
            boolean ready = Store.TESTING || ok || store.ready(l);
            String when = kyu ? t("Se abre al completar las {0} lecciones, los {1} sudokus Fáciles y el Medio", Grade.lessons(l), Grade.CLEAN)
                    : Grade.lessons(l) > 0 ? t("Se abre al completar las {0} lecciones y los {1} sudokus {2}", Grade.lessons(l), puzzles, Logic.levelName(Grade.level(l)))
                    : puzzles == 1 ? t("Se abre al completar el sudoku {0}", Logic.levelName(Grade.level(l)))
                    : t("Se abre al completar los {0} sudokus {1}", puzzles, Logic.levelName(Grade.level(l)));
            heading(b, "Examen final");
            View r = academy.row(Exam.NAME[e], store.num(Exam.KEY[e]), Exam.GOAL[e], l, () -> {
                if (!ready) { toast(when); return; }
                exam = Exam.of(this, l);
                show(EXAM);
            });
            if (!ready) r.setAlpha(.55f);
            b.addView(r, lpm(MATCH, WRAP, 0, 0, 0, 8));
            b.addView(text(when + ".", 14, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 0));
        }
        if (l == 0) b.addView(text("Vale cualquier nivel, aunque te recomendamos empezar por Fácil.", 14, pal.muted, false), lpm(MATCH, WRAP, 4, 0, 4, 0));
        if (locked(l)) b.addView(text("Todos los niveles se pueden jugar desde el inicio, en «Partida nueva».", 14, pal.muted, false), lpm(MATCH, WRAP, 4, 8, 4, 0));
        for (int i = 1; i < Palette.GRADE.length; i++) if (Palette.GRADE[i] == l && !ok)
            b.addView(text(t("Este grado también desbloquea el tema {0}.", t(Palette.NAMES[i])), 14, pal.accent, true), lpm(MATCH, WRAP, 4, 12, 4, 0));
        if (ok) b.addView(button("Qué significa este grado", false, () -> congratulate(l)), lpm(MATCH, WRAP, 0, 12, 0, 0));
        return page(t("Senda de {0}", Grade.NAME[l]), () -> show(trailFrom), b);
    }

    /** Abre el pergamino de una senda. Los niveles se juegan desde el principio, así que está abierto aunque la senda no lo esté. */
    private View scrollRow(int l) {
        int[] n = Scroll.count(store, l);
        LinearLayout r = box(false);
        r.setMinimumHeight(dp(60));
        r.setPadding(dp(14), dp(8), dp(16), dp(8));
        background(r, pal.surface, 14);
        LinearLayout.LayoutParams p = lp(dp(28), dp(28), 0);
        p.rightMargin = dp(12);
        r.addView(icon(R.drawable.ic_scroll, null, pal.accent, null), p);
        LinearLayout w = box(true);
        w.addView(text("Pergamino de Sabiduría", 16, pal.text, true), lp(MATCH, WRAP, 0));
        w.addView(text(Wisdom.gift(l) ? "Un regalo al ganar este grado" : "Trofeos que ganas con partidas limpias", 13, pal.muted, false), lp(MATCH, WRAP, 0));
        w.setPadding(0, 0, dp(10), 0);
        r.addView(w, lp(0, WRAP, 1));
        r.addView(text(n[0] + " / " + n[1], 14, n[0] > 0 ? pal.accent : pal.muted, n[0] > 0));
        r.setContentDescription(t("Pergamino de Sabiduría") + ", " + t("{0} de {1}", n[0], n[1]));
        r.setOnClickListener(v -> { sounds.play(Sounds.CLICK); show(SCROLL); });
        return r;
    }

    /** Lecciones de manejo de una senda. */
    private void skills(LinearLayout b, int l, String title) {
        heading(b, title);
        for (int i = Grade.SKILLS[l][0]; i < Grade.SKILLS[l][1]; i++) {
            int n = i;
            b.addView(academy.row(HowTo.NAME[i], store.num(HowTo.key(i)), Skill.STEPS, l, () -> howto.open(n, TRAIL)), lpm(MATCH, WRAP, 0, 0, 0, 8));
        }
    }

    private void heading(LinearLayout b, String s) { b.addView(text(s, 15, pal.muted, true), lpm(MATCH, WRAP, 4, 14, 0, 8)); }

    /** Al completar una lección: si con ella se gana un grado, felicita. */
    void award() {
        List<Integer> l = store.award();
        if (l.isEmpty()) return;
        sounds.play(Sounds.TROPHY);
        handler.postDelayed(() -> { if (!isFinishing()) congratulate(l.get(l.size() - 1)); }, 900);
    }

    // ---- Partida ----

    private View gameScreen() {
        if (!store.on(Store.HELPS) && !game.done) {
            // Sin su botón no habría forma de quitarlas.
            game.autoNotes = false;
            hintOpen = false;
        }
        board = new BoardView(this);
        board.game = game;
        board.pal = pal;
        board.onCell = this::tapCell;
        board.onDrag = this::dragCells;
        controls = new FrameLayout(this);

        LinearLayout bar = box(false);
        int b = dp(narrow() ? 38 : 48);
        bar.addView(icon(R.drawable.ic_back, "Volver", pal.text, this::leaveGame), lp(b, dp(48), 0));
        String title = duel != null ? t("Reto sakki") : lesson() ? t(howto.name()) : Logic.levelName(game.level);
        if (!game.daily.isEmpty()) {
            LocalDate d = LocalDate.parse(game.daily);
            title = d.getDayOfMonth() + " " + YearMonth.from(d).name().substring(0, 3) + " · " + title;
        }
        int rank = rank();
        if (rank >= 0 && !narrow()) {
            FrameLayout f = new FrameLayout(this);
            f.addView(badge(rank, false));
            f.setContentDescription(t("Tu grado: {0}", Grade.NAME[rank]));
            LinearLayout.LayoutParams p = lp(dp(28), dp(28), 0);
            p.rightMargin = dp(7);
            bar.addView(f, p);
        }
        TextView tt = text(title, narrow() ? 14 : lesson() ? 15 : game.daily.isEmpty() ? 18 : 16, pal.text, true);
        tt.setSingleLine();
        tt.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(tt, lp(0, WRAP, 1));
        clock = text("", narrow() ? 14 : 17, pal.text, false);
        clock.setFontFeatureSettings("tnum");
        if (duel != null) clock.setPadding(0, 0, dp(12), 0);
        bar.addView(clock);
        if (lesson()) {
            bar.addView(icon(R.drawable.ic_restart, "Reiniciar", pal.text, howto::deal), lp(b, dp(48), 0));
        } else if (!game.done && duel == null) {
            bar.addView(icon(paused ? R.drawable.ic_play : R.drawable.ic_pause, paused ? "Reanudar" : "Pausar",
                    pal.text, this::togglePause), lp(b, dp(48), 0));
            bar.addView(icon(R.drawable.ic_restart, "Reiniciar", pal.text, () -> confirm("¿Reiniciar la partida?",
                    "Se borrarán tus números, tus notas y el tiempo. Podrás deshacerlo hasta tu primera jugada.", "Reiniciar", () -> {
                        if (!game.untouched()) before = game.save();
                        game.restart();
                        open(game);
                    })), lp(b, dp(48), 0));
        }
        if (duel == null) bar.addView(icon(R.drawable.ic_settings, "Ajustes", pal.text, () -> {
            settingsFrom = GAME;
            show(SETTINGS);
        }), lp(b, dp(48), 0));

        frame = new FrameLayout(this);
        frame.addView(board, new FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER));
        if (paused) {
            LinearLayout l = box(true);
            l.addView(button("Reanudar", true, this::togglePause), lpm(MATCH, WRAP, 0, 0, 0, 10));
            TextView send = button("Compartir sudoku", false, () -> share(challenge()));
            background(send, pal.peer, 14);
            l.addView(send, lp(MATCH, WRAP, 0));
            frame.addView(l, new FrameLayout.LayoutParams(dp(200), WRAP, Gravity.CENTER));
        }

        task = box(true);
        LinearLayout l;
        if (landscape()) {
            l = box(false);
            LinearLayout side = box(true);
            side.addView(bar, lp(MATCH, dp(48), 0));
            side.addView(task, lpm(MATCH, WRAP, 12, 0, 12, 0));
            side.addView(controls, lp(MATCH, 0, 1));
            LinearLayout.LayoutParams bp = lp(WRAP, MATCH, 0);
            bp.setMargins(dp(10), dp(8), dp(10), dp(8));
            LinearLayout.LayoutParams sp = lp(0, MATCH, 1);
            if (store.on(Store.LEFTY)) { l.addView(side, sp); l.addView(frame, bp); }
            else { l.addView(frame, bp); l.addView(side, sp); }
        } else {
            l = box(true);
            l.addView(bar, lpm(MATCH, dp(52), 4, 2, 4, 2));
            l.addView(frame, lp(boardSize(), boardSize(), 0));
            l.addView(task, lpm(MATCH, WRAP, 12, 0, 12, 0));
            l.addView(controls, lpm(MATCH, 0, 0, 10, 0, 10));
            ((LinearLayout.LayoutParams) controls.getLayoutParams()).weight = 1;
        }
        fillControls();
        refresh();
        return l;
    }

    private void showClock() {
        if (lesson()) {
            clock.setText(t("{0} de {1}", howto.step + 1, Skill.STEPS));
            return;
        }
        boolean stopped = idle >= IDLE && !paused && !game.done;
        String time = time(game.seconds);
        clock.setText(!store.on(Store.TIMER) ? "" : stopped && !narrow() ? t("Parado {0}", time) : time);
        clock.setAlpha(stopped ? .5f : 1);
    }

    private int boardSize() {
        int h = getResources().getConfiguration().screenHeightDp;
        float part = compact() && (hintOpen || game.done) ? .42f : lesson() ? h < 680 ? .42f : .5f : h < 560 ? .49f : .56f;
        return Math.min(getResources().getDisplayMetrics().widthPixels - dp(12), (int) (dp(h) * part));
    }

    private void fillControls() {
        if (compact()) {
            frame.getLayoutParams().width = frame.getLayoutParams().height = boardSize();
            frame.requestLayout();
        }
        // Rehacer el panel no debe devolver el lector de pantalla al principio.
        Object tag = reader() ? focused(controls) : null;
        controls.removeAllViews();
        View v = duel != null && !duel.running() ? duel.panel() : lesson() && howto.finished ? practicePanel() : game.done ? wonPanel() : hintOpen ? hintPanel() : paused ? new View(this) : pad();
        controls.addView(v, new FrameLayout.LayoutParams(MATCH, MATCH));
        if (reader()) focus(controls, hintOpen || game.done ? "title" : tag);
    }

    private void refresh() {
        // Las acciones de un lector de pantalla no pasan por onUserInteraction.
        idle = 0;
        if (duel != null) duel.sakki.keep();
        showClock();
        fillTask();
        board.hidden = paused;
        board.selected = game.done ? -1 : selected;
        board.activeDigit = activeDigit;
        board.multi = game.done || paused ? null : multi;
        // Con un número fijado y sin notas, arrastrar no debe rellenar celdas sin querer.
        board.dragEnabled = !still() && (marking || activeDigit == 0 || pencil);
        board.showPeers = store.on(Store.PEERS) && activeDigit == 0;
        board.showSame = store.on(Store.SAME);
        board.showErrors = duel == null && store.on(Store.ERRORS);
        board.hint = hintOpen ? hint : null;
        board.errorCell = hintOpen ? hintError : duel != null && !duel.running() ? duel.sakki.target : -1;
        board.hintSolved = hintSecond;
        board.invalidate();
        if (still() || marking) return;
        paintKeys(game, activeDigit, pencil);
    }

    /** Cuenta de cada número en su tecla, la elegida y si se escriben notas. */
    void paintKeys(Game g, int chosen, boolean pencil) {
        for (int d = 1; d <= 9; d++) {
            int n = placed(g, d);
            // En el reto sakki la cuenta delataría qué número ha cambiado.
            boolean secret = g.practice && g != game || duel != null, all = n == 9 && !secret;
            keyCount[d].setText(secret ? "" : all ? "✓" : String.valueOf(n));
            boolean active = chosen == d;
            keys[d].setAlpha(active || !all ? 1 : .4f);
            // En modo notas las teclas van invertidas: fondo de color y número claro.
            background(keys[d], pencil ? pal.accent : active ? pal.same : pal.surface, 14);
            if (active) {
                GradientDrawable ring = new GradientDrawable();
                ring.setCornerRadius(dp(14));
                ring.setStroke(dp(3), pencil ? pal.text : pal.accent);
                keys[d].setForeground(ring);
            } else keys[d].setForeground(null);
            keyDigit[d].setTextColor(pencil ? pal.onAccent : pal.accent);
            keyCount[d].setTextColor(pencil ? pal.onAccent : pal.muted);
            keys[d].setContentDescription((secret ? String.valueOf(d) : t("{0}, {1} de 9 colocados", d, n)) + (active ? ", " + t(g == game ? "fijado" : "elegido") : ""));
        }
    }

    /**
     * Cuántas veces está ya puesto un número en su sitio. Si no se marcan los errores, cuenta todos los puestos:
     * dejar uno fuera delataría que está mal.
     */
    private int placed(int d) { return placed(game, d); }

    private int placed(Game game, int d) {
        if (!store.on(Store.ERRORS) || duel != null) return Math.min(9, game.count(d));
        int n = 0;
        for (int i = 0; i < 81; i++) if (game.val[i] == d && !game.wrong(i)) n++;
        return n;
    }

    /** Si ahora no se puede jugar en el tablero. */
    private boolean still() { return paused || game.done || hintOpen || duel != null && !duel.running() || lesson() && howto.finished; }

    /** Tras reiniciar, ofrece recuperar la partida anterior mientras no se juegue en la nueva. */
    private void restarted() {
        if (before == null || paused) return;
        Game old = Game.load(before);
        if (old == null || !old.daily.equals(game.daily) || old.level != game.level || !Arrays.equals(old.puzzle, game.puzzle)) return;
        if (game.done || !game.untouched()) { before = null; return; }
        LinearLayout r = box(false);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(14), 0, dp(4), 0);
        background(r, pal.surface, 14);
        TextView m = text("Partida reiniciada", narrow() ? 14 : 15, pal.text, false);
        m.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        r.addView(m, lp(0, WRAP, 1));
        TextView u = centered(text("Deshacer", narrow() ? 14 : 15, pal.accent, true));
        u.setPadding(dp(14), 0, dp(14), 0);
        u.setContentDescription(t("Deshacer el reinicio"));
        u.setOnClickListener(v -> {
            before = null;
            open(old);
        });
        r.addView(u, lp(WRAP, dp(48), 0));
        task.addView(r, lpm(MATCH, WRAP, 0, 8, 0, 0));
    }

    /** En una lección de manejo, qué hay que hacer y el aviso de la última jugada. */
    private void fillTask() {
        task.removeAllViews();
        countdown = null;
        if (duel != null) {
            if (!duel.running() || !duel.sakki.dodged) return;
            countdown = centered(text(duel.time(), 30, pal.accent, true));
            task.addView(countdown, lpm(MATCH, WRAP, 0, 4, 0, 0));
            TextView m = centered(text("¡Esquivado! Termina el sudoku sin fallar.", 14, pal.text, false));
            m.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            task.addView(m, lp(MATCH, WRAP, 0));
            return;
        }
        if (!lesson()) { restarted(); return; }
        if (howto.finished) return;
        task.addView(text(howto.task(), narrow() ? 13 : 15, pal.text, false), lpm(MATCH, WRAP, 0, 8, 0, 0));
        if (howto.message == null) return;
        TextView m = text(howto.message, narrow() ? 13 : 14, pal.accent, true);
        m.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        task.addView(m, lpm(MATCH, WRAP, 0, 3, 0, 0));
    }

    /** Ejercicio de manejo terminado, en el sitio del teclado. */
    private View practicePanel() {
        boolean last = howto.step + 1 == Skill.STEPS;
        LinearLayout l = box(true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(20), 0, dp(20), 0);
        l.addView(icon(last ? R.drawable.ic_star : R.drawable.ic_check, null, pal.accent, null), lp(dp(48), dp(48), 0));
        l.addView(centered(text(last ? "Lección completada" : "¡Eso es!", 24, pal.text, true)));
        l.addView(centered(text(howto.praise(), 16, pal.muted, false)), lpm(MATCH, WRAP, 0, 6, 0, 14));
        l.addView(academy.bar(howto.step + 1, Skill.STEPS, false), lpm(MATCH, WRAP, 0, 0, 0, 18));
        l.addView(button(last ? "Terminar" : "Siguiente", true, howto::next), lp(MATCH, WRAP, 0));
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(l);
        return sv;
    }

    private void togglePause() {
        paused = !paused;
        hintOpen = false;
        store.save(game);
        show(GAME);
    }

    private View tool(int res, String label, boolean active, Runnable r) {
        LinearLayout l = box(true);
        l.setGravity(Gravity.CENTER);
        int color = active ? pal.onAccent : pal.text;
        l.addView(icon(res, null, color, null), lp(dp(28), dp(28), 0));
        int width = getResources().getConfiguration().screenWidthDp;
        TextView t = centered(text(label, narrow() ? 8 : width < 350 ? 8.5f : width < 400 ? 10 : 11, color, active));
        t.setSingleLine();
        l.addView(t);
        background(l, active ? pal.accent : 0, 12);
        l.setTag(label);
        l.setContentDescription(t(label) + (active ? ", " + t("activado") : ""));
        l.setOnClickListener(v -> { buzz(v); sounds.play(Sounds.CLICK); r.run(); });
        return l;
    }

    private static final String KEEP = "En este reto los números no se borran. Si crees que uno ha cambiado, tócalo y pulsa «Esquivar».";

    /** Si entre las celdas elegidas hay algún número del jugador. */
    private boolean holds() {
        for (int c : multi != null ? multi : selected >= 0 ? new int[]{selected} : new int[0]) if (!game.given(c) && game.val[c] != 0) return true;
        return false;
    }

    private View pad() {
        LinearLayout l = box(true);
        l.setPadding(dp(6), 0, dp(6), 0);
        LinearLayout tools = box(false);
        List<View> ts = new ArrayList<>(Arrays.asList(
            tool(R.drawable.ic_undo, "Deshacer", false, () -> {
                if (game.undo()) say(t("Deshecho"));
                if (marking) fillControls();
                changed();
            }),
            tool(R.drawable.ic_erase, "Borrar", false, () -> {
                if (duel != null && holds()) { toast(KEEP); return; }
                if (multi != null ? game.erase(multi) : selected >= 0 && game.erase(selected)) { sounds.play(Sounds.ERASE); changed(); }
            }),
            tool(R.drawable.ic_pencil, "Notas", pencil && !marking, () -> {
                // Con las marcas abiertas, vuelve al teclado para escribir notas.
                pencil = marking || !pencil;
                marking = false;
                sounds.play(Sounds.PENCIL);
                fillControls();
                refresh();
            }),
            tool(R.drawable.ic_marks, "Marcas", marking, () -> {
                marking = !marking;
                multi = null;
                fillControls();
                refresh();
            })));
        if (duel != null) ts.add(tool(R.drawable.ic_dodge, "Esquivar", false, this::dodge));
        else if (store.on(Store.HELPS)) {
            ts.add(tool(R.drawable.ic_bulb, "Pista", false, this::askHint));
            ts.add(tool(R.drawable.ic_wand, "Auto", game.autoNotes, () -> {
                game.toggleAuto();
                fillControls();
                changed();
            }));
        }
        // En una lección se ven todos los botones, pero solo sirven los que hacen falta.
        if (lesson()) for (int i = howto.marks() ? 4 : 3; i < ts.size(); i++) enabled(ts.get(i), false);
        for (View t : ts) {
            LinearLayout.LayoutParams p = lp(0, MATCH, 1);
            p.setMargins(dp(2), 0, dp(2), 0);
            tools.addView(t, p);
        }
        l.addView(tools, lp(MATCH, dp(56), 0));

        if (marking) {
            l.addView(marksPanel(), lpm(MATCH, 0, 0, 8, 0, 0));
            ((LinearLayout.LayoutParams) l.getChildAt(1).getLayoutParams()).weight = 1;
            return l;
        }
        View grid = keypad(compact() ? 5 : 3, this::tapDigit, d -> { told = false; hold(d); });
        l.addView(grid, lpm(MATCH, 0, 0, 8, 0, 0));
        ((LinearLayout.LayoutParams) grid.getLayoutParams()).weight = 1;
        return l;
    }

    /** Teclado del 1 al 9, el mismo en las partidas y en las lecciones. Lo pinta {@link #paintKeys}. */
    View keypad(int cols, IntConsumer tap, IntConsumer hold) {
        boolean small = cols > 3;
        LinearLayout grid = box(true);
        for (int first = 1; first <= 9; first += cols) {
            LinearLayout row = box(false);
            for (int d0 = first; d0 < first + cols; d0++) {
                if (d0 > 9) { row.addView(new View(this), lp(0, MATCH, 1)); continue; }
                int d = d0;
                FrameLayout k = new FrameLayout(this);
                keyDigit[d] = centered(text(String.valueOf(d), small ? 26 : 34, pal.accent, false));
                k.addView(keyDigit[d],
                        new FrameLayout.LayoutParams(MATCH, MATCH));
                keyCount[d] = text("", small ? 11 : 13, pal.muted, false);
                FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.END);
                cp.setMargins(0, dp(small ? 2 : 5), dp(small ? 6 : 10), 0);
                k.addView(keyCount[d], cp);
                keys[d] = k;
                k.setOnClickListener(v -> { buzz(v); tap.accept(d); });
                k.setHapticFeedbackEnabled(store.on(Store.HAPTIC));
                if (hold != null) k.setOnLongClickListener(v -> { hold.accept(d); return true; });
                LinearLayout.LayoutParams p = lp(0, MATCH, 1);
                p.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(k, p);
            }
            grid.addView(row, lp(MATCH, 0, 1));
        }
        return grid;
    }

    /** Colores y punto de control, en el sitio del teclado. */
    private View marksPanel() {
        LinearLayout b = box(true);
        b.setPadding(dp(10), 0, dp(10), 0);
        boolean point = lesson() && howto.checkpoint();
        if (!point) b.addView(text("Toca o arrastra por el tablero para colorear. Repite para quitar el color.", 14, pal.muted, false),
                lpm(MATCH, WRAP, 4, 2, 4, 6));
        LinearLayout row = box(false);
        for (int k = 1; k <= Game.COLORS; k++) {
            int n = k;
            View v = new View(this);
            GradientDrawable g = new GradientDrawable();
            g.setColor(pal.marker(k));
            g.setCornerRadius(dp(14));
            if (marker == k) g.setStroke(dp(3), pal.accent);
            v.setBackground(g);
            v.setTag("mark" + k);
            v.setContentDescription(t(Palette.MARK_NAMES[k - 1]) + (marker == k ? ", " + t("elegido") : ""));
            v.setOnClickListener(x -> { buzz(x); sounds.play(Sounds.CLICK); marker = n; fillControls(); });
            LinearLayout.LayoutParams p = lp(0, dp(48), 1);
            p.setMargins(dp(4), 0, dp(4), 0);
            row.addView(v, p);
        }
        if (!point) b.addView(row, lp(MATCH, WRAP, 0));
        if (!point) b.addView(enabled(button("Quitar todos los colores", false, () -> { if (game.clearColors()) marked(); }),
                game.painted()), lpm(MATCH, WRAP, 4, 8, 4, 0));

        b.addView(text(game.hasCheckpoint() ? "Punto de control guardado. Prueba lo que quieras y vuelve cuando haga falta."
                : "Punto de control: guarda el tablero antes de probar una idea.", 14, pal.muted, false),
                lpm(MATCH, WRAP, 4, 14, 4, 6));
        LinearLayout pair = box(false);
        LinearLayout.LayoutParams p1 = lp(0, WRAP, 1), p2 = lp(0, WRAP, 1);
        p1.setMargins(dp(4), 0, dp(4), 0);
        p2.setMargins(dp(4), 0, dp(4), 0);
        if (game.hasCheckpoint()) {
            pair.addView(button("Olvidarlo", false, () -> { game.dropCheckpoint(); marked(); }), p1);
            pair.addView(button("Volver al punto", true, () -> {
                if (game.backToCheckpoint() || lesson()) { sounds.play(Sounds.ERASE); if (lesson()) howto.back(); marked(); }
                else toast("El tablero ya está como en el punto guardado");
            }), p2);
        } else pair.addView(button("Guardar punto", true, () -> { game.setCheckpoint(); marked(); }), p1);
        b.addView(pair, lp(MATCH, WRAP, 0));
        ScrollView sv = new ScrollView(this);
        sv.addView(b);
        return sv;
    }

    private static View enabled(View v, boolean on) {
        v.setEnabled(on);
        v.setAlpha(on ? 1 : .4f);
        return v;
    }

    /** Tras cambiar marcas o punto de control. */
    private void marked() {
        store.save(game);
        fillControls();
        if (lesson()) changed(); else refresh();
    }

    private static TextView centered(TextView t) {
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void tapCell(int c) {
        if (still()) return;
        howto.message = null;
        multi = null;
        if (lesson() && howto.names(c)) {
            buzz(board);
            selected = c;
            changed();
            return;
        }
        if (marking) { paint(new int[]{c}); return; }
        buzz(board);
        sounds.play(Sounds.CELL);
        int v = game.val[c];
        if (activeDigit == 0) {
            // Tocar otra vez la celda elegida la suelta; con un lector de pantalla confundiría.
            selected = c == selected && !reader() ? -1 : c;
        } else {
            selected = c;
            boolean fix = v != 0 && !pencil && duel == null && store.on(Store.ERRORS) && game.wrong(c);
            if (!game.given(c) && (v == 0 || v == activeDigit && duel == null || fix)) {
                enter(c, activeDigit);
                if (!pencil && placed(activeDigit) == 9) release();
            } else activeDigit = v;
        }
        refresh();
    }

    private void paint(int[] cells) {
        if (lesson() && howto.checkpoint()) { howto.askPoint(); refresh(); return; }
        buzz(board);
        sounds.play(Sounds.NOTE);
        if (game.paint(cells, marker)) marked();
    }

    private void dragCells(int[] cells) {
        if (still()) return;
        howto.message = null;
        if (marking) { paint(cells); return; }
        buzz(board);
        if (activeDigit != 0) { noteAll(cells, activeDigit); return; }
        sounds.play(Sounds.CELL);
        multi = cells;
        selected = -1;
        refresh();
    }

    /** Con varias celdas, el número siempre es una nota: no puede repetirse en una línea. */
    private void noteAll(int[] cells, int d) {
        boolean before = game.started;
        if (!game.toggleNotes(cells, d)) { sounds.play(Sounds.BLOCKED); return; }
        sounds.play(Sounds.NOTE);
        if (!before) store.started(game);
        changed();
    }

    /** Fija el número para llenar casillas con un solo toque: sin celda elegida o con un toque largo. */
    private void hold(int d) {
        howto.message = null;
        if (lesson() && howto.drags()) {
            if (multi != null) noteAll(multi, d); else { howto.askDrag(); refresh(); }
            return;
        }
        if (!told) toast(t("{0} elegido: toca las celdas. Tócalo otra vez para soltarlo.", d));
        told = true;
        sounds.play(Sounds.HOLD);
        multi = null;
        activeDigit = d;
        refresh();
    }

    private void release() {
        activeDigit = 0;
        // Que el siguiente número no sustituya sin querer al último que se ha puesto.
        if (selected >= 0 && game.val[selected] != 0) selected = -1;
    }

    /** Lo que se toca primero decide: celda y número, o un número fijado y sus celdas. */
    private void tapDigit(int d) {
        howto.message = null;
        if (multi == null && activeDigit != d && (activeDigit != 0 || !writable(selected, d))) { hold(d); return; }
        sounds.play(Sounds.CLICK);
        if (multi != null) { noteAll(multi, d); return; }
        if (activeDigit != 0) release();
        else enter(selected, d);
        refresh();
    }

    /** Si tiene sentido escribir el número en la celda elegida. En una ya resuelta solo se admite el suyo, que la borra. */
    private boolean writable(int c, int d) {
        if (c < 0 || game.given(c)) return false;
        // En el reto sakki, aceptar otro número delataría cuál ha cambiado.
        if (duel != null) return game.val[c] == 0;
        return game.val[c] == 0 || game.val[c] == d || game.wrong(c) || !store.on(Store.ERRORS);
    }

    private void enter(int c, int d) {
        if (duel != null) {
            if (game.val[c] != 0) { toast(KEEP); return; }
            if (!pencil && game.solution[c] != d) {
                duel.sakki.miss();
                if (!duel.running()) { sakkiOver(); return; }
                sounds.play(Sounds.BLOCKED);
                toast(t("Ahí no va el {0}. Busca otra celda.", d) + " " + t(duel.sakki.spare() > 0 ? "Puedes fallar una vez más." : "El próximo error acaba la prueba."));
                return;
            }
        }
        if (lesson() && howto.stops(c, d, activeDigit != 0, pencil)) return;
        boolean before = game.started, erase = game.val[c] == d, ok;
        if (erase) ok = game.erase(c);
        else if (pencil) ok = game.toggleNote(c, d);
        else ok = game.place(c, d, store.on(Store.CLEAN));
        if (!ok) { sounds.play(Sounds.BLOCKED); return; }
        sounds.play(erase ? Sounds.ERASE : pencil ? Sounds.NOTE
                : game.wrong(c) && store.on(Store.ERRORS) ? Sounds.ERROR : Sounds.DIGIT);
        if (!before && game.started) store.started(game);
        if (duel != null && !pencil) duel.sakki.placed(c);
        if (!pencil && game.wrong(c) && store.on(Store.ERRORS) && store.on(Store.HAPTIC))
            board.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        changed();
        if (!game.done) say(board.describe(c));
        if (!erase && !pencil) celebrate(c);
    }

    /** Destello al completar fila, columna o bloque, y en todo el tablero al ganar. */
    private void celebrate(int c) {
        if (!store.on(Store.ANIM)) return;
        if (game.done) {
            boolean[] all = new boolean[81];
            Arrays.fill(all, true);
            board.flash(all, c, 1100);
            return;
        }
        // Si los errores no se marcan, el destello tampoco debe delatar si el número es correcto.
        if (game.wrong(c) && store.on(Store.ERRORS)) return;
        boolean[] cells = game.completed(c);
        for (boolean x : cells) if (x) { board.flash(cells, c, 650); return; }
    }

    private void changed() {
        if (duel != null) {
            if (duel.running()) refresh(); else sakkiOver();
            return;
        }
        if (lesson()) {
            if (howto.check()) {
                selected = -1;
                activeDigit = 0;
                multi = null;
                fillControls();
            }
            refresh();
            return;
        }
        if (game.done) {
            YearMonth m = game.daily.isEmpty() ? null : YearMonth.from(LocalDate.parse(game.daily));
            boolean had = m != null && store.month(m)[0] == m.lengthOfMonth();
            record = store.won(game);
            fact = store.wisdom(game);
            List<Integer> won = store.award();
            grade = won.isEmpty() ? -1 : won.get(won.size() - 1);
            trophy = m != null && !had && store.month(m)[0] == m.lengthOfMonth();
            sounds.play(trophy || grade >= 0 ? Sounds.TROPHY : game.mistakes + game.hints == 0 ? Sounds.PERFECT : Sounds.WIN);
            store.save(game);
            show(GAME);
            // Después del destello del tablero, para no taparlo.
            if (grade >= 0) handler.postDelayed(() -> {
                if (!isFinishing() && screen == GAME && game.done && grade >= 0) congratulate(grade);
            }, store.on(Store.ANIM) ? 1200 : 300);
            return;
        }
        if (game.full() && !store.on(Store.ERRORS)) {
            toast("El tablero está lleno, pero hay algún número incorrecto");
        }
        store.save(game);
        refresh();
    }

    // ---- Pistas ----

    private void askHint() {
        hintError = game.firstWrong();
        hint = hintError >= 0 ? null : game.hint();
        if (hint == null && hintError < 0) { toast("No encuentro un paso lógico desde aquí"); return; }
        boolean before = game.started;
        game.hints++;
        game.started = true;
        if (!before) store.started(game);
        hintOpen = true;
        multi = null;
        sounds.play(Sounds.HINT);
        store.save(game);
        hintSecond = false;
        fillControls();
        refresh();
    }

    private void closeHint() {
        hintOpen = false;
        fillControls();
        refresh();
    }

    private View hintPanel() {
        LinearLayout l = box(true);
        l.setPadding(dp(20), dp(12), dp(20), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(pal.surface);
        bg.setCornerRadius(dp(16));
        l.setBackground(bg);

        LinearLayout head = box(false);
        TextView name = text(hint == null ? "Hay un error" : hint.name, 20, pal.text, true);
        name.setTag("title");
        head.addView(name, lp(0, WRAP, 1));
        head.addView(icon(R.drawable.ic_close, "Cerrar pista", pal.muted, this::closeHint), lp(dp(44), dp(44), 0));
        l.addView(head, lp(MATCH, WRAP, 0));

        String msg = hint == null ? t("El número de la fila {0}, columna {1} no es correcto. Bórralo antes de seguir.",
                hintError / 9 + 1, hintError % 9 + 1)
                : hintSecond ? hint.why : hint.where;
        TextView body = text(msg, 17, pal.text, false);
        body.setLineSpacing(0, 1.15f);
        ScrollView sv = new ScrollView(this);
        sv.addView(body);
        l.addView(sv, lp(MATCH, 0, 1));

        LinearLayout row = box(false);
        LinearLayout.LayoutParams a = lp(0, WRAP, 1), b = lp(0, WRAP, 1);
        a.rightMargin = dp(5);
        b.leftMargin = dp(5);
        if (hint == null) {
            row.addView(button("Borrar número", true, () -> {
                game.erase(hintError);
                sounds.play(Sounds.ERASE);
                hintOpen = false;
                fillControls();
                changed();
            }), lp(0, WRAP, 1));
        } else if (!hintSecond) {
            row.addView(button("Ya lo veo", false, this::closeHint), a);
            row.addView(button("Explicar", true, () -> { hintSecond = true; fillControls(); refresh(); }), b);
        } else {
            row.addView(button("Atrás", false, () -> { hintSecond = false; fillControls(); refresh(); }), a);
            row.addView(button(hint.places() ? "Colocar" : "Descartar", true, () -> {
                game.applyHint(hint, store.on(Store.CLEAN));
                if (hint.places()) selected = hint.placeCell;
                sounds.play(hint.places() ? Sounds.DIGIT : Sounds.NOTE);
                hintOpen = false;
                fillControls();
                changed();
                if (hint.places()) {
                    if (!game.done) say(board.describe(hint.placeCell));
                    celebrate(hint.placeCell);
                }
            }), b);
        }
        l.addView(row, lpm(MATCH, WRAP, 0, 8, 0, 0));

        FrameLayout f = new FrameLayout(this);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(MATCH, MATCH);
        p.setMargins(dp(8), 0, dp(8), 0);
        f.addView(l, p);
        return f;
    }

    /** Botones del mismo ancho en una fila. */
    private LinearLayout row(TextView... buttons) {
        LinearLayout r = box(false);
        for (int i = 0; i < buttons.length; i++) {
            LinearLayout.LayoutParams p = lp(0, WRAP, 1);
            if (i > 0) p.leftMargin = dp(8);
            buttons[i].setPadding(dp(4), dp(8), dp(4), dp(8));
            buttons[i].setSingleLine();
            if (buttons.length > 2) buttons[i].setTextSize(14);
            r.addView(buttons[i], p);
        }
        return r;
    }

    // ---- Compartir ----

    static String streakText(int days) { return days == 1 ? t("Racha: 1 día") : t("Racha: {0} días", days); }

    /** Resultado de la partida terminada. El reto es igual para todos; de las demás se añade el código del sudoku. */
    private String result() {
        String s = game.daily.isEmpty() ? "Sudoku Nueve · " + Logic.levelName(game.level)
                : "Sudoku Nueve · " + t("Reto del {0}", date(LocalDate.parse(game.daily))) + " · " + Logic.levelName(game.level);
        s += "\n" + t("Tiempo {0}", time(game.seconds)) + " · " + (game.mistakes + game.hints == 0 ? t("sin errores ni pistas") + " ★"
                : t("Errores {0}", game.mistakes) + " · " + t("Pistas {0}", game.hints));
        if (game.daily.isEmpty()) return s + "\n" + t("¿Lo haces mejor? Ábrelo en la app con este código:") + "\n" + Code.write(game.level, game.puzzle);
        int days = store.streak().current;
        return days > 1 ? s + "\n" + streakText(days) : s;
    }

    /** El sudoku que se está jugando, para que otra persona lo juegue. */
    private String challenge() {
        return "Sudoku Nueve · " + Logic.levelName(game.level) + "\n" + t("Juega este sudoku: ábrelo en la app con este código:")
                + "\n" + Code.write(game.level, game.puzzle);
    }

    private void share(String s) {
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, s), t("Compartir")));
    }

    private void askCode() {
        AlertDialog.Builder d = dialog("Abrir un sudoku compartido", "Pega el mensaje o el código que te han enviado.");
        EditText e = new EditText(d.getContext());
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        e.setMaxLines(4);
        FrameLayout f = new FrameLayout(this);
        f.setPadding(dp(20), 0, dp(20), 0);
        f.addView(e);
        d.setView(f).setPositiveButton(t("Abrir"), (x, w) -> openCode(e.getText().toString()))
                .setNegativeButton(t("Cancelar"), null).show();
    }

    private void openCode(String s) {
        Game g = Code.find(s);
        if (g == null) {
            dialog("No hay ningún sudoku", "El texto no contiene un código válido de Sudoku Nueve.")
                    .setPositiveButton(t("Entendido"), null).show();
            return;
        }
        if (game != null) store.save(game);
        start(g.level, () -> g);
    }

    /** Qué ayudas se han usado en la partida. */
    private String helps() {
        boolean auto = game.auto == Game.USED;
        if (game.hints > 0) return t(auto ? "Ayudas usadas: Pista ({0}) y Auto" : "Ayudas usadas: Pista ({0})", game.hints);
        return t(auto ? "Ayudas usadas: Auto" : game.auto == Game.UNUSED ? "Sin usar ayudas" : "Sin pistas");
    }

    /** Qué aporta esta victoria al siguiente grado, o null si nada. */
    private String toward() {
        int next = rank() + 1;
        if (next == Grade.COUNT) return null;
        if (Grade.exam(next) && store.ready(next))
            return t("Solo te falta el examen final, en la senda de {0}", Grade.NAME[next]);
        if (game.level == Grade.level(next) || next == Grade.KYU && game.level == 0)
            return game.mistakes + game.hints == 0 && game.auto != Game.USED
                    ? t("{0} de {1} para el grado {2}", store.toward(next), Grade.need(next), Grade.NAME[next])
                    : t("Para el grado {0} solo cuentan las partidas sin errores ni ayudas", Grade.NAME[next]);
        return game.level > Grade.level(next) ? t("Los grados se ganan en orden: ahora toca {0}", Grade.NAME[next]) : null;
    }

    private View wonPanel() {
        LinearLayout l = box(true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(20), 0, dp(20), 0);
        boolean perfect = game.mistakes == 0 && game.hints == 0;
        if (trophy) {
            YearMonth m = YearMonth.from(LocalDate.parse(game.daily));
            l.addView(cup(m), lp(dp(compact() ? 62 : 104), dp(compact() ? 70 : 116), 0));
            TextView name = centered(text(t("Trofeo de {0}", m.name()), 24, pal.text, true));
            name.setTag("title");
            l.addView(name);
            if (grade >= 0) l.addView(centered(text(t("Nuevo grado: {0}", Grade.NAME[grade]), 17, pal.accent, true)));
        } else if (grade >= 0) {
            l.addView(badge(grade, true), lp(dp(compact() ? 70 : 110), dp(compact() ? 84 : 132), 0));
            TextView name = centered(text(t("Nuevo grado: {0}", Grade.NAME[grade]), 24, pal.text, true));
            name.setTag("title");
            l.addView(name);
            if (perfect) l.addView(centered(text("Perfecto", 17, pal.accent, true)));
        } else {
            l.addView(icon(perfect ? R.drawable.ic_star : R.drawable.ic_check, null, pal.accent, null), lp(dp(48), dp(48), 0));
            TextView name = centered(text(perfect ? "Perfecto" : "Completado", 26, pal.text, true));
            name.setTag("title");
            l.addView(name);
        }
        TextView t = centered(text(t("Tiempo {0}\nErrores {1}", time(game.seconds), game.mistakes) + "\n" + helps(), 17, pal.muted, false));
        l.addView(t, lpm(MATCH, WRAP, 0, 6, 0, record ? 6 : 18));
        if (record) l.addView(centered(text(t("Tu mejor tiempo en {0}", Logic.levelName(game.level)), 15, pal.accent, true)),
                lpm(MATCH, WRAP, 0, 0, 0, 18));
        String toward = grade >= 0 ? null : toward();
        if (toward != null) l.addView(centered(text(toward, 15, pal.accent, true)), lpm(MATCH, WRAP, 0, 0, 0, 18));
        int days = game.daily.isEmpty() ? 0 : store.streak().current;
        if (days > 1) l.addView(centered(text(streakText(days), 15, pal.accent, true)), lpm(MATCH, WRAP, 0, 0, 0, 18));
        if (fact >= 0) {
            LinearLayout k = box(true);
            k.setPadding(dp(16), dp(12), dp(16), dp(12));
            background(k, pal.surface, 14);
            k.addView(text("Trofeo de sabiduría", 14, pal.accent, true), lpm(MATCH, WRAP, 0, 0, 0, 4));
            k.addView(text(Wisdom.of(game.level)[fact], 16, pal.text, false));
            l.addView(k, lpm(MATCH, WRAP, 0, 0, 0, 18));
        }
        TextView analysis = button("Ver análisis", false, () -> show(REVIEW));
        if (game.daily.isEmpty()) {
            l.addView(button(t("Otra: {0}", Logic.levelName(game.level)), true, () -> open(store.newGame(game.level))),
                    lpm(MATCH, WRAP, 0, 0, 0, 10));
            l.addView(row(analysis, button("Compartir", false, () -> share(result())), button("Inicio", false, () -> show(HOME))),
                    lp(MATCH, WRAP, 0));
        } else {
            l.addView(trophy ? button("Ver trofeos", true, () -> openTrophies(DAILY))
                    : button("Ver calendario", true, () -> show(DAILY)), lpm(MATCH, WRAP, 0, 0, 0, 10));
            l.addView(row(analysis, button("Compartir", false, () -> share(result()))), lp(MATCH, WRAP, 0));
        }
        // Si no cabe, se desplaza.
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(l);
        return sv;
    }

    // ---- Análisis ----

    private View review() {
        LinearLayout b = box(true);
        if (review == null) {
            b.addView(centered(text("Analizando la partida…", 16, pal.muted, false)), lpm(MATCH, WRAP, 0, 40, 0, 0));
            Game g = game;
            // Los extremos pueden tardar un poco: se calcula aparte para no congelar la pantalla.
            new Thread(() -> {
                Review r = new Review(g);
                handler.post(() -> {
                    if (game != g || review != null) return;
                    review = r;
                    if (screen == REVIEW) show(REVIEW);
                });
            }).start();
            return page("Análisis", () -> show(GAME), b);
        }
        int l = game.level, won = store.num(Store.key(l, "won"));
        LinearLayout sum = section(b, Logic.LEVELS[l]);
        stat(sum, "Tu tiempo", time(game.seconds));
        if (won > 1) stat(sum, "Tu media en este nivel", time(store.num(Store.key(l, "time")) / won));
        stat(sum, "Errores", String.valueOf(game.mistakes));
        note(sum, helps());

        LinearLayout slow = section(b, "Dónde te frenaste");
        if (!review.timed) note(slow, "Esta partida se jugó antes de que la app apuntara tu ritmo. Lo verás en las próximas.");
        else if (review.stalls.isEmpty()) note(slow, "En ningún sitio: llevaste un ritmo constante.");
        for (int i = 0; i < review.stalls.size(); i++) {
            Review.Stall s = review.stalls.get(i);
            if (i > 0) {
                stat(slow, t("En {0} · {1}", time(s.from), t(s.step.name)), time(s.seconds));
                continue;
            }
            note(slow, t("Tu parón más largo duró {0} y empezó en {1}. El tablero pedía: {2}.",
                    time(s.seconds), time(s.from), t(s.step.name)));
            BoardView v = new BoardView(this);
            v.game = s.board;
            v.pal = pal;
            v.hint = s.step;
            v.hintSolved = true;
            v.setContentDescription(s.step.where + " " + s.step.why);
            slow.addView(v, lpm(MATCH, WRAP, 0, 4, 0, 8));
            note(slow, s.step.where + " " + s.step.why);
        }

        LinearLayout need = section(b, "Qué pedía este sudoku");
        if (review.needs.isEmpty()) note(need, "Solo colocar números, sin técnicas avanzadas.");
        for (Review.Need n : review.needs) stat(need, n.name, n.times == 1 ? "1 vez" : t("{0} veces", n.times));
        if (review.lesson >= 0) b.addView(button(t("Practicar") + " · " + t(Lesson.ALL[review.lesson].name), true,
                () -> academy.open(review.lesson, REVIEW)), lp(MATCH, WRAP, 0));
        return page("Análisis", () -> show(GAME), b);
    }

    /** Tarjeta con título. */
    private LinearLayout section(LinearLayout b, String title) {
        LinearLayout c = box(true);
        c.setPadding(dp(18), dp(14), dp(18), dp(14));
        background(c, pal.surface, 16);
        c.addView(text(title, 18, pal.text, true), lpm(MATCH, WRAP, 0, 0, 0, 6));
        b.addView(c, lpm(MATCH, WRAP, 0, 0, 0, 12));
        return c;
    }

    private void note(LinearLayout c, String s) {
        TextView t = text(s, 15, pal.text, false);
        t.setLineSpacing(0, 1.15f);
        c.addView(t, lpm(MATCH, WRAP, 0, 2, 0, 6));
    }

    // ---- Reto diario ----

    private View daily() {
        LinearLayout b = box(true);
        LocalDate now = LocalDate.now();
        b.addView(cup(month), lpm(dp(112), dp(124), 0, 0, 0, 6));
        LinearLayout head = box(false);
        head.addView(icon(R.drawable.ic_back, "Mes anterior", pal.text, () -> pickMonth(month.minusMonths(1))),
                lp(dp(48), dp(48), 0));
        head.addView(centered(text(title(month) + " " + month.getYear(),
                19, pal.text, true)), lp(0, WRAP, 1));
        ImageView next = icon(R.drawable.ic_back, "Mes siguiente", pal.text, () -> pickMonth(month.plusMonths(1)));
        next.setRotation(180);
        if (!month.isBefore(YearMonth.from(now))) next.setVisibility(View.INVISIBLE);
        head.addView(next, lp(dp(48), dp(48), 0));
        b.addView(head, lp(MATCH, WRAP, 0));

        LinearLayout names = box(false);
        for (String s : t("L M X J V S D").split(" "))
            names.addView(centered(text(s, 13, pal.muted, true)), lp(0, dp(30), 1));
        b.addView(names, lp(MATCH, WRAP, 0));

        int first = month.atDay(1).getDayOfWeek() - 1, len = month.lengthOfMonth(), done = 0;
        for (int i = 0; i < first + len; i += 7) {
            LinearLayout row = box(false);
            for (int k = i; k < i + 7; k++) {
                int n = k - first + 1;
                FrameLayout f = new FrameLayout(this);
                if (n >= 1 && n <= len) {
                    LocalDate d = month.atDay(n);
                    int st = store.dayState(d);
                    if (st > 0) done++;
                    boolean sel = d.equals(day), future = d.isAfter(now);
                    if (sel) background(f, pal.accent, 14);
                    int color = sel ? pal.onAccent : future ? pal.line : pal.text;
                    if (st > 0) f.addView(icon(st == 2 ? R.drawable.ic_star : R.drawable.ic_check, null,
                            sel ? pal.onAccent : pal.accent, null), new FrameLayout.LayoutParams(MATCH, MATCH));
                    else f.addView(centered(text("" + n, 16, color, sel)), new FrameLayout.LayoutParams(MATCH, MATCH));
                    f.setContentDescription(t("Día {0}", n) + (st == 2 ? ", " + t("perfecto") : st == 1 ? ", " + t("completado") : "")
                            + (sel ? ", " + t("elegido") : ""));
                    if (!future) f.setOnClickListener(v -> { sounds.play(Sounds.DAY); day = d; show(DAILY); });
                }
                row.addView(f, lp(0, dp(46), 1));
            }
            b.addView(row, lp(MATCH, WRAP, 0));
        }
        b.addView(centered(text(done == len ? "Mes completo: trofeo conseguido"
                        : t("{0} de {1} · complétalos todos para ganar el trofeo", done, len),
                15, pal.muted, done == len)), lpm(MATCH, WRAP, 0, 10, 0, 10));

        Streak streak = store.streak();
        if (streak.best > 0) b.addView(centered(text(streakText(streak.current) + " · " + t("la mejor, {0}", streak.best),
                16, pal.accent, true)), lpm(MATCH, WRAP, 0, 0, 0, 14));
        int st = store.dayState(day);
        b.addView(button(t(st > 0 ? "Ver el {0}" : "Jugar el {0}", date(day)) + " · "
                + Logic.levelName(Daily.level(day)),
                true, () -> open(store.daily(day))), lp(MATCH, WRAP, 0));
        b.addView(centered(text("Estrella: resuelto sin errores ni pistas", 13, pal.muted, false)),
                lpm(MATCH, WRAP, 0, 14, 0, 14));
        b.addView(button("Sala de trofeos", false, () -> openTrophies(DAILY)), lp(MATCH, WRAP, 0));
        return page("Reto diario", () -> show(HOME), b);
    }

    private void pickMonth(YearMonth m) {
        sounds.play(Sounds.PAGE);
        month = m;
        LocalDate now = LocalDate.now();
        day = m.equals(YearMonth.from(now)) ? now : m.atDay(1);
        show(DAILY);
    }

    // ---- Trofeos ----

    private static String title(YearMonth m) {
        String s = m.name();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private TrophyView cup(YearMonth m) {
        int[] n = store.month(m);
        int len = m.lengthOfMonth();
        TrophyView t = new TrophyView(this, pal, m.getMonthValue(), n[0], len, n[1] == len);
        t.setContentDescription(t("Trofeo de {0}", m.name()) + ", " + (n[0] < len ? t("{0} de {1}", n[0], len)
                : n[1] == len ? t("conseguido, mes perfecto") : t("conseguido")));
        return t;
    }

    private void openTrophies(int from) {
        trophiesFrom = from;
        year = from == HOME ? LocalDate.now().getYear() : month.getYear();
        sounds.play(Sounds.ROOM);
        show(TROPHIES);
    }

    private void pickYear(int y) {
        sounds.play(Sounds.PAGE);
        year = y;
        show(TROPHIES);
    }

    private View trophies() {
        LinearLayout b = box(true);
        YearMonth now = YearMonth.now();
        LinearLayout head = box(false);
        head.addView(icon(R.drawable.ic_back, "Año anterior", pal.text, () -> pickYear(year - 1)), lp(dp(48), dp(48), 0));
        head.addView(centered(text("" + year, 19, pal.text, true)), lp(0, WRAP, 1));
        ImageView next = icon(R.drawable.ic_back, "Año siguiente", pal.text, () -> pickYear(year + 1));
        next.setRotation(180);
        if (year >= now.getYear()) next.setVisibility(View.INVISIBLE);
        head.addView(next, lp(dp(48), dp(48), 0));
        b.addView(head, lp(MATCH, WRAP, 0));
        int won = 0;
        for (int r = 0; r < 4; r++) {
            LinearLayout row = box(false);
            for (int k = 1; k <= 3; k++) {
                YearMonth m = YearMonth.of(year, r * 3 + k);
                int n = store.month(m)[0], len = m.lengthOfMonth();
                if (n == len) won++;
                LinearLayout cell = box(true);
                cell.setPadding(dp(4), dp(10), dp(4), dp(8));
                background(cell, pal.surface, 14);
                cell.addView(cup(m), lp(MATCH, dp(92), 0));
                cell.addView(centered(text(title(m), 14, pal.text, true)));
                cell.addView(centered(text(n == len ? "Conseguido" : n + " / " + len, 13, n == len ? pal.accent : pal.muted, n == len)));
                if (m.isAfter(now)) cell.setAlpha(.5f);
                else cell.setOnClickListener(v -> pickMonth(m));
                LinearLayout.LayoutParams p = lp(0, WRAP, 1);
                p.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(cell, p);
            }
            b.addView(row, lp(MATCH, WRAP, 0));
        }
        b.addView(centered(text(t(won == 1 ? "{0} trofeo en {1}" : "{0} trofeos en {1}", won, year), 16, pal.text, true)),
                lpm(MATCH, WRAP, 0, 12, 0, 4));
        b.addView(centered(text("Completa todos los retos de un mes para ganar su trofeo. Si todos son perfectos, lleva una estrella.",
                13, pal.muted, false)), lp(MATCH, WRAP, 0));
        return page("Sala de trofeos", () -> show(trophiesFrom), b);
    }

    // ---- Estadísticas ----

    private View stats() {
        LinearLayout b = box(true);
        grades(b);
        boolean any = false;
        for (int l = 0; l < Logic.LEVELS.length; l++) {
            int played = store.num(Store.key(l, "played")), won = store.num(Store.key(l, "won"));
            if (played == 0) continue;
            any = true;
            LinearLayout card = section(b, Logic.LEVELS[l]);
            stat(card, "Ganadas", t("{0} de {1}", won, played));
            stat(card, "Sin errores ni pistas", "" + store.num(Store.key(l, "perfect")));
            int best = store.num(Store.key(l, "best"));
            stat(card, "Mejor tiempo sin pistas", best == 0 ? "—" : time(best));
            stat(card, "Tiempo medio", won == 0 ? "—" : time(store.num(Store.key(l, "time")) / won));
            stat(card, "Racha actual / mejor", store.num(Store.key(l, "streak")) + " / " + store.num(Store.key(l, "beststreak")));
            evolution(card, store.history(l));
        }
        if (!any) {
            b.addView(centered(text("Aquí verás tus tiempos y rachas cuando juegues tu primera partida.", 16, pal.muted, false)),
                    lpm(MATCH, WRAP, 0, 20, 0, 0));
        } else {
            b.addView(button("Borrar estadísticas", false, () -> confirm("¿Borrar las estadísticas?",
                    "No se puede deshacer. Los grados y el calendario de retos se conservan.", "Borrar",
                    () -> { store.resetStats(); show(STATS); })), lp(MATCH, WRAP, 0));
        }
        return page("Estadísticas", () -> show(HOME), b);
    }

    /** Gráfica de las últimas victorias y comparación de las cinco últimas con las cinco anteriores. */
    private void evolution(LinearLayout card, List<String> h) {
        int n = h.size();
        if (n == 0) return;
        if (n < 3) {
            card.addView(text(n == 2 ? "Con una victoria más verás aquí cómo evolucionan tus tiempos."
                    : "Con 2 victorias más verás aquí cómo evolucionan tus tiempos.", 13, pal.muted, false), lpm(MATCH, WRAP, 0, 6, 0, 0));
            return;
        }
        List<String> last = h.subList(Math.max(0, n - 20), n);
        int[] times = new int[last.size()];
        for (int i = 0; i < times.length; i++) times[i] = Integer.parseInt(last.get(i).substring(11));
        card.addView(text(t("Tus últimas {0} victorias", times.length), 15, pal.text, true), lpm(MATCH, WRAP, 0, 12, 0, 0));
        TextView label = text(point(last.get(times.length - 1)), 13, pal.muted, false);
        TimesView v = new TimesView(this, pal, times, i -> label.setText(point(last.get(i))));
        StringBuilder all = new StringBuilder(t("Tiempos, del más antiguo al más reciente:"));
        for (int t : times) all.append(' ').append(time(t)).append('.');
        v.setContentDescription(all);
        card.addView(label, lpm(MATCH, WRAP, 0, 2, 0, 4));
        card.addView(v, lp(MATCH, dp(130), 0));
        if (n < 10) return;
        int now = 0, before = 0;
        for (int i = 1; i <= 10; i++) {
            int t = Integer.parseInt(h.get(n - i).substring(11));
            if (i <= 5) now += t; else before += t;
        }
        int d = (before - now) / 5;
        note(card, d == 0 ? "Tus cinco últimas van al mismo ritmo que las cinco anteriores."
                : t(d > 0 ? "En tus cinco últimas tardas de media {0} menos que en las cinco anteriores."
                : "En tus cinco últimas tardas de media {0} más que en las cinco anteriores.", time(Math.abs(d))));
    }

    private static String date(LocalDate d) { return t("{0} de {1} ", d.getDayOfMonth(), YearMonth.from(d).name()).trim(); }

    private static String point(String win) {
        return date(LocalDate.parse(win.substring(0, 10))) + " · " + time(Integer.parseInt(win.substring(11)));
    }

    private void stat(LinearLayout card, String name, String value) {
        LinearLayout r = box(false);
        r.addView(text(name, 15, pal.muted, false), lp(0, WRAP, 1));
        r.addView(text(value, 16, pal.text, true));
        // El lector de pantalla dice el nombre y el valor juntos.
        r.setContentDescription(t(name) + ": " + t(value));
        for (int i = 0; i < 2; i++) r.getChildAt(i).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(r, lpm(MATCH, WRAP, 0, 4, 0, 4));
    }

    // ---- Ajustes ----

    private View settings() {
        LinearLayout b = box(true);
        String[][] opts = {
            {Store.AUTOTHEME, "Tema automático", "Cambia con el modo oscuro del teléfono"},
            {Store.ERRORS, "Marcar errores", "En rojo, comparando con la solución"},
            {Store.HELPS, "Habilitar ayudas: Pista y Auto", "Si las quitas, sus botones no salen en la partida"},
            {Store.PEERS, "Resaltar fila, columna y bloque", ""},
            {Store.SAME, "Resaltar números iguales", ""},
            {Store.CLEAN, "Limpiar notas al colocar", "Quita ese número de las celdas vecinas"},
            {Store.TIMER, "Mostrar tiempo", ""},
            {Store.SOUND, "Sonido", "Usa el volumen multimedia"},
            {Store.HAPTIC, "Vibración al tocar", ""},
            {Store.ANIM, "Animaciones", "Al completar filas, bloques y tableros"},
            {Store.LEFTY, "Modo zurdo", "Teclado a la izquierda en horizontal"},
        };
        // Sin un tema oscuro no hay nada que cambiar por la noche.
        boolean dark = store.unlocked(Palette.PLUM), auto = dark && store.on(Store.AUTOTHEME);
        if (!dark) opts[0][2] = t("Necesita un tema oscuro: el primero se desbloquea con {0}", Grade.NAME[Palette.GRADE[Palette.PLUM]]);
        for (String[] o : opts) {
            boolean off = o[0].equals(Store.AUTOTHEME) && !dark;
            LinearLayout r = box(false);
            r.setMinimumHeight(dp(58));
            LinearLayout t = box(true);
            t.addView(text(o[1], 16, pal.text, false), lp(MATCH, WRAP, 0));
            if (!o[2].isEmpty()) t.addView(text(o[2], 13, pal.muted, false), lp(MATCH, WRAP, 0));
            r.addView(t, lp(0, WRAP, 1));
            Switch s = new Switch(this);
            s.setChecked(!off && store.on(o[0]));
            s.setEnabled(!off);
            if (off) r.setAlpha(.5f);
            int[][] states = {{android.R.attr.state_checked}, {}};
            s.setThumbTintList(new ColorStateList(states, new int[]{pal.accent, pal.muted}));
            s.setTrackTintList(new ColorStateList(states, new int[]{pal.accent, pal.muted}));
            s.setContentDescription(t(o[1]) + (o[2].isEmpty() ? "" : ". " + t(o[2])));
            s.setOnCheckedChangeListener((v, c) -> {
                sounds.play(Sounds.TOGGLE);
                if (o[0].equals(Store.AUTOTHEME)) { store.autoTheme(c, night()); again(); } else store.set(o[0], c);
            });
            r.addView(s);
            if (!off) r.setOnClickListener(v -> s.toggle());
            // Para el lector de pantalla basta el interruptor, que ya lleva el texto.
            r.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            b.addView(r, lp(MATCH, WRAP, 0));
        }
        b.addView(text("Tema", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 18, 0, auto ? 2 : 8));
        if (auto) b.addView(text("Elige uno claro para el día y uno oscuro para la noche.", 13, pal.muted, false),
                lpm(MATCH, WRAP, 0, 0, 0, 8));
        LinearLayout row = box(false);
        for (int i = 0; i < Palette.NAMES.length; i++) {
            int n = i;
            Palette q = Palette.get(i);
            TextView t = centered(text(Palette.NAMES[i], 13, q.text, true));
            t.setSingleLine();
            GradientDrawable g = new GradientDrawable();
            g.setColor(q.surface);
            g.setCornerRadius(dp(14));
            boolean on = store.chosen(i);
            g.setStroke(dp(on ? 3 : 1), on ? pal.accent : q.line);
            t.setBackground(g);
            boolean open = store.unlocked(i);
            String how = open ? "" : t("Se desbloquea con el grado {0}", Grade.NAME[Palette.GRADE[i]]);
            t.setContentDescription(t(Palette.NAMES[i]) + (on ? ", " + t("elegido") : open ? "" : ", " + how));
            t.setOnClickListener(v -> {
                if (!open) { sounds.play(Sounds.BLOCKED); toast(how); return; }
                sounds.play(Sounds.CLICK);
                store.choose(n);
                again();
            });
            LinearLayout item = box(true);
            item.addView(t, lp(MATCH, dp(56), 0));
            if (!open) {
                t.setAlpha(.4f);
                TextView g2 = centered(text(Grade.NAME[Palette.GRADE[i]], 12, pal.muted, true));
                g2.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                item.addView(g2, lpm(MATCH, WRAP, 0, 4, 0, 0));
            }
            LinearLayout.LayoutParams p = lp(0, WRAP, 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            row.addView(item, p);
        }
        b.addView(row, lp(MATCH, WRAP, 0));
        if (!store.unlocked(Palette.NAMES.length - 1)) b.addView(text("Consigue nuevos grados para desbloquear más temas.", 13, pal.muted, false),
                lpm(MATCH, WRAP, 0, 8, 0, 0));
        b.addView(text("Idioma", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 24, 0, 8));
        LinearLayout langs = box(false);
        String lang = store.p.getString("lang", "");
        for (String[] o : new String[][]{{"", "Automático"}, {"es", "Español"}, {"en", "English"}}) {
            boolean on = lang.equals(o[0]);
            TextView t = button(o[1], on, () -> {
                store.p.edit().putString("lang", o[0]).apply();
                language();
                again();
            });
            t.setTextSize(14);
            t.setSingleLine();
            t.setPadding(dp(4), 0, dp(4), 0);
            if (on) t.setContentDescription(t(o[1]) + ", " + t("elegido"));
            LinearLayout.LayoutParams p = lp(0, dp(52), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            langs.addView(t, p);
        }
        b.addView(langs, lp(MATCH, WRAP, 0));

        if (Build.VERSION.SDK_INT >= 26 && AppWidgetManager.getInstance(this).isRequestPinAppWidgetSupported()) {
            b.addView(text("Widget", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 24, 0, 2));
            b.addView(text("El reto de hoy y tu racha, en la pantalla de inicio del teléfono.", 13, pal.muted, false),
                    lpm(MATCH, WRAP, 0, 0, 0, 8));
            b.addView(button("Añadir widget", false, () -> AppWidgetManager.getInstance(this)
                    .requestPinAppWidget(new ComponentName(this, Widget.class), null, null)), lp(MATCH, WRAP, 0));
        }

        b.addView(text("Copia de seguridad", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 24, 0, 2));
        b.addView(text("Guarda en un archivo tus partidas, estadísticas, grados, trofeos y ajustes, por ejemplo para pasarlos a otro teléfono.",
                13, pal.muted, false), lpm(MATCH, WRAP, 0, 0, 0, 8));
        LinearLayout copy = box(false);
        LinearLayout.LayoutParams c1 = lp(0, WRAP, 1), c2 = lp(0, WRAP, 1);
        c1.rightMargin = c2.leftMargin = dp(5);
        copy.addView(button("Guardar copia", false, () -> pickFile(SAVE_COPY)), c1);
        copy.addView(button("Restaurar", false, () -> pickFile(OPEN_COPY)), c2);
        b.addView(copy, lp(MATCH, WRAP, 0));

        b.addView(text("Créditos", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 24, 0, 8));
        b.addView(centered(text("Elaborado por Eduardo López", 16, pal.text, true)), lp(MATCH, WRAP, 0));
        b.addView(centered(text("Sudoku Nueve by Pata de Perro Software 2027.\nTodos los derechos reservados", 13, pal.muted, false)),
                lpm(MATCH, WRAP, 0, 4, 0, 16));
        LinearLayout page = (LinearLayout) page("Ajustes", () -> show(settingsFrom), b);
        settingsView = (ScrollView) page.getChildAt(1);
        return page;
    }

    /** Rehace los ajustes sin perder la posición. */
    private void again() {
        int y = settingsView.getScrollY();
        show(SETTINGS);
        settingsView.post(() -> settingsView.scrollTo(0, y));
    }

    // ---- Copia de seguridad ----

    private static final int SAVE_COPY = 1, OPEN_COPY = 2, MAX_COPY = 8 << 20;

    /** El archivo lo elige el usuario en el selector del sistema, así que no hace falta ningún permiso. */
    private void pickFile(int what) {
        Intent i = new Intent(what == SAVE_COPY ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType(what == SAVE_COPY ? "text/plain" : "*/*");
        if (what == SAVE_COPY) i.putExtra(Intent.EXTRA_TITLE, "Sudoku Nueve " + LocalDate.now() + ".txt");
        try {
            startActivityForResult(i, what);
        } catch (ActivityNotFoundException e) {
            toast("Este teléfono no tiene selector de archivos");
        }
    }

    @Override
    protected void onActivityResult(int what, int result, Intent i) {
        super.onActivityResult(what, result, i);
        if (result != RESULT_OK || i == null || i.getData() == null) return;
        if (what == SAVE_COPY) saveCopy(i.getData());
        else if (what == OPEN_COPY) openCopy(i.getData());
    }

    private void saveCopy(Uri file) {
        String text = Backup.write(store.p.getAll(), LocalDate.now());
        try {
            try (OutputStream out = getContentResolver().openOutputStream(file, "wt")) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
            }
            // Se vuelve a leer: una copia que no se puede abrir es peor que ninguna.
            toast(text.equals(readFile(file)) ? "Copia guardada" : "No se pudo guardar la copia");
        } catch (IOException | RuntimeException e) {
            toast("No se pudo guardar la copia");
        }
    }

    private String readFile(Uri file) throws IOException {
        try (InputStream in = getContentResolver().openInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[1 << 14];
            for (int n; (n = in.read(b)) > 0; ) {
                out.write(b, 0, n);
                if (out.size() > MAX_COPY) throw new IOException("Demasiado grande");
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private void openCopy(Uri file) {
        Backup copy = null;
        try {
            copy = Backup.read(readFile(file));
        } catch (IOException | RuntimeException e) {
            // Se avisa abajo, igual que si el contenido no vale.
        }
        if (copy == null) {
            dialog("No se puede restaurar", "El archivo no es una copia de Sudoku Nueve o está dañado. No se ha cambiado nada.")
                    .setPositiveButton(t("Entendido"), null).show();
            return;
        }
        Backup c = copy;
        confirm("¿Restaurar esta copia?", t("Es del {0} de {1}, con {2} partidas ganadas. Ahora tienes {3}. Se reemplazará todo lo que hay en la app.",
                date(c.date), c.date.getYear(), c.wins(), store.wins()), "Restaurar", () -> {
            boolean ok = store.restore(c);
            // La partida abierta era de los datos anteriores: no debe volver a guardarse encima.
            game = store.current();
            review = null;
            settingsFrom = HOME;
            language();
            show(SETTINGS);
            toast(ok ? "Copia restaurada" : "No se pudo restaurar la copia");
        });
    }
}
