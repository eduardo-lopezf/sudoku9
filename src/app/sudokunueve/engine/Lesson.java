package app.sudokunueve.engine;

/** Explicación general de cada técnica, en el orden en que conviene aprenderlas. */
public final class Lesson {
    /** Nombre de la técnica, igual que en {@link Step#name}. */
    public final String name;
    /** Nivel de {@link Logic#LEVELS} en el que empieza a hacer falta. */
    public final int level;
    /** Si la técnica coloca un número en vez de descartar candidatos. */
    public final boolean places;
    public final String idea, how;

    private Lesson(String name, int level, String idea, String how) {
        this.name = name;
        this.level = level;
        this.places = level < 2;
        this.idea = idea;
        this.how = how;
    }

    /** El orden identifica las posiciones de assets/practice.txt: añade las nuevas al final. */
    public static final Lesson[] ALL = {
        new Lesson("Última celda libre", 0,
                "Si a una fila, columna o bloque le falta una sola celda, en ella va el único número que no está.",
                "Busca las filas, columnas y bloques más llenos y repasa del 1 al 9 qué número falta."),
        new Lesson("Único oculto", 0,
                "Cada número tiene que aparecer en cada fila, columna y bloque. Si solo le queda un sitio posible, va ahí.",
                "Elige un número que ya salga muchas veces. Mira qué filas y columnas tapa en un bloque donde falte y comprueba si queda una sola celda."),
        new Lesson("Único candidato", 1,
                "Si la fila, la columna y el bloque de una celda ya contienen ocho números distintos, solo le queda uno.",
                "Busca celdas vacías rodeadas de muchos números y descarta del 1 al 9 los que ya ve."),
        new Lesson("Candidatos alineados", 2,
                "Si en un bloque un número solo cabe en una misma fila o columna, estará en ese tramo. Puedes descartarlo en el resto de esa línea.",
                "Elige un número y mira bloque por bloque. Si sus dos o tres posiciones forman una línea, síguela fuera del bloque."),
        new Lesson("Candidatos confinados", 2,
                "Es el caso contrario: si en una fila o columna un número solo cabe dentro de un bloque, puedes descartarlo en las demás celdas de ese bloque.",
                "Elige un número y mira fila por fila y columna por columna. Si todas sus posiciones caen en un bloque, limpia el resto del bloque."),
        new Lesson("Pareja desnuda", 2,
                "Dos celdas de una misma fila, columna o bloque que solo admiten los mismos dos números se los quedan. Nadie más puede usarlos ahí.",
                "Busca celdas con dos candidatos y comprueba si otra de su fila, columna o bloque tiene los mismos."),
        new Lesson("Pareja oculta", 2,
                "Si dos números solo caben en las mismas dos celdas de una fila, columna o bloque, esas celdas son para ellos. Puedes borrar sus demás candidatos.",
                "Busca números que aparezcan solo dos veces en una fila, columna o bloque y mira si dos de ellos comparten celdas."),
        new Lesson("Trío desnudo", 3,
                "Tres celdas que entre todas solo admiten tres números se los reparten. No hace falta que cada una tenga los tres.",
                "Fíjate en celdas con dos o tres candidatos de una misma fila, columna o bloque: 12, 23 y 13 también forman un trío."),
        new Lesson("Trío oculto", 3,
                "Si tres números solo caben en las mismas tres celdas de una fila, columna o bloque, esas celdas no pueden contener otra cosa.",
                "Busca los números que aparecen dos o tres veces y comprueba si tres de ellos ocupan solo tres celdas."),
        new Lesson("X-Wing", 3,
                "Si en dos filas un número solo cabe en las mismas dos columnas, ocupará esas columnas. Puedes descartarlo en el resto de ambas. También vale al revés.",
                "Resalta un número y busca filas donde solo tenga dos posiciones. Si dos filas coinciden en columnas, tienes el rectángulo."),
        new Lesson("Cuarteto desnudo", 3,
                "Cuatro celdas que entre todas solo admiten cuatro números se los reparten, y los descartas en el resto de esa fila, columna o bloque.",
                "Búscalo donde queden muchas celdas vacías. Junta celdas de pocos candidatos sin pasar de cuatro números distintos."),
        new Lesson("Rascacielos", 4,
                "Dos filas tienen un número en solo dos sitios, y uno de esos sitios comparte columna. Al menos una de las otras dos puntas llevará el número. También vale con columnas.",
                "Es un X-Wing con una esquina desplazada. Cuando lo encuentres, mira qué celdas ven las dos puntas sueltas."),
        new Lesson("XY-Wing", 4,
                "Una celda central con XY ve a otra con XZ y a otra con YZ. Valga X o Y, una de las dos alas será Z.",
                "Parte de una celda con dos candidatos y busca alas que compartan uno distinto cada una y tengan el mismo tercero. Descártalo donde vean ambas."),
        new Lesson("XYZ-Wing", 4,
                "Como el XY-Wing, pero la celda central también admite Z. Una de las tres celdas será Z.",
                "Busca una celda con tres candidatos y dos alas con dos de ellos cada una. El descarte tiene que ver a las tres celdas, así que estará cerca del centro."),
        new Lesson("Pez espada", 4,
                "Es un X-Wing de tres líneas: en tres filas, un número solo cabe en las mismas tres columnas. Puedes descartarlo en el resto de ellas. También vale al revés.",
                "Resalta un número y busca tres filas con dos o tres posiciones que, juntas, ocupen solo tres columnas."),
        new Lesson("Rectángulo único", 5,
                "Un sudoku tiene una sola solución. Si cuatro celdas en dos filas, dos columnas y dos bloques quedaran con la misma pareja, habría dos. La celda con candidatos de más evita ese caso.",
                "Busca tres esquinas con la misma pareja. En la cuarta puedes descartar esos dos números."),
        new Lesson("W-Wing", 5,
                "Dos celdas alejadas tienen la misma pareja. Si uno de esos números solo cabe en dos sitios de una línea o bloque, y cada sitio ve a una de ellas, no pueden llevarlo las dos a la vez.",
                "Busca parejas iguales que no se vean. Después, busca un enlace entre ambas. El otro número se descarta donde vean las dos."),
        new Lesson("Cadena de un número", 5,
                "Sigues un solo número por celdas enlazadas: si aquí no, entonces allí. Al final, uno de los dos extremos tiene que llevarlo.",
                "Resalta un número y busca filas, columnas o bloques donde solo tenga dos sitios. Únelos y mira qué celdas ven ambos extremos."),
        new Lesson("Cadena XY", 5,
                "Recorres celdas de dos candidatos. Si la primera no es Z, cada una fuerza la siguiente y la última acaba siendo Z.",
                "Empieza en una celda de dos candidatos y salta a otra que comparta un número. Busca acabar con el mismo candidato con el que empezaste."),
    };

    /** Posición en ALL, o -1. */
    public static int index(String name) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].name.equals(name)) return i;
        return -1;
    }
}
