package app.sudokunueve;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;

import app.sudokunueve.engine.Grade;

import java.util.Locale;

/** Insignia de un grado: círculo con su kanji. La grande lleva además el nombre y, encima, las estrellas. */
final class GradeView extends View {
    private static final int RED = 0xFFDB2F2F, BLACK = 0xFF111214, WHITE = 0xFFFFFFFF, ORANGE = 0xFFF5961E,
            GREEN = 0xFF07451F, BLUE = 0xFF2FA8DC;
    /** Fondo, kanji y borde de cada grado hasta Godan, cuyos colores siguen hasta Kudan, y los de Jūdan en adelante. */
    private static final int[][] COLORS = {{WHITE, RED, RED}, {RED, WHITE, WHITE}, {RED, BLACK, BLACK}, {RED, BLACK, BLACK},
            {RED, BLACK, BLACK}, {RED, BLACK, BLACK}, {RED, BLACK, WHITE}, {ORANGE, GREEN, BLUE}};

    private final int level;
    private final boolean big;
    private final Palette pal;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG), kanji = new Paint(Paint.ANTI_ALIAS_FLAG),
            name = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path stars = new Path();

    GradeView(Context c, Palette pal, int level, boolean big) {
        super(c);
        this.pal = pal;
        this.level = level;
        this.big = big;
        kanji.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        // Sin esto, un teléfono en chino dibujaría sus propias formas de los caracteres.
        kanji.setTextLocale(Locale.JAPAN);
        kanji.setTextAlign(Paint.Align.CENTER);
        kanji.setTextSize(Grade.KANJI[level].length() > 2 ? 29 : big ? 39 : 42);
        kanji.setStrokeJoin(Paint.Join.ROUND);
        kanji.setStrokeWidth(4);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setTextAlign(Paint.Align.CENTER);
        name.setTextSize(15);
        int n = big ? Grade.STARS[level] : 0;
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians((i - (n - 1) / 2.0) * 16);
            star((float) (60 + 68 * Math.sin(a)), (float) (84 - 68 * Math.cos(a)));
        }
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void star(float x, float y) {
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5, r = i % 2 == 0 ? 7.5 : 3.2;
            float px = (float) (x + r * Math.cos(a)), py = (float) (y + r * Math.sin(a));
            if (i == 0) stars.moveTo(px, py); else stars.lineTo(px, py);
        }
        stars.close();
    }

    private void circle(Canvas c, float y, float r, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        c.drawCircle(60, y, r, paint);
    }

    @Override
    protected void onDraw(Canvas c) {
        float h = big ? 144 : 120, k = Math.min(getWidth() / 120f, getHeight() / h), y = big ? 84 : 60;
        c.translate((getWidth() - 120 * k) / 2, (getHeight() - h * k) / 2);
        c.scale(k, k);
        int[] col = COLORS[level < Grade.JUDAN ? Math.min(level, Grade.GODAN) : Grade.GODAN + 1];
        // Un filo gris separa los bordes blancos y negros del fondo de cualquier tema.
        circle(c, y, 58.5f, pal.dark ? 0xFF98A3AD : 0xFF8A8F96);
        circle(c, y, 57, col[2]);
        circle(c, y, big ? 51 : 49, col[0]);
        String s = Grade.KANJI[level];
        float base = big ? 90 : 60 - (kanji.ascent() + kanji.descent()) / 2;
        if (level >= Grade.GODAN && level < Grade.JUDAN) {
            kanji.setStyle(Paint.Style.STROKE);
            kanji.setColor(WHITE);
            c.drawText(s, 60, base, kanji);
        }
        kanji.setStyle(Paint.Style.FILL);
        kanji.setColor(col[1]);
        c.drawText(s, 60, base, kanji);
        if (!big) return;
        name.setColor(col[1]);
        c.drawText(Grade.NAME[level], 60, 113, name);
        boolean gold = level > Grade.GODAN;
        paint.setColor(gold ? 0xFFF0BE3A : 0xFFD5D9DF);
        c.drawPath(stars, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(.8f);
        paint.setColor(gold ? 0xFF96700F : 0xFF7C828A);
        c.drawPath(stars, paint);
    }
}
