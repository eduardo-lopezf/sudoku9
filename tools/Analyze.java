import app.sudokunueve.engine.Grid;
import app.sudokunueve.engine.Logic;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mide la dificultad. Entrada: líneas "grupo etiqueta id sudoku". Uso: Analyze archivo [detalle] */
public class Analyze {
    public static void main(String[] a) throws Exception {
        Map<String, List<Logic.Profile>> groups = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of(a[0]))) {
            String[] p = line.trim().split("\\s+");
            if (p.length != 4 || p[3].length() != 81) continue;
            Logic.Profile r = Logic.profile(Grid.parse(p[3]));
            groups.computeIfAbsent(p[0], k -> new ArrayList<>()).add(r);
            if (a.length > 1) System.out.printf("%s %s #%s pistas=%d nivel=%d muro=%d duros=%d contra=%d carga=%d %s%n",
                    p[0], p[1], p[2], r.clues, r.level, r.wall, r.hard, r.contradictions, r.load, r.steps);
        }
        System.out.println("grupo     n | pistas |  muro | duros | contra | carga media y cuartiles | grados -1..8");
        groups.forEach((g, l) -> {
            int[] load = l.stream().mapToInt(r -> r.load).sorted().toArray(), grade = new int[10];
            for (Logic.Profile r : l) grade[Logic.grade(r) + 1]++;
            int n = load.length;
            System.out.printf("%-6s %4d | %6.1f | %5.1f | %5.1f | %6.1f | %5.1f [%d %d %d] | %s%n", g, n,
                    l.stream().mapToInt(r -> r.clues).average().orElse(0), l.stream().mapToInt(r -> r.wall).average().orElse(0),
                    l.stream().mapToInt(r -> r.hard).average().orElse(0), l.stream().mapToInt(r -> r.contradictions).average().orElse(0),
                    Arrays.stream(load).average().orElse(0), load[n / 4], load[n / 2], load[n * 3 / 4], Arrays.toString(grade));
        });
    }
}
