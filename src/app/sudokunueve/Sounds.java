package app.sudokunueve;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;

import java.io.IOException;
import java.util.Random;

/** Efectos de sonido propios, generados con tools/MakeSounds.java. */
final class Sounds {
    static final int CLICK = 0, CELL = 1, DIGIT = 2, NOTE = 5, ERASE = 6, ERROR = 7, BLOCKED = 8, PENCIL = 9, HOLD = 10,
            TOGGLE = 11, HINT = 12, DAY = 13, PAGE = 14, NEW_GAME = 15, WIN = 16, PERFECT = 17, TROPHY = 18, ROOM = 19;
    private static final String[] FILES = {"click", "cell", "digit1", "digit2", "digit3", "note", "erase", "error", "blocked",
            "pencil", "hold", "toggle", "hint", "day", "page", "newgame", "win", "perfect", "trophy", "room"};

    private final Store store;
    private final SoundPool pool;
    private final int[] ids = new int[FILES.length];
    private final Random random = new Random();
    private int last;
    private long lastAt;

    Sounds(Context c, Store store) {
        this.store = store;
        pool = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        try {
            for (int i = 0; i < FILES.length; i++) ids[i] = pool.load(c.getAssets().openFd("sounds/" + FILES[i] + ".wav"), 1);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Dentro de un mismo toque, el sonido más concreto sustituye al clic general. */
    void play(int s) {
        if (!store.on(Store.SOUND)) return;
        long now = SystemClock.uptimeMillis();
        if (last != 0 && now - lastAt < 60) pool.stop(last);
        last = pool.play(ids[s == DIGIT ? DIGIT + random.nextInt(3) : s], 1, 1, 1, 0, 1);
        lastAt = now;
    }

    void stop() { pool.autoPause(); }

    void release() { pool.release(); }
}
