package app.sudokunueve.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Conocimiento: las ideas que se ganan con una partida limpia de cada nivel y las preguntas del examen final de Kyū, que salen de las de Fácil. */
public final class Wisdom {
    /** Preguntas de un examen; hay que acertarlas todas. */
    public static final int QUESTIONS = 3;

    /** Las frases de Fácil. Se guarda un bit por cada frase vista: no puede haber más de 31 ni cambiar su orden. */
    public static final String[] FACTS = {
            "«Sudoku» se escribe 数独: 数 (sū) es «número» y 独 (doku), «solo» o «único». Cada número es único en su fila, su columna y su bloque.",
            "«Sudoku» acorta una frase japonesa que viene a decir: «los números deben estar solteros». Ninguno admite pareja en su fila, su columna ni su bloque.",
            "El sudoku moderno nació en Estados Unidos: se publicó en 1979 con el nombre de «Number Place» y se atribuye a Howard Garns, un arquitecto jubilado.",
            "El nombre «sudoku» nació en Japón en los años ochenta. Se lo debemos a Maki Kaji, de la editorial Nikoli, a quien llaman el padre del sudoku.",
            "En Japón el sudoku también se conoce como «nanpure», que acorta su primer nombre: «Number Place».",
            "Wayne Gould, un juez jubilado de Hong Kong, creó un programa que fabricaba sudokus. The Times empezó a publicarlos en 2004 y la afición dio la vuelta al mundo.",
            "Con menos de 17 números iniciales, ningún sudoku tiene una sola solución. Lo demostró en 2012 un equipo de Dublín tras una enorme búsqueda por ordenador.",
            "Hay más de 6.600 trillones de sudokus completos distintos. Es muy difícil que dos personas llenen por azar el mismo tablero.",
            "En el sudoku no se calcula nada: con nueve letras o nueve dibujos sería el mismo juego. Es lógica, no aritmética.",
            "En el siglo XVIII, el matemático Leonhard Euler estudió los cuadrados latinos, donde nada se repite en filas ni columnas. El sudoku les añade los bloques.",
            "El Día Internacional del Sudoku es el 9 de septiembre: el día 9 del mes 9, como las nueve filas, columnas y bloques.",
            "El primer Campeonato Mundial de Sudoku se celebró en 2006 en Lucca, Italia. Lo ganó la checa Jana Tylová.",
            "Un sudoku bien hecho tiene una sola solución. Por eso no hace falta adivinar: siempre hay un porqué.",
            "Kyū (級) significa «clase» y reúne los grados de quien aprende. Un sudoku Fácil es lo mismo: ahí se forma la mirada que usarás en los difíciles.",
            "En muchas artes marciales, los grados Kyū se cuentan hacia atrás, hasta llegar al 1. En un sudoku Fácil también avanzas restando: cada celda que llenas es una menos.",
            "Kihon (基本) son los fundamentos que se repiten hasta que salen solos. En el sudoku Fácil, tu Kihon es mirar fila, columna y bloque.",
            "Shoshin (初心) es la mente de principiante: mirar sin dar nada por sabido. Hasta en un sudoku Fácil, el número que falta aparece cuando miras de nuevo.",
            "Una kata (型) se practica despacio antes que deprisa. Con un sudoku Fácil pasa igual: primero limpio y después rápido.",
            "Zanshin (残心) es la atención que sigue después del golpe. Tras escribir un número, mira qué ha cambiado a su alrededor: ahí suele estar el siguiente.",
            "Un cinturón no se gana con un gran golpe, sino con muchos entrenamientos. Un sudoku Fácil tampoco: se resuelve con muchos pasos pequeños y seguros."};

    /** Las ideas de los demás niveles, desde Medio. Vienen de docs/trofeos.md y, como las frases, no pueden cambiar de orden: las nuevas, al final. */
    public static final String[][] IDEAS = {
            // Medio
            {"Cada número que colocas lo descarta en todas las celdas vacías de su fila, su columna y su bloque. Ningún paso es pequeño.",
                    "Ma (間) es el espacio entre las cosas. En el sudoku, las celdas vacías también hablan: la que menos opciones deja es la que pide turno.",
                    "Cambia todos los 1 por 2 y todos los 2 por 1: el sudoku sigue siendo válido. Hay 362.880 maneras de renombrar los nueve números, y ninguna cambia la lógica.",
                    "Cuando una fila se resiste, cambia de sitio. Lo que resuelvas allí puede abrir lo de aquí.",
                    "La prisa mira nueve celdas a la vez. La calma mira una y la ve.",
                    "En la música, el silencio también lleva el ritmo. Entre un número y el siguiente hay un ma (間). No es tiempo perdido: es donde aparece la próxima jugada.",
                    "Heijōshin (平常心) es la mente de cada día, serena y sin sobresaltos. Pon el último número con la misma calma que el primero.",
                    "Cada celda tiene 20 vecinas: 8 en su fila, 8 en su columna y 4 más en su bloque. Por eso un solo número puede aclarar tantos huecos.",
                    "Gira el tablero un cuarto de vuelta. Las filas pasan a ser columnas, los bloques siguen siendo bloques y las reglas se cumplen igual. En matemáticas, eso es una simetría."},
            // Difícil
            {"Una nota no es una duda. Es una posibilidad que todavía no has podido descartar.",
                    "Kamae (構え) es la guardia. Antes de moverse, uno se coloca. Tus notas son esa postura: quien las cuida ya ha empezado a resolver.",
                    "Si dos celdas de una fila solo admiten el 3 y el 7, esos números ya tienen casa, aunque no sepas cuál va en cada una. Es el principio del palomar: dos números para dos celdas no dejan sitio a nadie más.",
                    "Escribir una nota cuesta un segundo. Recordar todas las que no escribiste, la partida entera.",
                    "Tachar también es avanzar: cada candidato que descartas acerca el número que queda.",
                    "Shodan (初段) lleva el kanji 初, «comienzo». Dominar la base no cierra el camino: te permite, por fin, empezar a recorrerlo.",
                    "Quien monta guardia no sabe por dónde vendrá el ataque, y por eso cuida todos los lados. Unas notas completas hacen lo mismo: no adivinan, están preparadas.",
                    "Si en un bloque el 5 solo cabe en una fila, el 5 de esa fila está en ese bloque. No sabes en qué celda, pero ya puedes borrarlo del resto de la fila. Saber a medias también es saber.",
                    "Mete diez palomas en nueve nidos: en alguno habrá dos. Con esa idea tan simple se justifican las parejas, los tríos y muchas otras demostraciones."},
            // Experto
            {"Si no sabes qué número va en una celda, pregunta en qué celda va un número.",
                    "Todo tiene omote (表), lo que se muestra, y ura (裏), lo que queda detrás. Cuando una fila no te diga nada, no mires más fuerte: mírala desde el otro lado.",
                    "En una fila con siete celdas vacías, un trío desnudo deja un cuarteto oculto en las otras cuatro. No son dos hallazgos, sino uno visto por sus dos caras. En matemáticas se llama dualidad.",
                    "Descartar es quitar lo que no puede ser hasta que solo queda lo que es.",
                    "Dos personas miran la misma fila. Una ve celdas; la otra, números. Quien sabe cambiar de mirada ve más que ambas.",
                    "El reverso de una tela enseña cómo está tejido el dibujo. Ura (裏) es ese reverso: lo que una fila no muestra suele explicar lo que muestra.",
                    "Nidan (二段) es el segundo grado, y el segundo paso enseña algo que el primero no puede: hay más de una forma de mirar lo mismo.",
                    "En dos filas, el 6 solo cabe en las mismas dos columnas. No sabes en qué esquinas está, pero ocupará las dos columnas, así que sobra en el resto de ellas. Eso es un X-Wing.",
                    "No hace falta buscar grupos de cinco. Si cinco celdas vacías de nueve forman un grupo desnudo, las otras cuatro forman uno oculto. Siempre hay una cara más pequeña."},
            // Maestro
            {"Quien repite una técnica la conoce. Quien la reconoce sin buscarla la ha hecho suya.",
                    "Shuhari (守破離): seguir la forma, romperla, dejarla. Al principio buscas la técnica en el tablero. Un día, el tablero te la enseña.",
                    "Un sudoku es un mapa de 81 puntos con 810 uniones. Resolverlo es pintarlo con nueve colores sin que dos puntos unidos compartan color. Los números solo son los nombres de los colores.",
                    "La técnica que hoy te cuesta ver puede ser mañana la primera que mires.",
                    "Conocer muchas técnicas ayuda. Saber cuál toca ahora solo te lo dice el tablero.",
                    "En shu (守), la primera etapa, se copia sin cambiar nada. No es falta de ideas: es darle tiempo a la forma para que te enseñe por qué es así.",
                    "Ri (離) es alejarse de la forma, no olvidarla. Quien ya no piensa en el nombre de la técnica la sigue usando; solo ha dejado de necesitar que se lo recuerden.",
                    "Con cuatro colores se pinta cualquier mapa sin que dos países con frontera común compartan color. El sudoku necesita nueve, porque las nueve celdas de una fila son vecinas todas entre sí.",
                    "Una celda admite 1 o 2. Si es 1, cierta vecina será 3; si es 2, lo será otra. En los dos casos hay un 3 en una de ellas. Eso es un XY-Wing: no sabes qué camino se toma, pero sí adónde lleva."},
            // Extremo I
            {"Atascarse no es estar perdido. Es haber agotado lo fácil.",
                    "El carácter 忍 pone una hoja (刃) sobre un corazón (心). Ante el muro, adivinar alivia un momento; esperar y volver a mirar abre la puerta.",
                    "«Si no es aquí, es allí.» Una cadena enlaza esas frases hasta dejar dos finales posibles. No hace falta saber cuál es cierto: lo que ambos descartan queda descartado.",
                    "A veces el muro no está en el tablero, sino en mirarlo siempre del mismo modo.",
                    "Tener paciencia no es esperar a que el tablero cambie. Es seguir mirando hasta que cambie tu mirada.",
                    "Nintai (忍耐) une dos kanji que hablan de aguantar. Pero aguantar no es apretar los dientes: es conservar la calma para poder pensar.",
                    "El kanji 忍, «aguantar», es también el primero de ninja (忍者). En el nombre de quien imaginamos rápido y silencioso está escrita la resistencia.",
                    "Si A lleva a B y B lleva a C, entonces A lleva a C. Con esa regla tan sencilla se construyen cadenas de cualquier longitud. Lo difícil no es la regla, sino no soltar el hilo.",
                    "Si cuatro celdas en rectángulo y en dos bloques pudieran quedarse solo con un 3 y un 8, habría dos soluciones. Un buen sudoku tiene una, así que eso no puede pasar. El Rectángulo único convierte esa promesa en una pista."},
            // Extremo II
            {"Un error no hace ruido. Por eso conviene mirar atrás también cuando todo encaja.",
                    "Sakki (殺気) es la intención que se percibe antes del golpe. En el tablero, es notar que algo no cuadra antes de saber qué es. Cuando te pase, párate: casi siempre hay un motivo.",
                    "Supones algo, sigues sus consecuencias y llegas a un imposible. Acabas de demostrar lo contrario. Se llama reducción al absurdo, y Euclides ya la usaba hace unos 2.300 años.",
                    "Revisar no es desconfiar. Es cuidar lo que ya has hecho.",
                    "Seguir un camino falso no es perder el tiempo, si al volver sabes por qué era falso.",
                    "Godan (五段) es el quinto grado. A estas alturas ya no te distingue saber más jugadas, sino entender por qué funcionan.",
                    "Quien vigila un solo lado recibe el golpe por el otro. En un tablero difícil, mantén la vista amplia: a veces lo importante ocurre lejos de donde miras.",
                    "Un imposible enseña tanto como un acierto. Si poner un 4 deja otra celda sin ningún número posible, ese 4 queda descartado con la misma certeza que si ya hubiera un 4 en su fila.",
                    "¿Hay un número primo mayor que todos? Si lo hubiera, multiplica todos los primos y suma 1: ninguno divide al resultado, así que falta alguno. Con un argumento parecido, Euclides mostró que los primos no se acaban."},
            // Extremo III
            {"Una jugada es tuya cuando puedes explicar por qué funciona.",
                    "Shihan (師範) es el maestro que sirve de ejemplo. Llegar arriba no es saber más que nadie, sino hacer que otro también pueda llegar.",
                    "Comprobar un sudoku lleno es rápido; resolverlo, no tanto. ¿Es inevitable esa distancia cuando el tablero crece sin límite? Nadie lo sabe. Es la pregunta de P frente a NP, uno de los grandes problemas abiertos de las matemáticas.",
                    "Explicar una jugada a otra persona es una buena forma de descubrir si la entendías.",
                    "El camino más corto hacia la solución no siempre es el que más enseña.",
                    "Jūdan (十段) es el décimo grado, y muchas escuelas no cuentan más allá. El maestro no deja de aprender ahí: deja de contar.",
                    "Un buen maestro no resuelve el tablero por ti. Señala una celda, calla y te deja el gusto de verlo.",
                    "Un ordenador resuelve un sudoku de 9 × 9 en un instante. Lo difícil empieza al agrandar el tablero: no se conoce ningún método que siga siendo rápido por mucho que crezca.",
                    "Algunos problemas muy distintos son el mismo disfrazado. Un método rápido para sudokus de cualquier tamaño serviría también para colorear mapas complicados o encajar horarios. Eso significa ser NP-completo."},
            // Pocos números
            {"Lo que falta también da información.",
                    "Kū (空) es el vacío, pero no la nada: es el espacio donde todo cabe. Empezaste con casi todo el tablero en blanco, y la solución ya estaba ahí.",
                    "Con 17 números bien elegidos puede bastar para una solución única. Con 77 mal elegidos puede haber dos. No importa solo cuánto sabes, sino qué sabes.",
                    "Con poco basta, si es lo justo.",
                    "Un tablero casi vacío no te da menos. Te deja más por descubrir.",
                    "Un cuenco sirve por su hueco. En un tablero casi vacío, cada celda libre no es una falta, sino un sitio donde algo puede aparecer.",
                    "Tierra, agua, fuego, viento y vacío. Los cuatro primeros se ven o se sienten; el quinto es el espacio que los deja estar. En el tablero, también es lo último que se aprende a mirar.",
                    "Nadie encontrará un sudoku de 16 números con solución única. Se sabe porque un ordenador revisó todos los casos necesarios. Algunas verdades se alcanzan con una idea; otras, con paciencia.",
                    "Quita números de un sudoku hasta que quitar cualquier otro permita una segunda solución. Has llegado a un sudoku minimal: no le sobra nada. Puede tener 17 números o bastantes más."}};

    /** Las enseñanzas de los grados que siguen en el nivel del anterior: se regalan juntas al ganar cada uno. */
    public static final String[][] TAUGHT = {
            // Rokudan
            {"El último número merece la misma mirada que el primero.",
                    "Zanshin (残心) une «permanecer» y «corazón». El sudoku se acaba, pero la atención se queda un momento más.",
                    "Cada fila completa suma 45, pero sumar 45 no prueba que esté bien: nueve cincos también lo suman. Una comprobación puede avisar de un error sin garantizar un acierto."},
            // Nanadan
            {"Demasiado cerca ves una celda; demasiado lejos, solo un tablero.",
                    "Maai (間合い) es la distancia entre dos que se enfrentan. En el sudoku también se ajusta: acércate para comprobar y aléjate para descubrir.",
                    "Dos sudokus completos y distintos nunca se diferencian en una sola celda: como mínimo, en cuatro. Entre dos soluciones siempre hay una distancia."},
            // Hachidan
            {"Si un camino se cierra, el tablero no se ha cerrado.",
                    "Henka (変化) es «cambio». Una técnica aprendida es un punto de partida: cada tablero te pide su propia versión.",
                    "Gira, refleja, reordena y cambia los números: muchos sudokus completos son el mismo disfrazado. Sin contar disfraces, quedan 5.472.730.538."},
            // Kudan
            {"La dificultad está en el tablero. La calma la pones tú.",
                    "Fudōshin (不動心) es «corazón que no se mueve». No es no sentir la duda, sino no dejar que ella escriba el número.",
                    "Dos personas resuelven el mismo sudoku en distinto orden y llegan al mismo final. Cambia el camino, no la solución: en matemáticas, lo que no cambia se llama invariante."},
            // Jūichidan
            {"Un número seguro sostiene a todos los que vienen después.",
                    "La tierra (地) no tiene prisa ni se aparta. Apoya cada jugada en algo que ya sepas y podrás levantar encima todo lo demás.",
                    "Todo el sudoku descansa en tres reglas: no repetir en fila, columna ni bloque. En matemáticas, esas bases que se aceptan al empezar se llaman axiomas."},
            // Jūnidan
            {"El agua no discute con la piedra: la rodea.",
                    "El agua (水) toma la forma del recipiente sin dejar de ser agua. Cambia de técnica cuando el tablero lo pida, pero no de cuidado.",
                    "Intercambia dos filas de la misma banda de tres bloques: el sudoku sigue siendo válido. Si son de bandas distintas, casi siempre se rompe. No todo cambio conserva la forma."},
            // Jūsandan
            {"Cuando la razón está completa, esperar ya no añade nada.",
                    "El fuego (火) alumbra y también quema. Decide deprisa cuando veas el porqué, nunca para dejar de buscarlo.",
                    "Diez celdas con dos opciones dan 1.024 combinaciones. Decide una con certeza y quedan, como mucho, 512. Cada decisión segura reduce al menos a la mitad lo que falta por explorar."},
            // Jūyondan
            {"Cuanto menos cargas, más lejos miras.",
                    "El viento (風) no se ve, pero mueve las hojas. Un número tampoco actúa solo en su celda: fíjate en lo que mueve a su alrededor.",
                    "Si en un sudoku faltan dos números entre los iniciales, puedes intercambiarlos en la solución y obtener otra. Por eso hacen falta al menos ocho números distintos."}};

    /** Una pregunta: la primera respuesta es la buena y la frase la explica. */
    public static final class Question {
        public final int fact;
        public final String ask;
        public final String[] answers;

        Question(int fact, String ask, String... answers) {
            this.fact = fact;
            this.ask = ask;
            this.answers = answers;
        }
    }

    /** La primera, la del nombre, sale siempre. */
    public static final Question[] ALL = {
            new Question(0, "«Sudoku» se escribe 数独. ¿Qué significan sus dos kanji?", "Número y único", "Nueve y cuadrado", "Juego y mente"),
            new Question(1, "«Sudoku» acorta una frase japonesa. ¿Qué viene a decir?", "Los números deben estar solteros", "Nueve caminos llevan a la cima", "Quien busca, encuentra"),
            new Question(2, "¿En qué país se publicó por primera vez el sudoku moderno?", "Estados Unidos", "Japón", "China"),
            new Question(3, "¿En qué país recibió el sudoku su nombre actual?", "Japón", "Corea", "Estados Unidos"),
            new Question(6, "¿Cuántos números iniciales necesita, como mínimo, un sudoku con una sola solución?", "17", "9", "27"),
            new Question(8, "¿Qué hace falta para resolver un sudoku?", "Lógica", "Sumas y restas", "Suerte"),
            new Question(10, "¿Cuándo es el Día Internacional del Sudoku?", "El 9 de septiembre", "El 1 de enero", "El 3 de marzo"),
            new Question(12, "¿Cuántas soluciones tiene un sudoku bien hecho?", "Una", "Nueve", "Depende de quien lo resuelva"),
            new Question(13, "¿Qué significa Kyū (級)?", "Clase", "Maestro", "Cinturón negro"),
            new Question(15, "¿Qué es el Kihon (基本)?", "Los fundamentos", "El saludo final", "Un golpe secreto")};

    private Wisdom() { }

    /** Grupos de ideas: uno por nivel de {@link Logic#LEVELS} y, detrás, uno por cada grado de {@link #TAUGHT}. */
    public static final int GROUPS = 1 + IDEAS.length + TAUGHT.length;

    /** Las ideas de un grupo. */
    public static String[] of(int group) { return group == 0 ? FACTS : group <= IDEAS.length ? IDEAS[group - 1] : TAUGHT[group - 1 - IDEAS.length]; }

    /** Si las ideas de un grupo se regalan con un grado, en vez de ganarse con partidas. */
    public static boolean taught(int group) { return group > IDEAS.length; }

    /** Si todo el pergamino de una senda se regala al ganar su grado. */
    public static boolean gift(int trail) { return trail == 0 || taught(SCROLL[trail][0]); }

    /** Primera senda cuyo pergamino guarda un grupo. */
    public static int trail(int group) {
        for (int t = 0; t < SCROLL.length; t++) for (int g : SCROLL[t]) if (g == group) return t;
        return -1;
    }

    /** Un bit por cada una de las cinco frases que se regalan con el grado Mukyū: el nombre, la lógica, la solución única, mirar fila, columna y bloque, y la mente de principiante. */
    public static final int GIFT = 1 << 0 | 1 << 8 | 1 << 12 | 1 << 15 | 1 << 16;

    /** Grupos cuyas ideas guarda el pergamino de cada senda. El de Mukyū solo tiene las regaladas; el de Kyū, las demás de Fácil y las de Medio, que no tiene grado propio. Los grados que siguen en el nivel del anterior guardan sus enseñanzas. */
    public static final int[][] SCROLL = {{0}, {0, 1}, {2}, {3}, {4}, {5}, {6}, {9}, {10}, {11}, {12}, {7}, {13}, {14}, {15}, {16}, {8}};

    /** Qué ideas de un grupo van en el pergamino de una senda, un bit por cada una. */
    public static int mask(int trail, int level) {
        int all = (1 << of(level).length) - 1;
        return level > 0 ? all : trail == 0 ? GIFT : all & ~GIFT;
    }

    /** Una de las n ideas de un nivel, al azar entre las que faltan por ver; cuando ya se han visto todas, cualquiera. */
    public static int pick(int seen, int n, Random r) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < n; i++) if ((seen >> i & 1) == 0) l.add(i);
        return l.isEmpty() ? r.nextInt(n) : l.get(r.nextInt(l.size()));
    }

    /** Preguntas de un examen, sin repetir: la del nombre y otras, primero de las frases ya vistas. */
    public static Question[] exam(int seen, Random r) {
        List<Question> l = new ArrayList<>();
        for (int i = 1; i < ALL.length; i++) l.add(ALL[i]);
        Collections.shuffle(l, r);
        l.sort((x, y) -> (seen >> y.fact & 1) - (seen >> x.fact & 1));
        l.add(0, ALL[0]);
        return l.subList(0, QUESTIONS).toArray(new Question[0]);
    }

    /** Orden al azar en que se muestran las respuestas. */
    public static int[] order(Question q, Random r) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < q.answers.length; i++) l.add(i);
        Collections.shuffle(l, r);
        int[] a = new int[l.size()];
        for (int i = 0; i < a.length; i++) a[i] = l.get(i);
        return a;
    }
}
