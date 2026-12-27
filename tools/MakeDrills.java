import app.sudokunueve.engine.*;

import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;

/** Saca del banco las posiciones para practicar cada técnica: MakeDrills puzzles.txt practice.txt [por técnica] */
public class MakeDrills {
    private static final int SAMPLE = 240, MAX_CHAIN = 8;
    private static final double HARDEST = .8;
    /** Cuánto debe subir el esfuerzo dentro de una lección; lo comprueba DrillTest. */
    private static final double RISE = 1.8;

    record Ranked(Drill drill, double effort) {}

    record Found(Drill drill, int chain, int empty) {}

    public static void main(String[] a) throws Exception {
        List<String> bank = Files.readAllLines(Path.of(a[0]));
        int want = a.length > 2 ? Integer.parseInt(a[2]) : 30, n = Lesson.ALL.length;
        List<List<Found>> all = new ArrayList<>();
        for (int i = 0; i < n; i++) all.add(new ArrayList<>());
        // Las variantes solo hacen falta para las técnicas que casi no salen: cambian el orden de los pasos.
        // Se reúne el doble de lo que se pide: con lo justo no hay donde elegir y la lección no subiría de dificultad.
        for (int round = 0; round < 6; round++) {
            int seed = round * bank.size();
            boolean variant = round > 0;
            List<List<Found>> batch = IntStream.range(0, bank.size()).parallel()
                    .mapToObj(i -> scan(bank.get(i), variant, seed + i)).toList();
            for (List<Found> l : batch) for (Found f : l) all.get(f.drill.lesson).add(f);
            if (all.stream().allMatch(l -> l.size() >= 2 * want)) break;
        }
        List<String> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            List<Found> l = all.get(i), mid = l.stream().filter(f -> f.empty >= 25 && f.empty <= 52).toList();
            if (mid.size() >= want) l = new ArrayList<>(mid);
            // Una cadena más larga no enseña más y cuesta seguirla en la pantalla.
            List<Found> brief = l.stream().filter(f -> f.chain <= MAX_CHAIN).toList();
            if (brief.size() >= want) l = new ArrayList<>(brief);
            // Medir el esfuerzo es lento: basta con una muestra repartida entre tableros llenos y vacíos.
            l.sort(Comparator.comparingInt(Found::chain).thenComparingInt(Found::empty));
            List<Found> pool = l;
            int size = Math.min(SAMPLE, l.size()), take = Math.min(want, size);
            List<Ranked> ranked = IntStream.range(0, size).parallel().mapToObj(k -> pool.get(k * pool.size() / size).drill)
                    .map(d -> new Ranked(d, d.effort())).sorted(Comparator.comparingDouble(Ranked::effort)).toList();
            // Del más sencillo al más difícil, sin llegar a los casos extremos salvo que sin ellos apenas haya subida.
            int last = (int) ((size - 1) * HARDEST);
            while (last < size - 1 && ranked.get(last).effort < RISE * ranked.get(0).effort) last++;
            for (int k = 0; k < take; k++) out.add(ranked.get(take < want ? k : k * last / (take - 1)).drill.format());
            System.out.printf("%s: %d de %d, esfuerzo %.0f a %.0f%n", Lesson.ALL[i].name, take, l.size(),
                    ranked.get(0).effort, ranked.get(last).effort);
        }
        Files.write(Path.of(a[1]), out);
    }

    /** Como mucho una posición de cada técnica por sudoku. */
    static List<Found> scan(String line, boolean variant, int seed) {
        int[] v = Grid.parse(line.substring(1));
        if (variant) v = Grid.shuffle(v, new Random(seed));
        int[] c = Grid.candidates(v);
        boolean[] had = new boolean[Lesson.ALL.length];
        List<Found> l = new ArrayList<>();
        for (Step s; (s = Logic.next(v, c)) != null; s.apply(v, c)) {
            int i = Lesson.index(s.name), empty = 0;
            if (i < 0 || had[i]) continue;
            // Sin notas a la vista, colocar no puede depender de descartes anteriores.
            if (s.places() && !Arrays.equals(c, Grid.candidates(v))) continue;
            for (int x : v) if (x == 0) empty++;
            if (s.places() && (empty < 25 || empty > 52)) continue;
            had[i] = true;
            l.add(new Found(new Drill(i, v.clone(), c.clone()), s.chain.length, empty));
        }
        return l;
    }
}
