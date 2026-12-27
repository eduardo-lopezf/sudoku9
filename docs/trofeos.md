# El sistema de trofeos de Sudoku Nueve

26 de diciembre de 2026

El verdadero trofeo de una partida limpia es una idea breve que el jugador se lleva consigo. La imagen celebra el logro; el conocimiento le da sentido.

## Qué se gana

Cada idea es un trofeo de sabiduría. El grado Mukyū regala los cinco más básicos y, desde entonces, cada partida limpia entrega uno de su nivel. La propuesta lo extiende a los demás grados y a los trofeos del mes. Una partida es limpia cuando se termina sin errores, sin Pista y sin Auto.

| Logro | Imagen, ya existe | Conocimiento propuesto | Extensión |
| --- | --- | --- | --- |
| Grado Mukyū | Parche del grado | **Un regalo:** los cinco trofeos de sabiduría más básicos | 5 ideas |
| Grados de Rokudan a Kudan y de Jūichidan a Jūyondan | Parche del grado | **Un regalo:** las tres enseñanzas del grado | 3 ideas |
| Partida limpia | Estrella de «Perfecto» | **Una idea:** frase, reflexión o matemática de su nivel | 1 a 3 frases |
| Grado nuevo | Parche del grado | **La enseñanza del grado:** su kanji aplicado a lo que el jugador acaba de hacer | 2 a 4 frases |
| Mes completo | Copa del mes | **Una demostración:** un porqué matemático completo, sin fórmulas | 4 a 6 frases |

Las imágenes se quedan como están. Lo que cambia es que cada una guarda algo que leer al tocarla.

## Cómo se entrega

La idea aparece al terminar, cuando el tablero aún está fresco, y habla de lo que acaba de pasar en él.

1. **Primero, lo vivido.** Si la partida exigió una técnica con idea propia, sale esa. Quien acaba de usar una pareja desnuda entiende el principio del palomar sin esfuerzo.
2. **Después, lo nuevo.** Si no la hay, sale una idea del nivel que el jugador aún no tenga. Ninguna se repite hasta completar la colección.
3. **Una sola por partida.** Dos ideas seguidas se leen peor que una.
4. **Se guarda.** Queda en el «Pergamino de Sabiduría» de su senda, dentro de «Senda del Sudoku», con un trofeo como viñeta. El de Mukyū guarda los cinco del regalo; el de Kyū, los otros 15 de Fácil y los de Medio; los demás, los de su nivel. Los ocho grados añadidos en la versión 2.37 guardan las tres enseñanzas que se regalan al ganarlos. Lleva escrito *makimono* (巻物), el nombre de los rollos horizontales japoneses de texto o pintura.
5. **Vuelve.** Las ideas ya leídas pueden reaparecer como preguntas en los exámenes, como ya ocurre en el de Kyū.

Si la partida no es limpia, la app no regaña ni enseña un hueco vacío: la idea sigue esperando. El pergamino dice cuántos trofeos se tienen y cuántos hay, sin mostrar el texto de los que faltan. Solo en el modo de prueba se ven, en gris claro.

## Qué enseña cada nivel

Cada nivel tiene un tema filosófico, el de su grado, y uno matemático. La dificultad de las ideas sube con la de los sudokus.

| Nivel | Grado | Tema filosófico | Tema matemático |
| --- | --- | --- | --- |
| Fácil | Mukyū y kyū | Los fundamentos y la mente de principiante | Origen y reglas del sudoku; ya hecho |
| Medio | Ninguno propio | *Ma* (間), el espacio entre las cosas | Vecindad y cambio de símbolos |
| Difícil | Shodan | *Kamae* (構え), prepararse antes de actuar | Principio del palomar |
| Experto | Nidan | *Omote* y *ura* (表裏), las dos caras | Dualidad |
| Maestro | Sandan | *Shuhari* (守破離), las etapas del aprendizaje | Grafos y coloración |
| Extremo I | Yondan | *Nintai* (忍耐), la perseverancia | Cadenas de implicaciones |
| Extremo II | Godan | *Sakki* (殺気), percibir antes de ver | Reducción al absurdo |
| Extremo III | Jūdan | *Shihan* (師範), enseñar con el ejemplo | Complejidad: P frente a NP |
| Pocos números | Jūgodan | *Kū* (空), el vacío | Unicidad, simetría y el mínimo de 17 |

Medio no tiene grado propio: es el sitio natural para el ritmo y la calma entre kyū y shodan.

## Las ideas de cada nivel

Son 116 ideas: cinco de regalo con Mukyū, 15 de Fácil, nueve por cada uno de los demás niveles, repartidas en tres frases, tres reflexiones y tres de matemáticas, y tres por cada uno de los ocho grados añadidos en la versión 2.37. La app usa estos mismos textos, que están en `src/app/sudokunueve/engine/Wisdom.java`. Si cambias uno, cambia también el otro y su traducción en `assets/en.txt`: `TextTest` avisa si no coinciden.

### Regalo de Mukyū

Son las cinco más básicas: el nombre, la lógica, la solución única, dónde mirar y con qué actitud. Se entregan todas juntas al ganar el grado.

- «Sudoku» se escribe 数独: 数 (sū) es «número» y 独 (doku), «solo» o «único». Cada número es único en su fila, su columna y su bloque.
- En el sudoku no se calcula nada: con nueve letras o nueve dibujos sería el mismo juego. Es lógica, no aritmética.
- Un sudoku bien hecho tiene una sola solución. Por eso no hace falta adivinar: siempre hay un porqué.
- Kihon (基本) son los fundamentos que se repiten hasta que salen solos. En el sudoku Fácil, tu Kihon es mirar fila, columna y bloque.
- Shoshin (初心) es la mente de principiante: mirar sin dar nada por sabido. Hasta en un sudoku Fácil, el número que falta aparece cuando miras de nuevo.

### Fácil

Son las otras 15, que se ganan de una en una y van en el pergamino de Kyū. Las preguntas del examen final de Kyū salen de estas y de las del regalo.

- «Sudoku» acorta una frase japonesa que viene a decir: «los números deben estar solteros». Ninguno admite pareja en su fila, su columna ni su bloque.
- El sudoku moderno nació en Estados Unidos: se publicó en 1979 con el nombre de «Number Place» y se atribuye a Howard Garns, un arquitecto jubilado.
- El nombre «sudoku» nació en Japón en los años ochenta. Se lo debemos a Maki Kaji, de la editorial Nikoli, a quien llaman el padre del sudoku.
- En Japón el sudoku también se conoce como «nanpure», que acorta su primer nombre: «Number Place».
- Wayne Gould, un juez jubilado de Hong Kong, creó un programa que fabricaba sudokus. The Times empezó a publicarlos en 2004 y la afición dio la vuelta al mundo.
- Con menos de 17 números iniciales, ningún sudoku tiene una sola solución. Lo demostró en 2012 un equipo de Dublín tras una enorme búsqueda por ordenador.
- Hay más de 6.600 trillones de sudokus completos distintos. Es muy difícil que dos personas llenen por azar el mismo tablero.
- En el siglo XVIII, el matemático Leonhard Euler estudió los cuadrados latinos, donde nada se repite en filas ni columnas. El sudoku les añade los bloques.
- El Día Internacional del Sudoku es el 9 de septiembre: el día 9 del mes 9, como las nueve filas, columnas y bloques.
- El primer Campeonato Mundial de Sudoku se celebró en 2006 en Lucca, Italia. Lo ganó la checa Jana Tylová.
- Kyū (級) significa «clase» y reúne los grados de quien aprende. Un sudoku Fácil es lo mismo: ahí se forma la mirada que usarás en los difíciles.
- En muchas artes marciales, los grados Kyū se cuentan hacia atrás, hasta llegar al 1. En un sudoku Fácil también avanzas restando: cada celda que llenas es una menos.
- Una kata (型) se practica despacio antes que deprisa. Con un sudoku Fácil pasa igual: primero limpio y después rápido.
- Zanshin (残心) es la atención que sigue después del golpe. Tras escribir un número, mira qué ha cambiado a su alrededor: ahí suele estar el siguiente.
- Un cinturón no se gana con un gran golpe, sino con muchos entrenamientos. Un sudoku Fácil tampoco: se resuelve con muchos pasos pequeños y seguros.

### Medio

- **Frase:** Cada número que colocas lo descarta en todas las celdas vacías de su fila, su columna y su bloque. Ningún paso es pequeño.
- **Reflexión:** *Ma* (間) es el espacio entre las cosas. En el sudoku, las celdas vacías también hablan: la que menos opciones deja es la que pide turno.
- **Matemáticas:** Cambia todos los 1 por 2 y todos los 2 por 1: el sudoku sigue siendo válido. Hay 362.880 maneras de renombrar los nueve números, y ninguna cambia la lógica.
- **Frase:** Cuando una fila se resiste, cambia de sitio. Lo que resuelvas allí puede abrir lo de aquí.
- **Frase:** La prisa mira nueve celdas a la vez. La calma mira una y la ve.
- **Reflexión:** En la música, el silencio también lleva el ritmo. Entre un número y el siguiente hay un *ma* (間). No es tiempo perdido: es donde aparece la próxima jugada.
- **Reflexión:** *Heijōshin* (平常心) es la mente de cada día, serena y sin sobresaltos. Pon el último número con la misma calma que el primero.
- **Matemáticas:** Cada celda tiene 20 vecinas: 8 en su fila, 8 en su columna y 4 más en su bloque. Por eso un solo número puede aclarar tantos huecos.
- **Matemáticas:** Gira el tablero un cuarto de vuelta. Las filas pasan a ser columnas, los bloques siguen siendo bloques y las reglas se cumplen igual. En matemáticas, eso es una simetría.

### Difícil

- **Frase:** Una nota no es una duda. Es una posibilidad que todavía no has podido descartar.
- **Reflexión:** *Kamae* (構え) es la guardia. Antes de moverse, uno se coloca. Tus notas son esa postura: quien las cuida ya ha empezado a resolver.
- **Matemáticas:** Si dos celdas de una fila solo admiten el 3 y el 7, esos números ya tienen casa, aunque no sepas cuál va en cada una. Es el principio del palomar: dos números para dos celdas no dejan sitio a nadie más.
- **Frase:** Escribir una nota cuesta un segundo. Recordar todas las que no escribiste, la partida entera.
- **Frase:** Tachar también es avanzar: cada candidato que descartas acerca el número que queda.
- **Reflexión:** *Shodan* (初段) lleva el kanji 初, «comienzo». Dominar la base no cierra el camino: te permite, por fin, empezar a recorrerlo.
- **Reflexión:** Quien monta guardia no sabe por dónde vendrá el ataque, y por eso cuida todos los lados. Unas notas completas hacen lo mismo: no adivinan, están preparadas.
- **Matemáticas:** Si en un bloque el 5 solo cabe en una fila, el 5 de esa fila está en ese bloque. No sabes en qué celda, pero ya puedes borrarlo del resto de la fila. Saber a medias también es saber.
- **Matemáticas:** Mete diez palomas en nueve nidos: en alguno habrá dos. Con esa idea tan simple se justifican las parejas, los tríos y muchas otras demostraciones.

### Experto

- **Frase:** Si no sabes qué número va en una celda, pregunta en qué celda va un número.
- **Reflexión:** Todo tiene *omote* (表), lo que se muestra, y *ura* (裏), lo que queda detrás. Cuando una fila no te diga nada, no mires más fuerte: mírala desde el otro lado.
- **Matemáticas:** En una fila con siete celdas vacías, un trío desnudo deja un cuarteto oculto en las otras cuatro. No son dos hallazgos, sino uno visto por sus dos caras. En matemáticas se llama dualidad.
- **Frase:** Descartar es quitar lo que no puede ser hasta que solo queda lo que es.
- **Frase:** Dos personas miran la misma fila. Una ve celdas; la otra, números. Quien sabe cambiar de mirada ve más que ambas.
- **Reflexión:** El reverso de una tela enseña cómo está tejido el dibujo. *Ura* (裏) es ese reverso: lo que una fila no muestra suele explicar lo que muestra.
- **Reflexión:** *Nidan* (二段) es el segundo grado, y el segundo paso enseña algo que el primero no puede: hay más de una forma de mirar lo mismo.
- **Matemáticas:** En dos filas, el 6 solo cabe en las mismas dos columnas. No sabes en qué esquinas está, pero ocupará las dos columnas, así que sobra en el resto de ellas. Eso es un X-Wing.
- **Matemáticas:** No hace falta buscar grupos de cinco. Si cinco celdas vacías de nueve forman un grupo desnudo, las otras cuatro forman uno oculto. Siempre hay una cara más pequeña.

### Maestro

- **Frase:** Quien repite una técnica la conoce. Quien la reconoce sin buscarla la ha hecho suya.
- **Reflexión:** *Shuhari* (守破離): seguir la forma, romperla, dejarla. Al principio buscas la técnica en el tablero. Un día, el tablero te la enseña.
- **Matemáticas:** Un sudoku es un mapa de 81 puntos con 810 uniones. Resolverlo es pintarlo con nueve colores sin que dos puntos unidos compartan color. Los números solo son los nombres de los colores.
- **Frase:** La técnica que hoy te cuesta ver puede ser mañana la primera que mires.
- **Frase:** Conocer muchas técnicas ayuda. Saber cuál toca ahora solo te lo dice el tablero.
- **Reflexión:** En *shu* (守), la primera etapa, se copia sin cambiar nada. No es falta de ideas: es darle tiempo a la forma para que te enseñe por qué es así.
- **Reflexión:** *Ri* (離) es alejarse de la forma, no olvidarla. Quien ya no piensa en el nombre de la técnica la sigue usando; solo ha dejado de necesitar que se lo recuerden.
- **Matemáticas:** Con cuatro colores se pinta cualquier mapa sin que dos países con frontera común compartan color. El sudoku necesita nueve, porque las nueve celdas de una fila son vecinas todas entre sí.
- **Matemáticas:** Una celda admite 1 o 2. Si es 1, cierta vecina será 3; si es 2, lo será otra. En los dos casos hay un 3 en una de ellas. Eso es un XY-Wing: no sabes qué camino se toma, pero sí adónde lleva.

### Extremo I

- **Frase:** Atascarse no es estar perdido. Es haber agotado lo fácil.
- **Reflexión:** El carácter 忍 pone una hoja (刃) sobre un corazón (心). Ante el muro, adivinar alivia un momento; esperar y volver a mirar abre la puerta.
- **Matemáticas:** «Si no es aquí, es allí.» Una cadena enlaza esas frases hasta dejar dos finales posibles. No hace falta saber cuál es cierto: lo que ambos descartan queda descartado.
- **Frase:** A veces el muro no está en el tablero, sino en mirarlo siempre del mismo modo.
- **Frase:** Tener paciencia no es esperar a que el tablero cambie. Es seguir mirando hasta que cambie tu mirada.
- **Reflexión:** *Nintai* (忍耐) une dos kanji que hablan de aguantar. Pero aguantar no es apretar los dientes: es conservar la calma para poder pensar.
- **Reflexión:** El kanji 忍, «aguantar», es también el primero de *ninja* (忍者). En el nombre de quien imaginamos rápido y silencioso está escrita la resistencia.
- **Matemáticas:** Si A lleva a B y B lleva a C, entonces A lleva a C. Con esa regla tan sencilla se construyen cadenas de cualquier longitud. Lo difícil no es la regla, sino no soltar el hilo.
- **Matemáticas:** Si cuatro celdas en rectángulo y en dos bloques pudieran quedarse solo con un 3 y un 8, habría dos soluciones. Un buen sudoku tiene una, así que eso no puede pasar. El Rectángulo único convierte esa promesa en una pista.

### Extremo II

- **Frase:** Un error no hace ruido. Por eso conviene mirar atrás también cuando todo encaja.
- **Reflexión:** *Sakki* (殺気) es la intención que se percibe antes del golpe. En el tablero, es notar que algo no cuadra antes de saber qué es. Cuando te pase, párate: casi siempre hay un motivo.
- **Matemáticas:** Supones algo, sigues sus consecuencias y llegas a un imposible. Acabas de demostrar lo contrario. Se llama reducción al absurdo, y Euclides ya la usaba hace unos 2.300 años.
- **Frase:** Revisar no es desconfiar. Es cuidar lo que ya has hecho.
- **Frase:** Seguir un camino falso no es perder el tiempo, si al volver sabes por qué era falso.
- **Reflexión:** *Godan* (五段) es el quinto grado. A estas alturas ya no te distingue saber más jugadas, sino entender por qué funcionan.
- **Reflexión:** Quien vigila un solo lado recibe el golpe por el otro. En un tablero difícil, mantén la vista amplia: a veces lo importante ocurre lejos de donde miras.
- **Matemáticas:** Un imposible enseña tanto como un acierto. Si poner un 4 deja otra celda sin ningún número posible, ese 4 queda descartado con la misma certeza que si ya hubiera un 4 en su fila.
- **Matemáticas:** ¿Hay un número primo mayor que todos? Si lo hubiera, multiplica todos los primos y suma 1: ninguno divide al resultado, así que falta alguno. Con un argumento parecido, Euclides mostró que los primos no se acaban.

### Extremo III

- **Frase:** Una jugada es tuya cuando puedes explicar por qué funciona.
- **Reflexión:** *Shihan* (師範) es el maestro que sirve de ejemplo. Llegar arriba no es saber más que nadie, sino hacer que otro también pueda llegar.
- **Matemáticas:** Comprobar un sudoku lleno es rápido; resolverlo, no tanto. ¿Es inevitable esa distancia cuando el tablero crece sin límite? Nadie lo sabe. Es la pregunta de P frente a NP, uno de los grandes problemas abiertos de las matemáticas.
- **Frase:** Explicar una jugada a otra persona es una buena forma de descubrir si la entendías.
- **Frase:** El camino más corto hacia la solución no siempre es el que más enseña.
- **Reflexión:** *Jūdan* (十段) es el décimo grado, y muchas escuelas no cuentan más allá. El maestro no deja de aprender ahí: deja de contar.
- **Reflexión:** Un buen maestro no resuelve el tablero por ti. Señala una celda, calla y te deja el gusto de verlo.
- **Matemáticas:** Un ordenador resuelve un sudoku de 9 × 9 en un instante. Lo difícil empieza al agrandar el tablero: no se conoce ningún método que siga siendo rápido por mucho que crezca.
- **Matemáticas:** Algunos problemas muy distintos son el mismo disfrazado. Un método rápido para sudokus de cualquier tamaño serviría también para colorear mapas complicados o encajar horarios. Eso significa ser NP-completo.

### Pocos números

- **Frase:** Lo que falta también da información.
- **Reflexión:** *Kū* (空) es el vacío, pero no la nada: es el espacio donde todo cabe. Empezaste con casi todo el tablero en blanco, y la solución ya estaba ahí.
- **Matemáticas:** Con 17 números bien elegidos puede bastar para una solución única. Con 77 mal elegidos puede haber dos. No importa solo cuánto sabes, sino qué sabes.
- **Frase:** Con poco basta, si es lo justo.
- **Frase:** Un tablero casi vacío no te da menos. Te deja más por descubrir.
- **Reflexión:** Un cuenco sirve por su hueco. En un tablero casi vacío, cada celda libre no es una falta, sino un sitio donde algo puede aparecer.
- **Reflexión:** Tierra, agua, fuego, viento y vacío. Los cuatro primeros se ven o se sienten; el quinto es el espacio que los deja estar. En el tablero, también es lo último que se aprende a mirar.
- **Matemáticas:** Nadie encontrará un sudoku de 16 números con solución única. Se sabe porque un ordenador revisó todos los casos necesarios. Algunas verdades se alcanzan con una idea; otras, con paciencia.
- **Matemáticas:** Quita números de un sudoku hasta que quitar cualquier otro permita una segunda solución. Has llegado a un sudoku minimal: no le sobra nada. Puede tener 17 números o bastantes más.

### Enseñanzas de los ocho grados añadidos

Se entregan las tres juntas al ganar el grado, porque su senda pide un solo sudoku: una frase, una reflexión y una idea matemática.

### Rokudan

Tema: *zanshin* (残心), la atención que permanece.

- El último número merece la misma mirada que el primero.
- Zanshin (残心) une «permanecer» y «corazón». El sudoku se acaba, pero la atención se queda un momento más.
- Cada fila completa suma 45, pero sumar 45 no prueba que esté bien: nueve cincos también lo suman. Una comprobación puede avisar de un error sin garantizar un acierto.

### Nanadan

Tema: *maai* (間合い), la distancia justa.

- Demasiado cerca ves una celda; demasiado lejos, solo un tablero.
- Maai (間合い) es la distancia entre dos que se enfrentan. En el sudoku también se ajusta: acércate para comprobar y aléjate para descubrir.
- Dos sudokus completos y distintos nunca se diferencian en una sola celda: como mínimo, en cuatro. Entre dos soluciones siempre hay una distancia.

### Hachidan

Tema: *henka* (変化), la variación.

- Si un camino se cierra, el tablero no se ha cerrado.
- Henka (変化) es «cambio». Una técnica aprendida es un punto de partida: cada tablero te pide su propia versión.
- Gira, refleja, reordena y cambia los números: muchos sudokus completos son el mismo disfrazado. Sin contar disfraces, quedan 5.472.730.538.

### Kudan

Tema: *fudōshin* (不動心), el corazón que no se altera.

- La dificultad está en el tablero. La calma la pones tú.
- Fudōshin (不動心) es «corazón que no se mueve». No es no sentir la duda, sino no dejar que ella escriba el número.
- Dos personas resuelven el mismo sudoku en distinto orden y llegan al mismo final. Cambia el camino, no la solución: en matemáticas, lo que no cambia se llama invariante.

### Jūichidan

Tema: tierra (地), la firmeza.

- Un número seguro sostiene a todos los que vienen después.
- La tierra (地) no tiene prisa ni se aparta. Apoya cada jugada en algo que ya sepas y podrás levantar encima todo lo demás.
- Todo el sudoku descansa en tres reglas: no repetir en fila, columna ni bloque. En matemáticas, esas bases que se aceptan al empezar se llaman axiomas.

### Jūnidan

Tema: agua (水), la adaptación.

- El agua no discute con la piedra: la rodea.
- El agua (水) toma la forma del recipiente sin dejar de ser agua. Cambia de técnica cuando el tablero lo pida, pero no de cuidado.
- Intercambia dos filas de la misma banda de tres bloques: el sudoku sigue siendo válido. Si son de bandas distintas, casi siempre se rompe. No todo cambio conserva la forma.

### Jūsandan

Tema: fuego (火), la decisión.

- Cuando la razón está completa, esperar ya no añade nada.
- El fuego (火) alumbra y también quema. Decide deprisa cuando veas el porqué, nunca para dejar de buscarlo.
- Diez celdas con dos opciones dan 1.024 combinaciones. Decide una con certeza y quedan, como mucho, 512. Cada decisión segura reduce al menos a la mitad lo que falta por explorar.

### Jūyondan

Tema: viento (風), la ligereza.

- Cuanto menos cargas, más lejos miras.
- El viento (風) no se ve, pero mueve las hojas. Un número tampoco actúa solo en su celda: fíjate en lo que mueve a su alrededor.
- Si en un sudoku faltan dos números entre los iniciales, puedes intercambiarlos en la solución y obtener otra. Por eso hacen falta al menos ocho números distintos.

### Demostraciones para los trofeos del mes

- **¿Por qué nunca faltan dos números?** Imagina un sudoku que empieza sin ningún 4 ni ningún 9. Resuélvelo. Ahora cambia todos los 4 por 9 y todos los 9 por 4: respeta los números iniciales y sigue siendo válido. Ya tienes dos soluciones. Por eso un buen sudoku muestra al empezar, como mínimo, ocho números distintos.
- **¿Por qué cuatro celdas pueden arruinar un sudoku?** Busca en la solución un rectángulo con 3 y 8 en una fila y 8 y 3 en otra, repartido en solo dos bloques. Intercámbialos: cada fila, columna y bloque conserva sus números. Si ninguna de esas cuatro celdas venía dada, había dos soluciones.
- **¿Cuántos sudokus hay de verdad?** Los tableros completos pasan de 6.600 trillones. Pero muchos son el mismo disfrazado: girado, reordenado o con otros números. Si los agrupas, quedan 5.472.730.538 familias. Son menos que personas hay en el mundo.

## Cómo se escribe una buena idea

- **Una idea, no dos.** Si necesita un «además», son dos trofeos.
- **Del tablero al concepto.** Primero algo que el jugador acaba de ver; después, su nombre. Nunca al revés.
- **Que se entienda sin estudiar matemáticas.** El término técnico llega al final, como regalo.
- **Cierta y comprobada.** Cada dato lleva una fuente en este documento, aunque la app no la muestre. Nada de citas atribuidas a sabios sin confirmar.
- **Los kanji, con respeto.** Se explica lo que significan y se separa de nuestra interpretación para el sudoku. Se habla de artes marciales o de ninjas, sin nombrar escuelas.
- **Sin moraleja ni halagos.** La idea trata al jugador como a alguien capaz de pensar.
- **Máximo recomendado: 240 caracteres** para una partida y 450 para una demostración, para leerlas sin desplazarse.

Prueba final: ¿se la contaría el jugador a otra persona? Si no, se reescribe.

## Por decidir

- [ ] **Cuántas ideas por nivel.** De Medio a Pocos números hay 9 en cada uno, ya en la app. Sugerencia: crecer después hasta 20, como Fácil.
- [ ] **Aplicar en la app que Auto no es limpio.** La regla está decidida, pero la pantalla aún dice «Perfecto» si se usa Auto. Falta corregirlo y decidir si afecta también a la estrella de la copa del mes y a las partidas ya guardadas.
- [x] **El nombre de la colección.** «Pergamino de Sabiduría», uno en cada senda.
- [x] **El reto diario.** Entrega una idea del nivel de ese día.
- [ ] **Lo secreto.** Sugerencia: reservar algunas ideas, como el anillo de Phistomefel, para los secretos de la app, sin mostrar que faltan.
- [ ] **Compartir.** Sugerencia: poder enviar la idea como imagen, con el parche del grado. Enseña la app sin parecer publicidad.
- [ ] **Revisión.** Los textos japoneses necesitan la lectura de una persona nativa antes de publicarse.

## Fuentes

Los datos matemáticos vienen del análisis previo del proyecto y de estas páginas:

- Ocho números distintos como mínimo y coloración: [Plus Magazine](https://plus.maths.org/solving-sudokus-colouring-numbers).
- Mínimo de 17 números: [McGuire, Tugemann y Civario](https://arxiv.org/abs/1201.0749).
- 5.472.730.538 familias: [Russell y Jarvis](http://www.afjarvis.org.uk/sudoku/sudgroup.html).
- Total de tableros completos: [OEIS A107739](https://oeis.org/A107739).
- P frente a NP: [Clay Mathematics Institute](https://www.claymath.org/millennium/p-vs-np/). El sudoku generalizado es NP-completo: [Wikipedia](https://en.wikipedia.org/wiki/Mathematics_of_sudoku).
- Euclides y la reducción al absurdo: [Wikipedia](https://en.wikipedia.org/wiki/Reductio_ad_absurdum).
- *Ma* y *makimono*: Wikipedia, [Ma](https://en.wikipedia.org/wiki/Ma_%28negative_space%29) y [Makimono](https://en.wikipedia.org/wiki/Makimono).
- Cuatro colores: [Wikipedia](https://en.wikipedia.org/wiki/Four_color_theorem).
- Euclides y los números primos: [Wikipedia](https://en.wikipedia.org/wiki/Euclid%27s_theorem).
- *Zanshin*, *maai* y *fudōshin*: Wikipedia, [Zanshin](https://en.wikipedia.org/wiki/Zanshin), [Maai](https://en.wikipedia.org/wiki/Maai) y [Fudōshin](https://en.wikipedia.org/wiki/Fud%C5%8Dshin).
- *Henka*, cambio o variación de una técnica: [Aikido Techniques](https://stenudd.com/aikido/aikidobasics-henkawaza.htm).
- Dos sudokus completos difieren al menos en cuatro celdas: es una deducción propia. Si cambia una celda, en su fila y en su columna tiene que cambiar otra, y lo mismo vale para esas. [McGuire, Tugemann y Civario](https://arxiv.org/abs/1201.0749) dan un ejemplo con cuatro.
- *Heijōshin* (平常心) y 忍: Wiktionary, [平常心](https://en.wiktionary.org/wiki/%E5%B9%B3%E5%B8%B8%E5%BF%83) y [忍](https://en.wiktionary.org/wiki/%E5%BF%8D).

Las frases y reflexiones son propuestas originales, no citas. La imagen del cuenco útil por su hueco recuerda al capítulo 11 del *Tao Te Ching*; falta contrastarlo con una edición.
