package app.sudokunueve;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.LocalDate;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Step;
import app.sudokunueve.engine.YearMonth;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final int HOME = 0, GAME = 1, DAILY = 2, STATS = 3, SETTINGS = 4, TROPHIES = 5;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Store store;
    private Palette pal;
    private Sounds sounds;
    private FrameLayout root;
    private int screen = HOME, settingsFrom = HOME, trophiesFrom = HOME, year;

    private Game game;
    private boolean paused, pencil, record, trophy;
    private int selected = -1, activeDigit;
    private boolean hintOpen, hintSecond;
    private Step hint;
    private int hintError = -1;

    private BoardView board;
    private FrameLayout controls, frame;
    private TextView clock;
    private final TextView[] keyCount = new TextView[10], keyDigit = new TextView[10];
    private final View[] keys = new View[10];

    private LocalDate day = LocalDate.now();
    private YearMonth month = YearMonth.now();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (screen == GAME && !paused && game != null && !game.done) {
                game.seconds++;
                showClock();
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        sounds = new Sounds(this, store);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        root = new FrameLayout(this);
        setContentView(root);
        game = store.current();
        show(game != null && game.started && !game.done ? GAME : HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, 1000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
        sounds.stop();
        if (game != null) store.save(game);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sounds.release();
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        show(screen);
    }

    @Override
    public void onBackPressed() {
        if (screen == GAME && hintOpen) closeHint();
        else if (screen == SETTINGS) show(settingsFrom);
        else if (screen == GAME) leaveGame();
        else if (screen == TROPHIES) show(trophiesFrom);
        else if (screen != HOME) show(HOME);
        else super.onBackPressed();
    }

    private void leaveGame() {
        store.save(game);
        show(game.daily.isEmpty() ? HOME : DAILY);
    }

    // ---- Piezas de interfaz ----

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private boolean landscape() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    /** Pantallas bajas: teclado en dos filas y tablero más pequeño cuando hay un panel debajo. */
    private boolean compact() {
        return !landscape() && getResources().getConfiguration().screenHeightDp < 680;
    }

    /** Horizontal en un teléfono pequeño: queda poco ancho junto al tablero. */
    private boolean narrow() {
        return landscape() && getResources().getConfiguration().screenWidthDp < 720;
    }

    private LinearLayout box(boolean vertical) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        l.setGravity(vertical ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL);
        return l;
    }

    private static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    private LinearLayout.LayoutParams lpm(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private TextView text(String s, float sp, int color, boolean strong) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (strong) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private void background(View v, int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(radius));
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(pal.dark ? 0x33FFFFFF : 0x22000000), d, mask));
    }

    private TextView button(String s, boolean primary, Runnable r) {
        TextView t = text(s, 16, primary ? pal.onAccent : pal.accent, true);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(52));
        t.setPadding(dp(16), dp(8), dp(16), dp(8));
        background(t, primary ? pal.accent : pal.surface, 14);
        t.setOnClickListener(v -> { sounds.play(Sounds.CLICK); r.run(); });
        return t;
    }

    private ImageView icon(int res, String label, int color, Runnable r) {
        ImageView i = new ImageView(this);
        i.setImageResource(res);
        i.setImageTintList(ColorStateList.valueOf(color));
        i.setContentDescription(label);
        i.setScaleType(ImageView.ScaleType.CENTER);
        if (r != null) {
            background(i, 0, 24);
            i.setOnClickListener(v -> { sounds.play(Sounds.CLICK); r.run(); });
        }
        return i;
    }

    private static String time(int s) {
        return s >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
                : String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60);
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    private void buzz(View v) {
        if (store.on(Store.HAPTIC)) v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private void confirm(String title, String msg, String yes, Runnable r) {
        new AlertDialog.Builder(this, pal.dark ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(title).setMessage(msg)
                .setPositiveButton(yes, (d, w) -> r.run())
                .setNegativeButton("Cancelar", null).show();
    }

    // ---- Navegación ----

    private void show(int s) {
        screen = s;
        pal = Palette.get(store.num("theme"));
        getWindow().setStatusBarColor(pal.bg);
        // Antes de Android 8 los botones del sistema son siempre blancos.
        getWindow().setNavigationBarColor(Build.VERSION.SDK_INT < 26 && !pal.dark ? 0xFF000000 : pal.bg);
        root.setSystemUiVisibility(pal.dark ? 0
                : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root.setBackgroundColor(pal.bg);
        root.removeAllViews();
        root.setKeepScreenOn(s == GAME);
        View v = s == HOME ? home() : s == GAME ? gameScreen() : s == DAILY ? daily() : s == STATS ? stats()
                : s == TROPHIES ? trophies() : settings();
        root.addView(v, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    /** Pantalla con título y contenido desplazable. */
    private View page(String title, Runnable back, LinearLayout body) {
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
        TextView t = text("Sudoku Nueve", 34, pal.text, true);
        t.setGravity(Gravity.CENTER);
        b.addView(t, lpm(MATCH, WRAP, 0, 36, 0, 28));

        Game saved = store.current();
        if (saved != null && saved.started && !saved.done) {
            b.addView(button("Continuar · " + Logic.LEVELS[saved.level]
                    + (store.on(Store.TIMER) ? " · " + time(saved.seconds) : ""), true, () -> open(saved)),
                    lpm(MATCH, WRAP, 0, 0, 0, 24));
        }
        b.addView(text("Partida nueva", 15, pal.muted, true), lpm(MATCH, WRAP, 4, 0, 0, 8));
        for (int[] levels : new int[][]{{0, 1}, {2, 3}, {4, Logic.SPARSE}, {5, 6, 7}}) {
            LinearLayout row = box(false);
            for (int i = 0; i < levels.length; i++) {
                int level = levels[i];
                LinearLayout.LayoutParams p = lp(0, dp(58), 1);
                p.setMargins(i == 0 ? 0 : dp(5), 0, i == levels.length - 1 ? 0 : dp(5), 0);
                TextView n = button(Logic.LEVELS[level], false, () -> askNew(level));
                n.setPadding(dp(4), 0, dp(4), 0);
                n.setSingleLine();
                row.addView(n, p);
            }
            b.addView(row, lpm(MATCH, WRAP, 0, 0, 0, 10));
        }
        b.addView(text("I: algunas cadenas · II: muchas · III: varios muros", 13, pal.muted, false),
                lpm(MATCH, WRAP, 4, 0, 4, 0));
        LocalDate now = LocalDate.now();
        int st = store.dayState(now);
        TextView d = button("Reto de hoy · " + (st > 0 ? "completado" : Logic.LEVELS[Store.dailyLevel(now)]),
                false, () -> { day = LocalDate.now(); month = YearMonth.from(day); show(DAILY); });
        b.addView(d, lpm(MATCH, WRAP, 0, 18, 0, 10));
        LinearLayout pair = box(false);
        LinearLayout.LayoutParams p1 = lp(0, WRAP, 1), p2 = lp(0, WRAP, 1);
        p1.rightMargin = p2.leftMargin = dp(5);
        pair.addView(button("Estadísticas", false, () -> show(STATS)), p1);
        pair.addView(button("Trofeos", false, () -> openTrophies(HOME)), p2);
        b.addView(pair, lpm(MATCH, WRAP, 0, 0, 0, 10));
        b.addView(button("Ajustes", false, () -> { settingsFrom = HOME; show(SETTINGS); }), lp(MATCH, WRAP, 0));
        return scroll(b);
    }

    private void askNew(int level) {
        Game old = store.current();
        if (old == null || !old.started || old.done) { open(store.newGame(level)); return; }
        confirm("¿Empezar otra partida?", "Perderás la partida " + Logic.LEVELS[old.level]
                + " que tienes a medias y tu racha en ese nivel.", "Empezar", () -> {
            store.abandoned(old);
            open(store.newGame(level));
        });
    }

    private void open(Game g) {
        game = g;
        store.save(g);
        paused = pencil = hintOpen = record = trophy = false;
        selected = -1;
        activeDigit = 0;
        if (!g.started) sounds.play(Sounds.NEW_GAME);
        show(GAME);
    }

    // ---- Partida ----

    private View gameScreen() {
        board = new BoardView(this);
        board.game = game;
        board.pal = pal;
        board.onCell = this::tapCell;
        controls = new FrameLayout(this);

        LinearLayout bar = box(false);
        int b = dp(narrow() ? 38 : 48);
        bar.addView(icon(R.drawable.ic_back, "Volver", pal.text, this::leaveGame), lp(b, dp(48), 0));
        String title = Logic.LEVELS[game.level];
        if (!game.daily.isEmpty()) {
            LocalDate d = LocalDate.parse(game.daily);
            title = d.getDayOfMonth() + " " + YearMonth.from(d).name().substring(0, 3) + " · " + title;
        }
        TextView tt = text(title, narrow() ? 14 : 18, pal.text, true);
        tt.setSingleLine();
        tt.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(tt, lp(0, WRAP, 1));
        clock = text("", narrow() ? 14 : 17, pal.text, false);
        clock.setFontFeatureSettings("tnum");
        bar.addView(clock);
        if (!game.done) {
            bar.addView(icon(paused ? R.drawable.ic_play : R.drawable.ic_pause, paused ? "Reanudar" : "Pausar",
                    pal.text, this::togglePause), lp(b, dp(48), 0));
            bar.addView(icon(R.drawable.ic_restart, "Reiniciar", pal.text, () -> confirm("¿Reiniciar la partida?",
                    "Se borrarán tus números, tus notas y el tiempo.", "Reiniciar", () -> {
                        game.restart();
                        open(game);
                    })), lp(b, dp(48), 0));
        }
        bar.addView(icon(R.drawable.ic_settings, "Ajustes", pal.text, () -> {
            settingsFrom = GAME;
            show(SETTINGS);
        }), lp(b, dp(48), 0));

        frame = new FrameLayout(this);
        frame.addView(board, new FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER));
        if (paused) {
            TextView resume = button("Reanudar", true, this::togglePause);
            frame.addView(resume, new FrameLayout.LayoutParams(dp(180), WRAP, Gravity.CENTER));
        }

        LinearLayout l;
        if (landscape()) {
            l = box(false);
            LinearLayout side = box(true);
            side.addView(bar, lp(MATCH, dp(48), 0));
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
            l.addView(controls, lpm(MATCH, 0, 0, 10, 0, 10));
            ((LinearLayout.LayoutParams) controls.getLayoutParams()).weight = 1;
        }
        fillControls();
        refresh();
        return l;
    }

    private void showClock() { clock.setText(store.on(Store.TIMER) ? time(game.seconds) : ""); }

    private int boardSize() {
        int h = getResources().getConfiguration().screenHeightDp;
        float part = compact() && (hintOpen || game.done) ? .42f : h < 560 ? .49f : .56f;
        return Math.min(getResources().getDisplayMetrics().widthPixels - dp(12), (int) (dp(h) * part));
    }

    private void fillControls() {
        if (compact()) {
            frame.getLayoutParams().width = frame.getLayoutParams().height = boardSize();
            frame.requestLayout();
        }
        controls.removeAllViews();
        View v = game.done ? wonPanel() : hintOpen ? hintPanel() : paused ? new View(this) : pad();
        controls.addView(v, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    private void refresh() {
        showClock();
        board.hidden = paused;
        board.selected = game.done ? -1 : selected;
        board.activeDigit = activeDigit;
        board.showPeers = store.on(Store.PEERS) && !store.on(Store.QUICK) && activeDigit == 0;
        board.showSame = store.on(Store.SAME);
        board.showErrors = store.on(Store.ERRORS);
        board.hint = hintOpen ? hint : null;
        board.errorCell = hintOpen ? hintError : -1;
        board.hintSolved = hintSecond;
        board.invalidate();
        if (game.done || hintOpen || paused) return;
        for (int d = 1; d <= 9; d++) {
            int left = Math.max(0, 9 - game.count(d));
            keyCount[d].setText(left == 0 ? "✓" : String.valueOf(left));
            boolean active = activeDigit == d, held = activeDigit != 0 && !store.on(Store.QUICK);
            keys[d].setAlpha(active ? 1 : left == 0 || held ? .4f : 1);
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
            keys[d].setContentDescription(d + ", faltan " + left + (active ? ", fijado" : ""));
        }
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
        boolean small = getResources().getConfiguration().screenWidthDp < 350;
        TextView t = centered(text(label, narrow() ? 8.5f : small ? 10 : 12, color, active));
        t.setSingleLine();
        l.addView(t);
        background(l, active ? pal.accent : 0, 12);
        l.setContentDescription(label + (active ? ", activado" : ""));
        l.setOnClickListener(v -> { buzz(v); sounds.play(Sounds.CLICK); r.run(); });
        return l;
    }

    private View pad() {
        LinearLayout l = box(true);
        l.setPadding(dp(6), 0, dp(6), 0);
        LinearLayout tools = box(false);
        View[] ts = {
            tool(R.drawable.ic_undo, "Deshacer", false, () -> { game.undo(); changed(); }),
            tool(R.drawable.ic_erase, "Borrar", false, () -> {
                if (selected >= 0 && game.erase(selected)) { sounds.play(Sounds.ERASE); changed(); }
            }),
            tool(R.drawable.ic_pencil, "Notas", pencil, () -> {
                pencil = !pencil;
                sounds.play(Sounds.PENCIL);
                fillControls();
                refresh();
            }),
            tool(R.drawable.ic_wand, "Auto", game.autoNotes, () -> {
                game.autoNotes = !game.autoNotes;
                fillControls();
                changed();
            }),
            tool(R.drawable.ic_bolt, "Rápida", store.on(Store.QUICK), () -> {
                store.set(Store.QUICK, !store.on(Store.QUICK));
                activeDigit = 0;
                selected = -1;
                if (store.on(Store.QUICK)) toast("Elige un número y toca las celdas");
                fillControls();
                refresh();
            }),
            tool(R.drawable.ic_bulb, "Pista", false, this::askHint),
        };
        for (View t : ts) {
            LinearLayout.LayoutParams p = lp(0, MATCH, 1);
            p.setMargins(dp(2), 0, dp(2), 0);
            tools.addView(t, p);
        }
        l.addView(tools, lp(MATCH, dp(56), 0));

        LinearLayout grid = box(true);
        int cols = compact() ? 5 : 3;
        for (int first = 1; first <= 9; first += cols) {
            LinearLayout row = box(false);
            for (int d0 = first; d0 < first + cols; d0++) {
                if (d0 > 9) { row.addView(new View(this), lp(0, MATCH, 1)); continue; }
                int d = d0;
                FrameLayout k = new FrameLayout(this);
                keyDigit[d] = centered(text(String.valueOf(d), compact() ? 26 : 34, pal.accent, false));
                k.addView(keyDigit[d],
                        new FrameLayout.LayoutParams(MATCH, MATCH));
                keyCount[d] = text("", compact() ? 11 : 13, pal.muted, false);
                FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.END);
                cp.setMargins(0, dp(compact() ? 2 : 5), dp(compact() ? 6 : 10), 0);
                k.addView(keyCount[d], cp);
                keys[d] = k;
                k.setOnClickListener(v -> { buzz(v); tapDigit(d); });
                k.setHapticFeedbackEnabled(store.on(Store.HAPTIC));
                k.setOnLongClickListener(v -> { hold(d); return true; });
                LinearLayout.LayoutParams p = lp(0, MATCH, 1);
                p.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(k, p);
            }
            grid.addView(row, lp(MATCH, 0, 1));
        }
        l.addView(grid, lpm(MATCH, 0, 0, 8, 0, 0));
        ((LinearLayout.LayoutParams) grid.getLayoutParams()).weight = 1;
        return l;
    }

    private static TextView centered(TextView t) {
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void tapCell(int c) {
        if (paused || game.done || hintOpen) return;
        buzz(board);
        sounds.play(Sounds.CELL);
        boolean quick = store.on(Store.QUICK);
        if (activeDigit != 0 && !game.given(c)) {
            selected = c;
            // Con un número fijado solo se llenan casillas vacías; tocarlo otra vez lo quita.
            if (game.val[c] == 0 || game.val[c] == activeDigit || quick && !pencil) enter(c, activeDigit);
            if (!quick && !pencil && game.count(activeDigit) == 9) release();
        } else {
            selected = c;
            if (quick && game.val[c] != 0) activeDigit = game.val[c];
        }
        refresh();
    }

    /** Toque largo: fija el número para llenar casillas con un solo toque. */
    private void hold(int d) {
        sounds.play(Sounds.HOLD);
        activeDigit = d;
        refresh();
    }

    private void release() {
        activeDigit = 0;
        // Que el siguiente número no sustituya sin querer al último que se ha puesto.
        if (selected >= 0 && game.val[selected] != 0) selected = -1;
    }

    private void tapDigit(int d) {
        sounds.play(Sounds.CLICK);
        if (store.on(Store.QUICK)) activeDigit = activeDigit == d ? 0 : d;
        else if (activeDigit != 0) release();
        else if (selected < 0) toast("Primero toca una celda");
        else enter(selected, d);
        refresh();
    }

    private void enter(int c, int d) {
        boolean before = game.started, erase = game.val[c] == d, ok;
        if (erase) ok = game.erase(c);
        else if (pencil) ok = game.toggleNote(c, d);
        else ok = game.place(c, d, store.on(Store.CLEAN));
        if (!ok) { sounds.play(Sounds.BLOCKED); return; }
        sounds.play(erase ? Sounds.ERASE : pencil ? Sounds.NOTE
                : game.wrong(c) && store.on(Store.ERRORS) ? Sounds.ERROR : Sounds.DIGIT);
        if (!before && game.started) store.started(game);
        if (!pencil && game.wrong(c) && store.on(Store.ERRORS) && store.on(Store.HAPTIC))
            board.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        changed();
    }

    private void changed() {
        if (game.done) {
            YearMonth m = game.daily.isEmpty() ? null : YearMonth.from(LocalDate.parse(game.daily));
            boolean had = m != null && store.month(m)[0] == m.lengthOfMonth();
            record = store.won(game);
            trophy = m != null && !had && store.month(m)[0] == m.lengthOfMonth();
            sounds.play(trophy ? Sounds.TROPHY : game.mistakes + game.hints == 0 ? Sounds.PERFECT : Sounds.WIN);
            store.save(game);
            show(GAME);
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
        head.addView(text(hint == null ? "Hay un error" : hint.name, 20, pal.text, true), lp(0, WRAP, 1));
        head.addView(icon(R.drawable.ic_close, "Cerrar pista", pal.muted, this::closeHint), lp(dp(44), dp(44), 0));
        l.addView(head, lp(MATCH, WRAP, 0));

        String msg = hint == null ? "El número de la fila " + (hintError / 9 + 1) + ", columna " + (hintError % 9 + 1)
                + " no es correcto. Bórralo antes de seguir."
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
            }), b);
        }
        l.addView(row, lpm(MATCH, WRAP, 0, 8, 0, 0));

        FrameLayout f = new FrameLayout(this);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(MATCH, MATCH);
        p.setMargins(dp(8), 0, dp(8), 0);
        f.addView(l, p);
        return f;
    }

    private View wonPanel() {
        LinearLayout l = box(true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(20), 0, dp(20), 0);
        boolean perfect = game.mistakes == 0 && game.hints == 0;
        if (trophy) {
            YearMonth m = YearMonth.from(LocalDate.parse(game.daily));
            l.addView(cup(m), lp(dp(compact() ? 62 : 104), dp(compact() ? 70 : 116), 0));
            l.addView(centered(text("Trofeo de " + m.name(), 24, pal.text, true)));
        } else {
            l.addView(icon(perfect ? R.drawable.ic_star : R.drawable.ic_check, null, pal.accent, null), lp(dp(48), dp(48), 0));
            l.addView(centered(text(perfect ? "Perfecto" : "Completado", 26, pal.text, true)));
        }
        TextView t = centered(text("Tiempo " + time(game.seconds) + "\nErrores " + game.mistakes
                + "   ·   Pistas " + game.hints, 17, pal.muted, false));
        l.addView(t, lpm(MATCH, WRAP, 0, 6, 0, record ? 6 : 18));
        if (record) l.addView(centered(text("Tu mejor tiempo en " + Logic.LEVELS[game.level], 15, pal.accent, true)),
                lpm(MATCH, WRAP, 0, 0, 0, 18));
        if (game.daily.isEmpty()) {
            l.addView(button("Otra: " + Logic.LEVELS[game.level], true, () -> open(store.newGame(game.level))),
                    lpm(MATCH, WRAP, 0, 0, 0, 10));
            l.addView(button("Inicio", false, () -> show(HOME)), lp(MATCH, WRAP, 0));
        } else {
            l.addView(trophy ? button("Ver trofeos", true, () -> openTrophies(DAILY))
                    : button("Ver calendario", true, () -> show(DAILY)), lp(MATCH, WRAP, 0));
        }
        // Si no cabe, se desplaza.
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(l);
        return sv;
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
        for (String s : new String[]{"L", "M", "X", "J", "V", "S", "D"})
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
                    f.setContentDescription("Día " + n + (st == 2 ? ", perfecto" : st == 1 ? ", completado" : ""));
                    if (!future) f.setOnClickListener(v -> { sounds.play(Sounds.DAY); day = d; show(DAILY); });
                }
                row.addView(f, lp(0, dp(46), 1));
            }
            b.addView(row, lp(MATCH, WRAP, 0));
        }
        b.addView(centered(text(done == len ? "Mes completo: trofeo conseguido"
                        : done + " de " + len + " · complétalos todos para ganar el trofeo",
                15, pal.muted, done == len)), lpm(MATCH, WRAP, 0, 10, 0, 18));

        int st = store.dayState(day);
        b.addView(button((st > 0 ? "Ver el " : "Jugar el ") + day.getDayOfMonth() + " de "
                + YearMonth.from(day).name() + " · " + Logic.LEVELS[Store.dailyLevel(day)],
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
        t.setContentDescription("Trofeo de " + m.name() + (n[0] < len ? ", " + n[0] + " de " + len
                : n[1] == len ? ", conseguido, mes perfecto" : ", conseguido"));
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
        b.addView(centered(text(won + (won == 1 ? " trofeo" : " trofeos") + " en " + year, 16, pal.text, true)),
                lpm(MATCH, WRAP, 0, 12, 0, 4));
        b.addView(centered(text("Completa todos los retos de un mes para ganar su trofeo. Si todos son perfectos, lleva una estrella.",
                13, pal.muted, false)), lp(MATCH, WRAP, 0));
        return page("Sala de trofeos", () -> show(trophiesFrom), b);
    }

    // ---- Estadísticas ----

    private View stats() {
        LinearLayout b = box(true);
        boolean any = false;
        for (int l = 0; l < Logic.LEVELS.length; l++) {
            int played = store.num(Store.key(l, "played")), won = store.num(Store.key(l, "won"));
            if (played == 0) continue;
            any = true;
            LinearLayout card = box(true);
            card.setPadding(dp(18), dp(14), dp(18), dp(14));
            background(card, pal.surface, 16);
            card.addView(text(Logic.LEVELS[l], 18, pal.text, true), lpm(MATCH, WRAP, 0, 0, 0, 6));
            stat(card, "Ganadas", won + " de " + played);
            stat(card, "Sin errores ni pistas", "" + store.num(Store.key(l, "perfect")));
            stat(card, "Mejor tiempo", won == 0 ? "—" : time(store.num(Store.key(l, "best"))));
            stat(card, "Tiempo medio", won == 0 ? "—" : time(store.num(Store.key(l, "time")) / won));
            stat(card, "Racha actual / mejor", store.num(Store.key(l, "streak")) + " / " + store.num(Store.key(l, "beststreak")));
            b.addView(card, lpm(MATCH, WRAP, 0, 0, 0, 12));
        }
        if (!any) {
            b.addView(centered(text("Aquí verás tus tiempos y rachas cuando juegues tu primera partida.", 16, pal.muted, false)),
                    lpm(MATCH, WRAP, 0, 40, 0, 0));
        } else {
            b.addView(button("Borrar estadísticas", false, () -> confirm("¿Borrar las estadísticas?",
                    "No se puede deshacer. El calendario de retos se conserva.", "Borrar",
                    () -> { store.resetStats(); show(STATS); })), lp(MATCH, WRAP, 0));
        }
        return page("Estadísticas", () -> show(HOME), b);
    }

    private void stat(LinearLayout card, String name, String value) {
        LinearLayout r = box(false);
        r.addView(text(name, 15, pal.muted, false), lp(0, WRAP, 1));
        r.addView(text(value, 16, pal.text, true));
        card.addView(r, lpm(MATCH, WRAP, 0, 4, 0, 4));
    }

    // ---- Ajustes ----

    private View settings() {
        LinearLayout b = box(true);
        String[][] opts = {
            {Store.ERRORS, "Marcar errores", "En rojo, comparando con la solución"},
            {Store.PEERS, "Resaltar fila, columna y bloque", ""},
            {Store.SAME, "Resaltar números iguales", ""},
            {Store.CLEAN, "Limpiar notas al colocar", "Quita ese número de las celdas vecinas"},
            {Store.TIMER, "Mostrar tiempo", ""},
            {Store.SOUND, "Sonido", "Usa el volumen multimedia"},
            {Store.HAPTIC, "Vibración al tocar", ""},
            {Store.LEFTY, "Modo zurdo", "Teclado a la izquierda en horizontal"},
        };
        for (String[] o : opts) {
            LinearLayout r = box(false);
            r.setMinimumHeight(dp(58));
            LinearLayout t = box(true);
            t.addView(text(o[1], 16, pal.text, false), lp(MATCH, WRAP, 0));
            if (!o[2].isEmpty()) t.addView(text(o[2], 13, pal.muted, false), lp(MATCH, WRAP, 0));
            r.addView(t, lp(0, WRAP, 1));
            Switch s = new Switch(this);
            s.setChecked(store.on(o[0]));
            int[][] states = {{android.R.attr.state_checked}, {}};
            s.setThumbTintList(new ColorStateList(states, new int[]{pal.accent, pal.muted}));
            s.setTrackTintList(new ColorStateList(states, new int[]{pal.accent, pal.muted}));
            s.setContentDescription(o[1]);
            s.setOnCheckedChangeListener((v, c) -> { store.set(o[0], c); sounds.play(Sounds.TOGGLE); });
            r.addView(s);
            r.setOnClickListener(v -> s.toggle());
            b.addView(r, lp(MATCH, WRAP, 0));
        }
        b.addView(text("Tema", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 18, 0, 8));
        LinearLayout row = box(false);
        for (int i = 0; i < Palette.NAMES.length; i++) {
            int n = i;
            Palette q = Palette.get(i);
            TextView t = centered(text(Palette.NAMES[i], 13, q.text, true));
            t.setSingleLine();
            GradientDrawable g = new GradientDrawable();
            g.setColor(q.surface);
            g.setCornerRadius(dp(14));
            g.setStroke(dp(store.num("theme") == i ? 3 : 1), store.num("theme") == i ? pal.accent : q.line);
            t.setBackground(g);
            t.setOnClickListener(v -> { sounds.play(Sounds.CLICK); store.num("theme", n); show(SETTINGS); });
            LinearLayout.LayoutParams p = lp(0, dp(56), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            row.addView(t, p);
        }
        b.addView(row, lp(MATCH, WRAP, 0));
        b.addView(text("Créditos", 15, pal.muted, true), lpm(MATCH, WRAP, 0, 24, 0, 8));
        b.addView(centered(text("Elaborado por Eduardo López", 16, pal.text, true)), lp(MATCH, WRAP, 0));
        b.addView(centered(text("Sudoku Nueve by Pata de Perro Software 2027.\nTodos los derechos reservados", 13, pal.muted, false)),
                lpm(MATCH, WRAP, 0, 4, 0, 16));
        return page("Ajustes", () -> show(settingsFrom), b);
    }
}
