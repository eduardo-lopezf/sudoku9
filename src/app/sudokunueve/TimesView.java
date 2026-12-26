package app.sudokunueve;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import java.util.function.IntConsumer;

/** Línea con los tiempos de las últimas victorias. Al tocarla avisa del punto más cercano. */
@SuppressLint("ViewConstructor")
final class TimesView extends View {
    /** Separaciones redondas para el eje, en segundos. */
    private static final int[] STEPS = {15, 30, 60, 120, 300, 600, 900, 1800, 3600, 7200, 18000, 36000};

    private final Palette pal;
    private final int[] times;
    private final IntConsumer onPick;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int picked;

    TimesView(Context c, Palette pal, int[] times, IntConsumer onPick) {
        super(c);
        this.pal = pal;
        this.times = times;
        this.onPick = onPick;
        picked = times.length - 1;
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }
    private float left() { return dp(46); }
    private float x(int i) { return left() + dp(8) + (getWidth() - left() - dp(16)) * i / (times.length - 1); }

    @Override
    protected void onDraw(Canvas cv) {
        int max = 1;
        for (int t : times) max = Math.max(max, t);
        int step = STEPS[STEPS.length - 1];
        for (int i = STEPS.length - 1; i >= 0; i--) if (STEPS[i] * 3 >= max) step = STEPS[i];
        int lines = (max + step - 1) / step, top = step * lines;
        float y0 = getHeight() - dp(10), h = y0 - dp(12);

        paint.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity);
        paint.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= lines; i++) {
            float y = y0 - h * i / lines;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(pal.muted);
            cv.drawText(i == 0 ? "0" : MainActivity.time(step * i), left() - dp(6),
                    y - (paint.ascent() + paint.descent()) / 2, paint);
            paint.setColor(pal.line);
            cv.drawRect(left(), y, getWidth(), y + Math.max(1, dp(.7f)), paint);
        }
        Path path = new Path();
        for (int i = 0; i < times.length; i++) {
            float y = y0 - h * times[i] / top;
            if (i == 0) path.moveTo(x(i), y); else path.lineTo(x(i), y);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(pal.accent);
        cv.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        float px = x(picked), py = y0 - h * times[picked] / top;
        paint.setColor(pal.surface);
        cv.drawCircle(px, py, dp(7), paint);
        paint.setColor(pal.accent);
        cv.drawCircle(px, py, dp(5), paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_CANCEL) return true;
        float t = (e.getX() - x(0)) / (x(times.length - 1) - x(0));
        int i = Math.max(0, Math.min(times.length - 1, Math.round(t * (times.length - 1))));
        if (i != picked) {
            picked = i;
            invalidate();
            onPick.accept(i);
        }
        if (e.getAction() == MotionEvent.ACTION_UP) performClick();
        return true;
    }

    @Override
    public boolean performClick() { return super.performClick(); }
}
