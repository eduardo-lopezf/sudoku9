package app.sudokunueve.engine;

/** Grados simbólicos del juego, que se ganan en orden, inspirados en los kyū y dan de las artes marciales japonesas. */
public final class Grade {
    /** Los nombres japoneses no se traducen y se tratan como nombres propios, con mayúscula inicial. */
    public static final String[] KANJI = {"無級", "級", "初段", "二段", "三段", "四段", "五段", "十段", "十五段"},
            NAME = {"Mukyū", "Kyū", "Shodan", "Nidan", "Sandan", "Yondan", "Godan", "Jūdan", "Jūgodan"};
    /** Felicitación al conseguir cada grado y qué significa su nombre. */
    public static final String[] CHEER = {
            "¡Ya eres cinturón blanco!",
            "¡Ya eres cinturón verde!",
            "¡Ya eres cinturón negro!",
            "¡Segundo dan!",
            "¡Tercer dan!",
            "¡Cuarto dan!",
            "¡Quinto dan!",
            "¡Décimo dan!",
            "¡Decimoquinto dan!"},
            MEANING = {
            "Mukyū (無級) significa «sin grado». Es el cinturón blanco: el de quien empieza y tiene todo el camino por delante. Ya has dado el primer paso.",
            "Kyū (級) significa «clase». Son los grados de quien aprende, antes del cinturón negro. Tu constancia ya da fruto.",
            "Shodan (初段) significa «primer grado». No es la meta, sino el comienzo: ya dominas la base y ahora empieza lo mejor.",
            "Nidan (二段) significa «segundo grado». Ya no solo colocas números: sabes descartar y mirar más lejos.",
            "Sandan (三段) significa «tercer grado». Has resuelto cinco Maestros: pocos sudokus se te van a resistir.",
            "Yondan (四段) significa «cuarto grado». Has entrado en los niveles extremos, donde la paciencia vale tanto como la técnica.",
            "Godan (五段) significa «quinto grado». Sigues el hilo de un razonamiento largo sin perderte: eso es maestría.",
            "Jūdan (十段) significa «décimo grado», el más alto en muchas artes marciales. Has completado diez sudokus del nivel más difícil.",
            "Jūgodan (十五段) significa «decimoquinto grado», el más alto de Sudoku Nueve. Con muy pocos números has llegado hasta la cima."};
    /** Qué suele representar cada grado en las artes marciales. Los textos están también en docs/grados.md. */
    public static final String[] STANDS = {
            "El principiante que empieza a practicar y todavía no tiene grado",
            "La etapa de aprendizaje, antes del cinturón negro. Suele tener varios escalones; la app los reúne en uno",
            "El dominio de la base. El kanji 初 (sho) significa «comienzo»: a partir de aquí empieza el estudio en serio",
            "Afianzar la base: lo aprendido empieza a salir con soltura",
            "Madurez técnica: dominar las técnicas y adaptarlas a cada situación",
            "El paso de practicante avanzado a experto, a menudo ya capaz de enseñar",
            "Maestría: comprender el porqué, no solo el cómo",
            "La cima en muchas artes marciales, reservada a poquísimas personas",
            "Un grado más allá de la escala habitual, que muy pocas escuelas usan"};
    /** Estrellas: plateadas hasta yondan y doradas en jūgodan. */
    public static final int[] STARS = {0, 0, 0, 1, 2, 3, 0, 0, 5};
    /** Kyū no se gana en un nivel, sino con lecciones de técnicas, lecciones de manejo, Fáciles sin errores ni ayudas y su examen. */
    public static final int KYU = 1, LESSONS = 3, CLEAN = 3;
    /** Desde kyū hay, además, un examen final después de los sudokus. */
    public static final int SHODAN = 2, NIDAN = 3, SANDAN = 4, YONDAN = 5, GODAN = 6, FIRST_EXAM = KYU;
    /** Sudokus de su nivel que hay que completar sin errores ni ayudas; en mukyū, uno cualquiera, y en kyū, Fáciles. */
    private static final int[] PUZZLES = {1, CLEAN, 3, 5, 5, 6, 7, 10, 15};

    /** Lecciones de técnicas de cada senda, [desde, hasta): obligatorias hasta yondan; godan y jūdan repasan las últimas. */
    public static final int[][] TRAIL = {{0, 0}, {0, LESSONS}, {3, 7}, {7, 11}, {11, 15}, {15, 19}, {17, 19}, {17, 19}, {0, 0}};

    /** Lecciones de manejo de cada senda, [desde, hasta). Todas son obligatorias. */
    public static final int[][] SKILLS = {{0, 0}, {0, 2}, {2, 4}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}, {0, 0}};

    /** Senda de una lección de manejo. */
    public static int skillTrail(int skill) { return skill < SKILLS[KYU][1] ? KYU : SHODAN; }

    /** Si hay que completar las lecciones de técnicas de una senda. */
    public static boolean required(int level) { return level <= YONDAN; }

    /** Lecciones que hay que completar para un grado, de técnicas y de manejo. */
    public static int lessons(int level) {
        return (required(level) ? TRAIL[level][1] - TRAIL[level][0] : 0) + SKILLS[level][1] - SKILLS[level][0];
    }

    /** Primera senda que incluye una lección de técnica. */
    public static int trailOf(int lesson) {
        for (int l = 0; l < TRAIL.length; l++) if (lesson >= TRAIL[l][0] && lesson < TRAIL[l][1]) return l;
        throw new IllegalArgumentException(String.valueOf(lesson));
    }

    private Grade() { }

    public static boolean exam(int level) { return level >= FIRST_EXAM; }

    public static int puzzles(int level) { return PUZZLES[level]; }

    /** Lo que hay que completar antes del examen final, si lo hay. */
    public static int before(int level) { return PUZZLES[level] + lessons(level); }

    /** Todo lo que pide un grado: el examen cuenta como un reto más. */
    public static int need(int level) { return before(level) + (exam(level) ? 1 : 0); }

    /**
     * Añade los grados que ya tocan. Van en orden: ninguno se consigue sin el anterior.
     *
     * @param bits un bit por cada grado conseguido
     * @param done lo que se lleva hecho para cada uno
     */
    public static int award(int bits, int[] done) {
        for (int l = 0; l < PUZZLES.length; l++) {
            if ((bits >> l & 1) == 1) continue;
            if (done[l] < need(l)) break;
            bits |= 1 << l;
        }
        return bits;
    }
}
