package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.sudokunueve.engine.Grade;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Wisdom;

/** El rollo de una senda: los conocimientos ganados en sus niveles, cada uno con un trofeo como viñeta. */
final class Scroll {
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int GOLD = 0xFFC58A1B, GOLD_DARK = 0xFFF0C050;

    private Scroll() { }

    /** Conocimientos ganados y totales de una senda. */
    static int[] count(Store store, int trail) {
        int[] n = new int[2];
        for (int l : Wisdom.SCROLL[trail]) {
            n[0] += Wisdom.seen(l, store.wisdom(l));
            n[1] += Wisdom.of(l).length;
        }
        return n;
    }

    /** El rollo abierto. Si {@code unroll}, se despliega al aparecer. */
    static View view(MainActivity a, int trail, boolean unroll) {
        LinearLayout b = a.box(true), paper = a.box(true);
        paper.setPadding(a.dp(18), a.dp(18), a.dp(18), a.dp(20));
        paper.setBackgroundColor(a.pal.surface);
        View top = rod(a), bottom = rod(a);
        b.addView(top, a.lpm(MATCH, a.dp(16), 0, 4, 0, 0));
        b.addView(paper, a.lpm(MATCH, WRAP, 12, 0, 12, 0));
        b.addView(bottom, a.lpm(MATCH, a.dp(16), 0, 0, 0, 12));

        TextView kanji = a.text("巻物", 30, a.pal.accent, true);
        kanji.setGravity(Gravity.CENTER);
        paper.addView(kanji, a.lpm(MATCH, WRAP, 0, 0, 0, 2));
        int[] n = count(a.store, trail);
        TextView sum = a.text(t("{0} de {1} conocimientos", n[0], n[1]), 14, a.pal.muted, true);
        sum.setGravity(Gravity.CENTER);
        paper.addView(sum, a.lpm(MATCH, WRAP, 0, 0, 0, 8));
        if (Store.TESTING && n[0] < n[1]) paper.addView(a.text("Modo de prueba: los conocimientos atenuados aún no los has ganado.", 14, a.pal.accent, true),
                a.lpm(MATCH, WRAP, 0, 4, 0, 4));

        for (int l : Wisdom.SCROLL[trail]) {
            String[] ideas = Wisdom.of(l);
            int bits = a.store.wisdom(l), seen = Wisdom.seen(l, bits);
            if (Wisdom.SCROLL[trail].length > 1) paper.addView(a.text(t(Logic.LEVELS[l]) + " · " + t("{0} de {1}", seen, ideas.length), 15, a.pal.muted, true),
                    a.lpm(MATCH, WRAP, 0, 14, 0, 2));
            // Primero los ganados; en el modo de prueba, detrás van los demás.
            for (int i = 0; i < ideas.length; i++) if ((bits >> i & 1) != 0) paper.addView(item(a, ideas[i], true));
            if (Store.TESTING) for (int i = 0; i < ideas.length; i++) if ((bits >> i & 1) == 0) paper.addView(item(a, ideas[i], false));
            if (seen < ideas.length) paper.addView(a.text(t(seen == 0 ? "Completa un sudoku {0} sin errores, Pista ni Auto y ganarás aquí tu primer conocimiento."
                            : "Cada sudoku {0} que completes sin errores, Pista ni Auto añade otro.", Logic.levelName(l)), 14, a.pal.muted, false),
                    a.lpm(MATCH, WRAP, 0, 10, 0, 0));
        }
        if (unroll) unroll(paper, bottom);
        return a.page(t("Rollo de {0}", Grade.NAME[trail]), a::openTrail, b);
    }

    private static View item(MainActivity a, String idea, boolean won) {
        LinearLayout r = a.box(false);
        r.setGravity(Gravity.TOP);
        r.setPadding(0, a.dp(10), 0, a.dp(4));
        LinearLayout.LayoutParams p = MainActivity.lp(a.dp(24), a.dp(24), 0);
        p.rightMargin = a.dp(12);
        r.addView(a.icon(R.drawable.ic_trophy, null, won ? a.pal.dark ? GOLD_DARK : GOLD : a.pal.muted, null), p);
        r.addView(a.text(idea, 16, a.pal.text, false), MainActivity.lp(0, WRAP, 1));
        if (!won) r.setAlpha(.45f);
        r.setLayoutParams(MainActivity.lp(MATCH, WRAP, 0));
        return r;
    }

    /** Varilla del rollo. */
    private static View rod(MainActivity a) {
        View v = new View(a);
        a.background(v, a.pal.accent, 8);
        return v;
    }

    /** Despliega el papel de arriba abajo, con la varilla inferior siguiendo el borde. */
    private static void unroll(View paper, View bottom) {
        paper.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                paper.getViewTreeObserver().removeOnPreDrawListener(this);
                int w = paper.getWidth(), h = paper.getHeight();
                // En un rollo largo solo se ve lo que cabe en la pantalla: el resto ya está desplegado.
                int seen = Math.min(h, paper.getResources().getDisplayMetrics().heightPixels);
                ValueAnimator m = ValueAnimator.ofFloat(0, 1);
                m.setDuration(650);
                m.addUpdateListener(x -> {
                    float f = (Float) x.getAnimatedValue();
                    int y = f == 1 ? h : (int) (seen * f);
                    paper.setClipBounds(f == 1 ? null : new Rect(0, 0, w, y));
                    bottom.setTranslationY(y - h);
                });
                paper.setClipBounds(new Rect(0, 0, w, 0));
                bottom.setTranslationY(-h);
                m.start();
                return true;
            }
        });
    }
}
