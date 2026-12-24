package app.sudokunueve;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import app.sudokunueve.engine.Game;
import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Step;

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
    IntConsumer onCell;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Typeface regular = Typeface.create("sans-serif", Typeface.NORMAL);
    private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    BoardView(Context c) {
        super(c);
        setContentDescription("Tablero de sudoku");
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
                int v = game.val[i];
                boolean preview = hint != null && hintSolved && hint.placeCell == i;
                if (v != 0 || preview) {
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
        if (!hidden && selected >= 0 && hint == null) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f * dp);
            paint.setColor(pal.accent);
            float x = Grid.col(selected) * cell, y = Grid.row(selected) * cell;
            cv.drawRect(x + dp, y + dp, x + cell - dp, y + cell - dp, paint);
        }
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
        if (showPeers && selected >= 0 && selected != i && Grid.sees(selected, i)) return pal.peer;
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
            boolean clash = hint == null && game.clashes(i, d);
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
        if (e.getAction() == MotionEvent.ACTION_DOWN) return true;
        if (e.getAction() == MotionEvent.ACTION_UP) {
            int c = (int) (e.getX() * 9 / getWidth()), r = (int) (e.getY() * 9 / getHeight());
            if (c >= 0 && c < 9 && r >= 0 && r < 9 && onCell != null) onCell.accept(r * 9 + c);
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() { return super.performClick(); }
}
