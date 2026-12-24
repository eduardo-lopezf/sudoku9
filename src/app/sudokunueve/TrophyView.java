package app.sudokunueve;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

/** Trofeo del mes, dibujado a mano: doce copas distintas que se llenan de oro con cada reto completado. */
final class TrophyView extends View {
    /** Media anchura de la copa a alturas 10, 24, 38, 52, 66 y 78 (de un dibujo de 100 x 120). */
    private static final float[][] CUP = {
        {30, 28, 24, 17, 9, 4}, {22, 27, 27, 20, 10, 4}, {25, 21, 18, 15, 11, 5}, {18, 24, 28, 26, 16, 5},
        {31, 24, 20, 20, 15, 5}, {26, 26, 25, 23, 17, 5}, {20, 17, 23, 27, 21, 5}, {33, 29, 20, 11, 7, 4},
        {24, 28, 24, 17, 19, 6}, {17, 26, 30, 28, 18, 5}, {28, 22, 25, 21, 12, 4}, {26, 30, 29, 21, 11, 5},
    };
    /** 0 sin asas, 1 redondas, 2 en ángulo, 3 altas. */
    private static final int[] HANDLE = {1, 3, 2, 1, 0, 2, 3, 0, 1, 3, 2, 1};

    private final int month, total, done;
    private final boolean star;
    private final Palette pal;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path cup = new Path(), handles = new Path(), base = new Path(), emblem = new Path();

    /** @param star todos los retos del mes sin errores ni pistas */
    TrophyView(Context c, Palette pal, int month, int done, int total, boolean star) {
        super(c);
        this.pal = pal;
        this.month = month;
        this.done = done;
        this.total = total;
        this.star = star;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        shape();
    }

    private void shape() {
        float[] w = CUP[month - 1];
        float[] y = {10, 24, 38, 52, 66, 78};
        cup.moveTo(50 - w[0], y[0]);
        cup.lineTo(50 + w[0], y[0]);
        for (int i = 1; i < 6; i++) {
            float m = (y[i - 1] + y[i]) / 2;
            cup.cubicTo(50 + w[i - 1], m, 50 + w[i], m, 50 + w[i], y[i]);
        }
        cup.lineTo(50 - w[5], y[5]);
        for (int i = 4; i >= 0; i--) {
            float m = (y[i + 1] + y[i]) / 2;
            cup.cubicTo(50 - w[i + 1], m, 50 - w[i], m, 50 - w[i], y[i]);
        }
        cup.close();
        cup.addRoundRect(50 - w[0] - 3, 6, 50 + w[0] + 3, 12, 3, 3, Path.Direction.CW);

        base.addCircle(50, 84, 6, Path.Direction.CW);
        base.addRect(47, 86, 53, 97, Path.Direction.CW);
        base.addRoundRect(37, 95, 63, 103, 2, 2, Path.Direction.CW);
        base.addRoundRect(30, 102, 70, 115, 3, 3, Path.Direction.CW);

        for (int s = -1; s <= 1; s += 2) {
            float x = 50 + s * w[1];
            if (HANDLE[month - 1] == 1) {
                handles.moveTo(x - s * 2, 18);
                handles.cubicTo(x + s * 22, 12, x + s * 20, 44, 50 + s * w[3], 50);
            } else if (HANDLE[month - 1] == 2) {
                handles.moveTo(x - s * 2, 20);
                handles.lineTo(x + s * 15, 20);
                handles.lineTo(50 + s * w[3], 54);
            } else if (HANDLE[month - 1] == 3) {
                handles.moveTo(50 + s * (w[2] - 1), 44);
                handles.cubicTo(50 + s * 52, 44, 50 + s * 46, 14, 50 + s * 40, 8);
            }
        }
        emblem();
    }

    private void spokes(int n, float r0, float r1) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n - Math.PI / 2;
            emblem.moveTo(50 + r0 * (float) Math.cos(a), 36 + r0 * (float) Math.sin(a));
            emblem.lineTo(50 + r1 * (float) Math.cos(a), 36 + r1 * (float) Math.sin(a));
        }
    }

    /** Un motivo por mes, en trazo, centrado en (50, 36). */
    private void emblem() {
        Path e = emblem;
        switch (month) {
            case 1: // copo
                spokes(6, 0, 11);
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6 - Math.PI / 2;
                    for (int s = -1; s <= 1; s += 2) {
                        e.moveTo(50 + 6 * (float) Math.cos(a), 36 + 6 * (float) Math.sin(a));
                        e.lineTo(50 + 10 * (float) Math.cos(a + s * .42), 36 + 10 * (float) Math.sin(a + s * .42));
                    }
                }
                break;
            case 2: // corazón
                e.moveTo(50, 46); e.cubicTo(32, 34, 42, 22, 50, 31); e.cubicTo(58, 22, 68, 34, 50, 46); e.close();
                break;
            case 3: // brote
                e.moveTo(50, 47); e.lineTo(50, 34);
                e.moveTo(50, 38); e.cubicTo(42, 38, 39, 33, 39, 27); e.cubicTo(46, 27, 50, 31, 50, 38);
                e.cubicTo(50, 31, 54, 27, 61, 27); e.cubicTo(61, 33, 58, 38, 50, 38);
                break;
            case 4: // gota
                e.moveTo(50, 24); e.cubicTo(58, 34, 60, 37, 60, 40); e.cubicTo(60, 50, 40, 50, 40, 40);
                e.cubicTo(40, 37, 42, 34, 50, 24); e.close();
                break;
            case 5: // flor
                for (int i = 0; i < 5; i++) {
                    double a = Math.PI * 2 * i / 5 - Math.PI / 2;
                    e.addCircle(50 + 7 * (float) Math.cos(a), 36 + 7 * (float) Math.sin(a), 4, Path.Direction.CW);
                }
                break;
            case 6: // sol
                e.addCircle(50, 36, 5, Path.Direction.CW); spokes(8, 8, 12);
                break;
            case 7: // olas
                for (int k = 0; k < 3; k++) {
                    e.moveTo(39, 30 + k * 7); e.rCubicTo(4, -6, 7, -6, 11, 0); e.rCubicTo(4, 6, 7, 6, 11, 0);
                }
                break;
            case 8: // estrella fugaz
                for (int i = 0; i <= 10; i++) {
                    double a = Math.PI * i / 5 - Math.PI / 2;
                    float r = i % 2 == 0 ? 9 : 4, x = 50 + r * (float) Math.cos(a), yy = 34 + r * (float) Math.sin(a);
                    if (i == 0) e.moveTo(x, yy); else e.lineTo(x, yy);
                }
                break;
            case 9: // hoja
                e.moveTo(42, 45); e.cubicTo(38, 30, 48, 26, 60, 26); e.cubicTo(60, 38, 56, 48, 42, 45); e.lineTo(54, 32);
                break;
            case 10: // luna
                e.moveTo(55, 26); e.cubicTo(36, 24, 36, 50, 56, 46); e.cubicTo(46, 43, 46, 31, 55, 26); e.close();
                break;
            case 11: // casa
                e.moveTo(39, 36); e.lineTo(50, 26); e.lineTo(61, 36); e.moveTo(42, 34); e.lineTo(42, 46); e.lineTo(58, 46);
                e.lineTo(58, 34); e.moveTo(50, 46); e.lineTo(50, 40);
                break;
            default: // abeto
                e.moveTo(50, 23); e.lineTo(57, 32); e.lineTo(53, 32); e.lineTo(60, 42); e.lineTo(40, 42); e.lineTo(47, 32);
                e.lineTo(43, 32); e.close(); e.moveTo(50, 42); e.lineTo(50, 47);
        }
    }

    private void draw(Canvas c, boolean gold) {
        if (gold) fill.setShader(new LinearGradient(20, 0, 80, 0, new int[]{0xFFB07A12, 0xFFFFE9A0, 0xFFE2AC2C, 0xFF9A6408},
                new float[]{0, .35f, .65f, 1}, Shader.TileMode.CLAMP));
        else { fill.setShader(null); fill.setColor(pal.line); }
        line.setShader(gold ? fill.getShader() : null);
        line.setColor(gold ? 0xFFFFFFFF : pal.line);
        line.setStrokeWidth(4.5f);
        c.drawPath(handles, line);
        c.drawPath(base, fill);
        c.drawPath(cup, fill);
        line.setShader(null);
        line.setStrokeWidth(2);
        line.setColor(gold ? 0xFF6B4300 : pal.surface);
        c.drawPath(emblem, line);
    }

    @Override
    protected void onDraw(Canvas c) {
        float k = Math.min(getWidth() / 104f, getHeight() / 120f);
        c.translate((getWidth() - 100 * k) / 2, (getHeight() - 120 * k) / 2);
        c.scale(k, k);
        draw(c, false);
        if (done == 0) return;
        c.save();
        // Hasta el último reto queda visible el borde sin llenar.
        c.clipRect(-10, done == total ? -10 : 116 - 92f * done / total, 110, 120);
        draw(c, true);
        c.restore();
        if (done < total || !star) return;
        // Placa con estrella: mes perfecto.
        fill.setShader(null);
        fill.setColor(0xFF6B4300);
        Path s = new Path();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * i / 5 - Math.PI / 2;
            float r = i % 2 == 0 ? 5.5f : 2.4f, x = 50 + r * (float) Math.cos(a), y = 109 + r * (float) Math.sin(a);
            if (i == 0) s.moveTo(x, y); else s.lineTo(x, y);
        }
        s.close();
        c.drawPath(s, fill);
    }
}
