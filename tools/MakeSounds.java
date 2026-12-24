import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.util.Random;

/** Sintetiza los efectos de sonido propios de la app: java MakeSounds assets/sounds */
public class MakeSounds {
    static final int RATE = 44100;
    static final Random RND = new Random(9);
    static double[] a;

    static void start(double seconds) { a = new double[(int) (seconds * RATE)]; }

    static double hz(int midi) { return 440 * Math.pow(2, (midi - 69) / 12.0); }

    /** Nota con ataque corto y caída exponencial; cada parcial es {múltiplo, volumen, rapidez de caída}. */
    static void note(double at, double hz, double vol, double decay, double[][] partials) {
        int from = (int) (at * RATE);
        for (int i = from; i < a.length; i++) {
            double t = (i - from) / (double) RATE, s = 0;
            for (double[] p : partials) s += p[1] * Math.exp(-t / decay * p[2]) * Math.sin(2 * Math.PI * hz * p[0] * t);
            a[i] += vol * s * Math.min(1, t / .003);
        }
    }

    static final double[][] WOOD = {{1, 1, 1}, {3.9, .25, 3.5}, {9.2, .08, 7}};
    static final double[][] BELL = {{1, 1, 1}, {2.01, .45, 1.5}, {3.02, .2, 2.2}, {5.4, .12, 4}};
    static final double[][] WARM = {{1, 1, 1}, {2, .5, 1.3}, {3, .3, 1.7}, {4, .15, 2.2}};

    /** Ruido suave que va de una frecuencia a otra: roce de lápiz, goma o papel. */
    static void noise(double at, double len, double vol, double hz0, double hz1) {
        int from = (int) (at * RATE), n = (int) (len * RATE);
        double low = 0, band = 0;
        for (int i = 0; i < n && from + i < a.length; i++) {
            double k = i / (double) n, f = 2 * Math.sin(Math.PI * (hz0 + (hz1 - hz0) * k) / RATE);
            low += f * band;
            band += f * (RND.nextDouble() * 2 - 1 - low - .7 * band);
            a[from + i] += vol * band * Math.pow(Math.sin(Math.PI * Math.min(1, k * .92 + .08)), 1.2);
        }
    }

    static void save(File dir, String name, double peak) throws IOException {
        double max = 1e-9;
        for (double x : a) max = Math.max(max, Math.abs(x));
        int fade = Math.min(a.length / 4, RATE / 20);
        ByteBuffer b = ByteBuffer.allocate(44 + a.length * 2).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36 + a.length * 2).put("WAVEfmt ".getBytes()).putInt(16)
                .putShort((short) 1).putShort((short) 1).putInt(RATE).putInt(RATE * 2)
                .putShort((short) 2).putShort((short) 16).put("data".getBytes()).putInt(a.length * 2);
        for (int i = 0; i < a.length; i++) {
            double end = Math.min(1, (a.length - 1 - i) / (double) fade);
            b.putShort((short) Math.round(a[i] / max * peak * end * 32767));
        }
        Files.write(new File(dir, name + ".wav").toPath(), b.array());
    }

    public static void main(String[] args) throws IOException {
        File d = new File(args[0]);
        d.mkdirs();
        start(.06); note(0, 1150, 1, .010, WOOD); save(d, "click", .28);
        start(.08); note(0, 620, 1, .016, WOOD); save(d, "cell", .30);
        for (int i = 0; i < 3; i++) {
            start(.2); note(0, hz(new int[]{74, 76, 79}[i]), 1, .05, WOOD); save(d, "digit" + (i + 1), .50);
        }
        start(.09); noise(0, .07, 1, 2600, 4200); note(0, 1500, .12, .012, WOOD); save(d, "note", .30);
        start(.3); noise(0, .13, 1, 1500, 900); noise(.12, .15, .8, 1300, 700); save(d, "erase", .32);
        start(.3); note(0, 196, 1, .06, WARM); note(.1, 147, 1, .08, WARM); save(d, "error", .50);
        start(.08); note(0, 170, 1, .02, WARM); save(d, "blocked", .35);
        start(.18); noise(0, .05, .5, 3000, 3600); note(.03, hz(81), .7, .04, WOOD); save(d, "pencil", .35);
        start(.2); note(0, hz(72), 1, .04, WOOD); note(.06, hz(79), 1, .05, WOOD); save(d, "hold", .42);
        start(.07); note(0, 850, 1, .012, WOOD); note(.02, 1300, .6, .010, WOOD); save(d, "toggle", .32);
        start(.7); note(0, hz(76), 1, .16, BELL); note(.11, hz(83), 1, .2, BELL); save(d, "hint", .40);
        start(.4); note(0, hz(79), 1, .1, BELL); save(d, "day", .32);
        start(.35); noise(0, .32, 1, 700, 2600); save(d, "page", .22);

        start(.9);
        int[] up = {62, 66, 69, 74};
        for (int i = 0; i < 4; i++) note(i * .09, hz(up[i]), 1, .14, WOOD);
        save(d, "newgame", .45);

        start(2.8);
        int[] win = {62, 66, 69, 74, 78, 81};
        for (int i = 0; i < 6; i++) note(i * .11, hz(win[i]), .8, .4, BELL);
        for (int m : new int[]{50, 62, 66, 69, 74}) note(.72, hz(m), .7, .7, WARM);
        save(d, "win", .60);

        start(3.2);
        for (int i = 0; i < 6; i++) note(i * .11, hz(win[i]), .8, .4, BELL);
        for (int m : new int[]{50, 62, 66, 69, 74}) note(.72, hz(m), .7, .8, WARM);
        int[] sparkle = {86, 90, 93, 98, 93, 98, 102};
        for (int i = 0; i < sparkle.length; i++) note(1.05 + i * .1, hz(sparkle[i]), .32, .22, BELL);
        save(d, "perfect", .60);

        start(4.2);
        int[][] march = {{62, 0}, {62, 2}, {62, 3}, {67, 4}, {71, 6}, {74, 8}};
        for (int[] m : march) for (int k : new int[]{0, 7, 12}) note(m[1] * .13, hz(m[0] + k), k == 0 ? .8 : .4, .3, WARM);
        for (int m : new int[]{43, 55, 62, 67, 71, 74, 79}) note(1.45, hz(m), .7, 1.1, WARM);
        for (int i = 0; i < 9; i++) note(1.6 + i * .13, hz(new int[]{83, 86, 91}[i % 3] + i / 3 * 2), .3, .3, BELL);
        save(d, "trophy", .65);

        start(3.4);
        int[][] room = {{55, 0}, {62, 2}, {67, 4}, {71, 6}, {74, 8}, {79, 11}};
        for (int[] m : room) note(m[1] * .12, hz(m[0]), .8, .8, BELL);
        save(d, "room", .38);
    }
}
