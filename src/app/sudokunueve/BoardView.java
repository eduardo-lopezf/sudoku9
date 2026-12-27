package app.sudokunueve;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.os.Bundle;

import static app.sudokunueve.engine.Tr.t;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Step;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Dibuja el tablero y avisa de la celda tocada. */
final class BoardView extends View {
    Game game;
    Palette pal;
    int selected = -1;
    /** Dígito resaltado (0 = el de la celda seleccionada). */
    int activeDigit;
    boolean showPeers, showSame, showErrors, hidden;
    Step hint;
    boolean hintSolved;
    int errorCell = -1;
    /** Celdas cuyo número se oculta, o null. */
    boolean[] veil;
    IntConsumer onCell;
    /** Si arrastrar elige varias celdas; se entregan a onDrag al soltar. */
    boolean dragEnabled;
    Consumer<int[]> onDrag;
    /** Celdas elegidas a la vez, o null. */
    int[] multi;
    /** Fila, columna o bloque sombreado, o null. */
    int[] zone;
    /** Muestra la celda elegida aunque se esté explicando un paso. */
    boolean pointing;
    /** No pinta en rojo las notas que chocan con un número. */
    boolean plainNotes;

    private final boolean[] dragged = new boolean[81];
    private int dragCount;
    private float downX, downY, lastX, lastY;

    /** Destello: celdas, origen de la onda y avance de 0 a 1. */
    private boolean[] flash;
    private int flashFrom;
    private float flashAt;
    private ValueAnimator animator;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Typeface regular = Typeface.create("sans-serif", Typeface.NORMAL);
    private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    BoardView(Context c) {
        super(c);
        setContentDescription(t("Tablero de sudoku"));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    @Override
    protected void onMeasure(int w, int h) {
        int size = MeasureSpec.getSize(w);
        if (MeasureSpec.getMode(h) != MeasureSpec.UNSPECIFIED) size = Math.min(size, MeasureSpec.getSize(h));
        setMeasuredDimension(size, size);
    }

    private static boolean has(int[] a, int x) {
        for (int y : a) if (x == y) return true;
        return false;
    }

    @Override
    protected void onDraw(Canvas cv) {
        float dp = getResources().getDisplayMetrics().density, pad = 2 * dp;
        float size = getWidth() - 2 * pad, cell = size / 9;
        cv.translate(pad, pad);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(pal.surface);
        cv.drawRect(0, 0, size, size, paint);

        if (!hidden) {
            int[] notes = hint != null && !hint.places() ? game.hintCandidates() : game.notes();
            int digit = activeDigit != 0 ? activeDigit : selected >= 0 ? game.val[selected] : 0;
            for (int i = 0; i < 81; i++) {
                rect.set(Grid.col(i) * cell, Grid.row(i) * cell, (Grid.col(i) + 1) * cell, (Grid.row(i) + 1) * cell);
                int color = background(i, digit);
                if (color != 0) {
                    paint.setColor(color);
                    cv.drawRect(rect, paint);
                }
                if (game.color[i] != 0 && hint == null) {
                    // Deja ver alrededor el resaltado de la celda.
                    paint.setColor(pal.marker(game.color[i]));
                    float in = 3 * dp;
                    cv.drawRoundRect(rect.left + in, rect.top + in, rect.right - in, rect.bottom - in, in, in, paint);
                }
                if (hint == null && (dragCount > 1 ? dragged[i] : multi != null && has(multi, i))) {
                    paint.setColor(pal.accent & 0xFFFFFF | 0x40000000);
                    cv.drawRect(rect, paint);
                }
                if (flash != null && flash[i]) {
                    paint.setColor(pal.accent & 0xFFFFFF | flashAlpha(i) << 24);
                    cv.drawRect(rect, paint);
                }
                int v = game.val[i];
                boolean preview = hint != null && hintSolved && hint.placeCell == i;
                if (veil != null && veil[i]) {
                    paint.setColor(pal.muted);
                    cv.drawCircle(rect.centerX(), rect.centerY(), 2.5f * dp, paint);
                } else if (v != 0 || preview) {
                    paint.setTypeface(game.given(i) ? medium : regular);
                    paint.setTextSize(cell * 0.66f);
                    boolean bad = v != 0 && game.wrong(i) && (showErrors || errorCell == i);
                    paint.setColor(bad ? pal.error : game.given(i) ? pal.text : pal.accent);
                    text(cv, preview ? hint.placeDigit : v, rect.centerX(), rect.centerY());
                    if (bad) {
                        paint.setStrokeWidth(2 * dp);
                        cv.drawLine(rect.left + cell * .28f, rect.bottom - cell * .1f,
                                rect.right - cell * .28f, rect.bottom - cell * .1f, paint);
                    }
                } else {
                    drawNotes(cv, i, notes[i], digit, cell);
                }
            }
        }
        drawLines(cv, size, cell, dp);
        if (!hidden && selected >= 0 && (hint == null || pointing) && multi == null && dragCount < 2) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f * dp);
            paint.setColor(pal.accent);
            float x = Grid.col(selected) * cell, y = Grid.row(selected) * cell;
            cv.drawRect(x + dp, y + dp, x + cell - dp, y + cell - dp, paint);
        }
    }

    /** Onda breve sobre esas celdas, desde la última jugada. */
    void flash(boolean[] cells, int from, int millis) {
        if (animator != null) animator.cancel();
        flash = cells;
        flashFrom = from;
        flashAt = 0;
        animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(millis);
        animator.addUpdateListener(a -> {
            flashAt = (float) a.getAnimatedValue();
            if (flashAt >= 1) flash = null;
            invalidate();
        });
        animator.start();
    }

    /** Evita que arrastrar desde el borde se tome por el gesto de volver. Android solo lo concede en 200 dp de alto. */
    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (Build.VERSION.SDK_INT >= 29 && onDrag != null)
            setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, r - l, b - t)));
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) animator.cancel();
    }

    private int flashAlpha(int i) {
        float dist = Math.max(Math.abs(Grid.row(i) - Grid.row(flashFrom)), Math.abs(Grid.col(i) - Grid.col(flashFrom))) / 8f;
        // Cada celda dura la mitad del tiempo y empieza más tarde cuanto más lejos está.
        float t = (flashAt - dist * .5f) * 2;
        return t <= 0 || t >= 1 ? 0 : (int) (150 * Math.sin(Math.PI * t));
    }

    /** Número que tomaría la celda en la suposición que se está explicando, o 0. */
    private int trialDigit(int i) {
        if (hint == null || !hint.trial || !hintSolved) return 0;
        for (int x : hint.chain) if (x / 10 == i) return x % 10;
        return 0;
    }

    private int background(int i, int digit) {
        if (errorCell == i) return pal.mark;
        if (trialDigit(i) != 0 && !has(hint.cells, i)) return pal.same;
        if (hint != null) return has(hint.cells, i) && (hintSolved || !hint.revealing) ? pal.mark : has(hint.context, i) ? pal.peer : 0;
        if (showSame && digit != 0 && game.val[i] == digit) return pal.same;
        if (zone != null && has(zone, i)) return pal.peer;
        // Con una zona sombreada, las de la celda elegida se confundirían con ella.
        if (showPeers && zone == null && selected >= 0 && selected != i && Grid.sees(selected, i)) return pal.peer;
        return 0;
    }

    private void drawNotes(Canvas cv, int i, int mask, int digit, float cell) {
        float third = cell / 3;
        paint.setTextSize(cell * 0.29f);
        for (int d = 1; d <= 9; d++) {
            if ((mask & Grid.bit(d)) == 0) continue;
            float cx = rect.left + ((d - 1) % 3 + .5f) * third * .94f + cell * .03f;
            float cy = rect.top + ((d - 1) / 3 + .5f) * third * .94f + cell * .03f;
            boolean gone = hint != null && hintSolved && hint.elim != null && (hint.elim[i] & Grid.bit(d)) != 0;
            boolean star = trialDigit(i) == d || (hint != null ? has(hint.cells, i) && (hint.digits & Grid.bit(d)) != 0
                    : showSame && d == digit);
            paint.setTypeface(gone || star ? medium : regular);
            boolean clash = hint == null && !plainNotes && game.clashes(i, d);
            paint.setColor(gone || clash ? pal.error : star ? pal.text : pal.muted);
            text(cv, d, cx, cy);
            if (gone) {
                paint.setStrokeWidth(cell * .035f);
                cv.drawLine(cx - third * .4f, cy + third * .3f, cx + third * .4f, cy - third * .3f, paint);
            }
        }
    }

    private void drawLines(Canvas cv, float size, float cell, float dp) {
        paint.setStyle(Paint.Style.FILL);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 9; i++) {
                if ((i % 3 == 0) != (pass == 1)) continue;
                paint.setColor(pass == 1 ? pal.text : pal.line);
                float w = (pass == 1 ? 1.8f : 1f) * dp / 2, p = i * cell;
                cv.drawRect(p - w, -w, p + w, size + w, paint);
                cv.drawRect(-w, p - w, size + w, p + w, paint);
            }
        }
    }

    private void text(Canvas cv, int d, float cx, float cy) {
        paint.setTextAlign(Paint.Align.CENTER);
        cv.drawText(String.valueOf(d), cx, cy - (paint.ascent() + paint.descent()) / 2, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            Arrays.fill(dragged, false);
            dragCount = 0;
            downX = lastX = e.getX();
            downY = lastY = e.getY();
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_MOVE) {
            if (dragEnabled && onDrag != null) drag(e.getX(), e.getY());
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_CANCEL) {
            dragCount = 0;
            invalidate();
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_UP && dragCount > 1) {
            int[] cells = new int[dragCount];
            for (int i = 0, k = 0; i < 81; i++) if (dragged[i]) cells[k++] = i;
            dragCount = 0;
            onDrag.accept(cells);
            performClick();
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_UP) {
            int c = (int) (e.getX() * 9 / getWidth()), r = (int) (e.getY() * 9 / getHeight());
            if (c >= 0 && c < 9 && r >= 0 && r < 9 && onCell != null) onCell.accept(r * 9 + c);
            performClick();
        }
        return true;
    }

    /** Añade las celdas por las que pasa el dedo. Un temblor junto al borde de una celda no cuenta como arrastre. */
    private void drag(float x, float y) {
        float cell = getWidth() / 9f;
        if (dragCount == 0) {
            if (Math.hypot(x - downX, y - downY) < cell * .6f) return;
            touch(downX, downY);
        }
        int steps = 1 + (int) (Math.hypot(x - lastX, y - lastY) / (cell / 4));
        for (int i = 1; i <= steps; i++) touch(lastX + (x - lastX) * i / steps, lastY + (y - lastY) * i / steps);
        lastX = x;
        lastY = y;
        invalidate();
    }

    private void touch(float x, float y) {
        int c = (int) Math.floor(x * 9 / getWidth()), r = (int) Math.floor(y * 9 / getHeight());
        if (c < 0 || c > 8 || r < 0 || r > 8 || dragged[r * 9 + c]) return;
        dragged[r * 9 + c] = true;
        dragCount++;
    }

    // ---- Lector de pantalla ----

    /** Celda con el foco del lector y celda bajo el dedo al explorar, o -1. */
    private int spoken = -1, hovered = -1;

    /** Lo que contiene una celda, tal como se lee en voz alta. */
    String describe(int c) {
        StringBuilder sb = new StringBuilder();
        if (veil != null && veil[c]) sb.append(t("oculta"));
        else if (game.val[c] != 0) {
            sb.append(game.val[c]);
            if (game.given(c)) sb.append(", ").append(t("dado"));
            else if (game.wrong(c) && (showErrors || errorCell == c)) sb.append(", ").append(t("incorrecto"));
        } else {
            sb.append(t("vacía"));
            int notes = (hint != null && !hint.places() ? game.hintCandidates() : game.notes())[c];
            if (notes != 0) {
                sb.append(", ").append(t("notas"));
                for (int d = 1; d <= 9; d++) if ((notes & Grid.bit(d)) != 0) sb.append(' ').append(d);
            }
        }
        sb.append(", ").append(t("fila {0}, columna {1}", Grid.row(c) + 1, Grid.col(c) + 1));
        if (game.color[c] != 0) sb.append(", ").append(t("marca")).append(' ').append(t(Palette.MARK_NAMES[game.color[c] - 1]));
        return sb.toString();
    }

    /** Las celdas solo se ofrecen por separado cuando se pueden tocar; los tableros de ejemplo se leen enteros. */
    private boolean cells() { return onCell != null && !hidden; }

    private final AccessibilityNodeProvider provider = new AccessibilityNodeProvider() {
        @Override
        public AccessibilityNodeInfo createAccessibilityNodeInfo(int id) {
            if (id == NO_ID) {
                AccessibilityNodeInfo n = AccessibilityNodeInfo.obtain(BoardView.this);
                onInitializeAccessibilityNodeInfo(n);
                if (cells()) for (int i = 0; i < 81; i++) n.addChild(BoardView.this, i);
                return n;
            }
            if (id < 0 || id > 80 || !cells()) return null;
            AccessibilityNodeInfo n = AccessibilityNodeInfo.obtain(BoardView.this, id);
            n.setPackageName(getContext().getPackageName());
            n.setClassName(View.class.getName());
            n.setParent(BoardView.this);
            n.setContentDescription(describe(id));
            float cell = getWidth() / 9f;
            Rect r = new Rect((int) (Grid.col(id) * cell), (int) (Grid.row(id) * cell),
                    (int) ((Grid.col(id) + 1) * cell), (int) ((Grid.row(id) + 1) * cell));
            n.setBoundsInParent(r);
            int[] at = new int[2];
            getLocationOnScreen(at);
            r.offset(at[0], at[1]);
            n.setBoundsInScreen(r);
            n.setVisibleToUser(isShown());
            n.setEnabled(true);
            n.setClickable(true);
            n.setSelected(selected == id || multi != null && has(multi, id));
            n.addAction(AccessibilityNodeInfo.ACTION_CLICK);
            n.setAccessibilityFocused(spoken == id);
            n.addAction(spoken == id ? AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS
                    : AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS);
            return n;
        }

        @Override
        public boolean performAction(int id, int action, Bundle args) {
            if (id == NO_ID) return performAccessibilityAction(action, args);
            if (id < 0 || id > 80 || !cells()) return false;
            if (action == AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS) {
                if (spoken == id) return false;
                spoken = id;
                tell(id, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);
            } else if (action == AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS) {
                if (spoken != id) return false;
                spoken = -1;
                tell(id, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED);
            } else if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                onCell.accept(id);
                tell(id, AccessibilityEvent.TYPE_VIEW_CLICKED);
                if (selected == id) tell(id, AccessibilityEvent.TYPE_VIEW_SELECTED);
            } else return false;
            invalidate();
            return true;
        }
    };

    @Override
    public AccessibilityNodeProvider getAccessibilityNodeProvider() { return cells() ? provider : null; }

    private void tell(int id, int type) {
        AccessibilityManager m = (AccessibilityManager) getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (!m.isEnabled() || getParent() == null) return;
        AccessibilityEvent e = AccessibilityEvent.obtain(type);
        e.setPackageName(getContext().getPackageName());
        e.setClassName(View.class.getName());
        e.setSource(this, id);
        e.getText().add(describe(id));
        getParent().requestSendAccessibilityEvent(this, e);
    }

    /** Al explorar con el dedo, el sistema envía estos movimientos en lugar de toques. */
    @Override
    protected boolean dispatchHoverEvent(MotionEvent e) {
        AccessibilityManager m = (AccessibilityManager) getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (!m.isTouchExplorationEnabled() || !cells()) return super.dispatchHoverEvent(e);
        int c = (int) Math.floor(e.getX() * 9 / getWidth()), r = (int) Math.floor(e.getY() * 9 / getHeight());
        int at = e.getAction() == MotionEvent.ACTION_HOVER_EXIT || c < 0 || c > 8 || r < 0 || r > 8 ? -1 : r * 9 + c;
        if (at != hovered) {
            int old = hovered;
            hovered = at;
            if (at >= 0) tell(at, AccessibilityEvent.TYPE_VIEW_HOVER_ENTER);
            if (old >= 0) tell(old, AccessibilityEvent.TYPE_VIEW_HOVER_EXIT);
        }
        return true;
    }

    @Override
    public boolean performClick() { return super.performClick(); }
}
