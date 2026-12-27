# Los grados de Sudoku Nueve

Sudoku Nueve tiene diecisiete grados, que se ganan en orden, inspirados en los *kyū* y *dan* de las artes marciales japonesas. Son grados simbólicos del juego: no equivalen a los de ningún arte marcial.

La app usa estos mismos textos, que están en `src/app/sudokunueve/engine/Grade.java`. Si cambias uno, cambia también el otro y su traducción en `assets/en.txt`: `TextTest` avisa si no coinciden. La única diferencia es que la app no nombra a la Bujinkan: solo se menciona en este documento.

| Grado | Kanji | Significado literal | Cómo se consigue | Tema que desbloquea |
| --- | --- | --- | --- | --- |
| Mukyū | 無級 | Sin grado | 1 sudoku de cualquier nivel (se recomienda Fácil) | Papel (desde el principio) |
| Kyū | 級 | Clase | Los 10 retos de la senda de kyū | Bosque |
| Shodan | 初段 | Primer grado | Los 10 retos de la senda de shodan |  |
| Nidan | 二段 | Segundo grado | 4 lecciones, 5 sudokus Experto sin errores ni ayudas y las dos caras | Arena |
| Sandan | 三段 | Tercer grado | 4 lecciones, 5 sudokus Maestro sin errores ni ayudas y el shuhari |  |
| Yondan | 四段 | Cuarto grado | 4 lecciones, 6 sudokus Extremo I sin errores ni ayudas y el muro | Ciruela |
| Godan | 五段 | Quinto grado | 7 sudokus Extremo II sin errores ni ayudas y el reto sakki | Noche |
| Rokudan | 六段 | Sexto grado | 1 sudoku Extremo II sin errores ni ayudas, después del grado anterior, y la prueba de zanshin |  |
| Nanadan | 七段 | Séptimo grado | 1 sudoku Extremo II sin errores ni ayudas, después del grado anterior |  |
| Hachidan | 八段 | Octavo grado | 1 sudoku Extremo II sin errores ni ayudas, después del grado anterior |  |
| Kudan | 九段 | Noveno grado | 1 sudoku Extremo II sin errores ni ayudas, después del grado anterior |  |
| Jūdan | 十段 | Décimo grado | 10 sudokus Extremo III sin errores ni ayudas y la prueba del alumno |  |
| Jūichidan | 十一段 | Undécimo grado | 1 sudoku Extremo III sin errores ni ayudas, después del grado anterior |  |
| Jūnidan | 十二段 | Duodécimo grado | 1 sudoku Extremo III sin errores ni ayudas, después del grado anterior |  |
| Jūsandan | 十三段 | Decimotercer grado | 1 sudoku Extremo III sin errores ni ayudas, después del grado anterior |  |
| Jūyondan | 十四段 | Decimocuarto grado | 1 sudoku Extremo III sin errores ni ayudas, después del grado anterior |  |
| Jūgodan | 十五段 | Decimoquinto grado | 15 sudokus Pocos números sin errores ni ayudas y los cinco elementos |  |

En la app, cada grado tiene su senda dentro de «Senda del Sudoku», con las lecciones que preparan para él y lo que hay que completar. Las sendas se abren de una en una, al conseguir el grado anterior; mientras tanto, sus lecciones y retos se ven desactivados. Todos los niveles se pueden jugar desde el principio en «Partida nueva».

**Senda de kyū:** aprender las tres primeras lecciones (Última celda libre, Único oculto y Único candidato), completar las lecciones «Notas rápidas» y «Llenar casillas rápido», completar 3 sudokus Fáciles y 1 Medio sin errores ni ayudas y superar el examen final.

**Los fundamentos, examen final de kyū:** se abre al completar las 5 lecciones, los 3 sudokus Fáciles y el Medio. *Kihon* (基本) son los fundamentos. Son 3 preguntas con tres respuestas cada una: la primera, siempre sobre los kanji de sudoku (数独), y las otras dos, al azar y con preferencia por las frases que el jugador ya ha visto. Hay que acertar las 3, sin límite de tiempo ni de intentos. Las frases salen al completar un Fácil sin errores ni ayudas y están, con las preguntas, en `src/app/sudokunueve/engine/Wisdom.java`.

**Senda de shodan:** completar las lecciones «Usar las Marcas» y «Ubicar casillas», aprender cuatro técnicas (Candidatos alineados, Candidatos confinados, Pareja desnuda y Pareja oculta), completar 3 sudokus Difícil sin errores ni ayudas y superar el examen final. Las sendas de nidan, sandan y yondan piden también sus cuatro lecciones antes del examen. Godan y jūdan solo repasan las dos últimas de yondan, que ya se han completado.

**La guardia, examen final de shodan:** se abre al completar las 6 lecciones y los 3 sudokus. *Kamae* (構え) es la guardia, la postura desde la que empieza todo; en el sudoku son las notas. La app sombrea una fila, columna o bloque de un Difícil y hay que escribir todas las notas de sus celdas vacías, sin que falte ni sobre ninguna. Son 5 zonas, de 3 a 7 celdas vacías. Se perdona un fallo; al segundo se empieza de nuevo. No hay límite de tiempo. Es una prueba propia de Sudoku Nueve.

**Las dos caras, examen final de nidan:** se abre al completar las 4 lecciones y los 5 sudokus. *Omote* (表) es la cara visible y *ura* (裏), la que queda detrás. La app sombrea una fila, columna o bloque; hay que tocar las celdas que forman una pareja o un trío y decir si es desnudo (*omote*) u oculto (*ura*). Se supera con 7 aciertos y se perdona un fallo; al segundo se empieza de nuevo. No hay límite de tiempo. Es una prueba propia de Sudoku Nueve.

**Shuhari, examen final de sandan:** se abre al completar las 4 lecciones y los 5 sudokus. Son tres etapas de 3 ejercicios en los que hay que descartar un candidato, cada vez con menos ayuda. En *shu* (守, seguir la forma) la app dice qué técnica usar; en *ha* (破, romperla) da tres posibles; en *ri* (離, dejarla) no dice nada y vale cualquier descarte justificado. Se perdona un fallo por etapa; al segundo se repite solo esa. No hay límite de tiempo y el avance se guarda por etapas. Es una prueba propia de Sudoku Nueve.

**El muro, examen final de yondan:** se abre al completar las 4 lecciones y los 6 sudokus. Se muestra un sudoku Extremo I detenido donde ya no queda ninguna jugada sencilla, con sus notas puestas y limpias. Primero hay que descartar un candidato que se pueda justificar con una técnica de las lecciones y después escribir un número que se pueda deducir: así no basta con adivinar. Se supera con 3 muros seguidos y un solo intento en cada uno; un fallo devuelve la cuenta a cero y obliga a esperar 30 segundos. No hay límite de tiempo y el avance se guarda. Simboliza *nintai* (忍耐), la perseverancia: mantener el corazón (心) sereno bajo la hoja (刃). Es una prueba propia de Sudoku Nueve.

**Reto sakki, examen final de godan:** se abre al completar los 7 sudokus. Tiene que ser el examen más difícil de todos. Es una partida normal de Extremo II en la que uno de los números del jugador cambia por otro incorrecto que no choca con ninguno a la vista, sin sonido ni aviso. El golpe llega por la espalda: justo cuando se escribe otro número, lejos de él y siempre con lo más difícil del tablero por delante. Antes del ataque se perdonan dos errores; el tercero termina el reto. Se esquiva tocándolo y pulsando «Esquivar» antes de 30 segundos (60 con más tiempo); señalar un número correcto termina el reto. Al esquivarlo empieza una cuenta atrás para terminar el sudoku: 20 segundos por cada celda vacía (45 con más tiempo) y 60 como mínimo. Durante ella, un solo error o salir de la app termina el reto. Hay notas, marcas y Deshacer, pero no Pista ni Auto, y se puede repetir sin límite. Se inspira en la prueba de godan de la Bujinkan.

**Después del final, examen final de rokudan:** se abre al completar el sudoku. *Zanshin* (残心) es la atención que permanece cuando la acción ha terminado. El jugador pone los últimos 9 números de un Difícil y, con el tablero completo, empieza una calma de 30 segundos en la que uno o dos números, o ninguno, cambian en silencio durante 5 segundos y vuelven a ser los de antes. Después toca las celdas donde vio un cambio o responde «Todo sigue en calma», sin límite de tiempo. Para entonces no queda ningún rastro: solo lo sabe quien no ha dejado de mirar. Con un lector de pantalla los cambios se quedan y se descubren porque se repiten en su fila, su columna y su bloque. Se supera con 5 tableros y se perdona un fallo; al segundo se empieza de nuevo. Es una prueba propia de Sudoku Nueve.

**Rokudan, nanadan, hachidan y kudan; jūichidan, jūnidan, jūsandan y jūyondan:** cada uno pide, de momento, un solo sudoku sin errores ni ayudas, con la dificultad del grado anterior: Extremo II los cuatro primeros y Extremo III los demás. Solo cuenta el que se completa después de ganar el grado anterior. Al ganarlos se reciben tres trofeos de sabiduría. Rokudan tiene además su examen final; faltan los de los otros siete y las lecciones de todos.

**El alumno, examen final de jūdan:** se abre al completar los 10 sudokus. Un alumno explica 10 jugadas de técnicas distintas: unas están bien y otras tienen un solo fallo. Hay que decidir si la jugada vale o tocar la celda donde falla. Unas veces no ha visto un candidato que rompe el patrón; otras, el patrón es bueno, pero descarta de más. El fallo siempre quitaría el número correcto de una celda, así que no hay casos dudosos. Se supera con 8 aciertos y no tiene límite de tiempo. Simboliza al *shihan* (師範), el maestro que transmite lo aprendido.

**Los cinco elementos, examen final de jūgodan:** se abre al completar los 15 sudokus. Son cinco pruebas cortas, en orden y con el avance guardado:

| Elemento | Kanji | Simboliza | Prueba |
| --- | --- | --- | --- |
| Tierra (chi) | 地 | Firmeza | Terminar un tablero empezado sin un solo error, sin borrar ni deshacer |
| Agua (sui) | 水 | Adaptación | Resolver un sudoku Maestro entero que cambia de forma cada 4 números, o a los 60 segundos: gira, se refleja, mueve sus bloques o transforma sus números |
| Fuego (ka) | 火 | Decisión | Terminar un sudoku Difícil con 45 números por poner antes de que el fuego se apague: arde 60 segundos, cada número añade 8 y cada error quita 15 |
| Viento (fū) | 風 | Ligereza | Resolver un sudoku Medio entero sin notas |
| Vacío (kū) | 空 | Percepción | Completar de memoria los 24 números que faltan en un sudoku Difícil que se oculta a los 30 segundos, con 8 miradas de 5 segundos en las que no se puede escribir |

El agua termina al segundo error; viento y vacío, al tercero. Agua, fuego y vacío tienen una opción con más tiempo. Los tres exámenes explican su simbolismo antes de empezar. Los de jūdan y jūgodan son propios de Sudoku Nueve, no pruebas de la Bujinkan.

«Qué suele representar» es orientativo: cada arte marcial y cada escuela pone sus propios requisitos. La última frase del mensaje propone el siguiente grado que le falte al jugador.

## Qué simboliza cada grado

Solo godan tiene una prueba oficial en la Bujinkan, el sakki. En los demás, Sudoku Nueve parte del simbolismo: cada grado tiene una idea de la tradición japonesa que guía sus trofeos de sabiduría y su examen. De jūichidan a jūgodan, el elemento es el que la Bujinkan asocia al grado. En los otros, salvo godan, la elección es propia de Sudoku Nueve.

| Grado | Idea | Qué simboliza | Cómo se ve en el sudoku |
| --- | --- | --- | --- |
| Mukyū | *Shoshin* (初心) | La mente de principiante: empezar sin dar nada por sabido | Mirar de nuevo hasta que aparece el número que falta |
| Kyū | *Kihon* (基本) | Los fundamentos, que se repiten hasta que salen solos | Mirar fila, columna y bloque |
| Shodan | *Kamae* (構え) | La guardia: prepararse antes de actuar | Escribir bien las notas |
| Nidan | *Omote* y *ura* (表裏) | Las dos caras de una misma cosa | Ver un grupo por sus celdas o por sus números |
| Sandan | *Shuhari* (守破離) | Seguir la forma, romperla y dejarla | Pasar de repetir una técnica a reconocerla |
| Yondan | *Nintai* (忍耐) | La perseverancia: mantener la calma bajo presión | No adivinar ante el muro |
| Godan | *Sakki* (殺気) | Percibir la intención antes del golpe | Notar que algo no cuadra |
| Rokudan | *Zanshin* (残心) | La atención que permanece cuando todo parece acabado | Seguir mirando después del último número |
| Nanadan | *Maai* (間合い) | La distancia justa entre dos que se enfrentan | Acercarse para comprobar y alejarse para descubrir |
| Hachidan | *Henka* (変化) | La variación: adaptar lo aprendido | Encontrar más de un camino en la misma posición |
| Kudan | *Fudōshin* (不動心) | El corazón que no se altera | Seguir un razonamiento largo sin que la duda decida |
| Jūdan | *Shihan* (師範) | El maestro que sirve de ejemplo | Ver dónde falla la jugada de otro y saber corregirla |
| Jūichidan | Tierra (地, *chi*) | La firmeza | Apoyar cada número en algo seguro |
| Jūnidan | Agua (水, *sui*) | La adaptación | Cambiar de técnica cuando el tablero lo pide |
| Jūsandan | Fuego (火, *ka*) | La decisión | Actuar en cuanto se ve el porqué |
| Jūyondan | Viento (風, *fū*) | La ligereza | Resolver sin cargar con notas |
| Jūgodan | Vacío (空, *kū*) | El espacio donde todo cabe | Ver también lo que no está escrito |

## Mukyū

<img src="grados/mukyu.png" alt="Icono de mukyū" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Mukyū |
| Kanji | 無級 |
| Título | ¡Ya eres cinturón blanco! |
| Significado literal | Sin grado |
| Qué dice de él | Ya has dado el primer paso |
| Qué suele representar | El principiante que empieza a practicar y todavía no tiene grado |
| Mensaje de felicitación | Mukyū (無級) significa «sin grado». Es el cinturón blanco: el de quien empieza y tiene todo el camino por delante. Ya has dado el primer paso. Completa la senda de kyū (0 de 10) y ganarás el grado kyū. |

## Kyū

<img src="grados/kyu.png" alt="Icono de kyū" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Kyū |
| Kanji | 級 |
| Título | ¡Ya eres cinturón verde! |
| Significado literal | Clase |
| Qué dice de él | Tu constancia ya da fruto |
| Qué suele representar | La etapa de aprendizaje, antes del cinturón negro. Suele tener varios escalones; la app los reúne en uno |
| Mensaje de felicitación | Kyū (級) significa «clase». Son los grados de quien aprende, antes del cinturón negro. Tu constancia ya da fruto. Completa la senda de shodan (0 de 10) y ganarás el grado shodan. |

## Shodan

<img src="grados/shodan.png" alt="Icono de shodan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Shodan |
| Kanji | 初段 |
| Título | ¡Ya eres cinturón negro! |
| Significado literal | Primer grado |
| Qué dice de él | No es la meta, sino el comienzo |
| Qué suele representar | El dominio de la base. El kanji 初 (sho) significa «comienzo»: a partir de aquí empieza el estudio en serio |
| Mensaje de felicitación | Shodan (初段) significa «primer grado». No es la meta, sino el comienzo: ya dominas la base y ahora empieza lo mejor. Completa la senda de nidan (0 de 10) y ganarás el grado nidan. |

## Nidan

<img src="grados/nidan.png" alt="Icono de nidan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Nidan |
| Kanji | 二段 |
| Título | ¡Segundo dan! |
| Significado literal | Segundo grado |
| Qué dice de él | Ya sabes descartar y mirar más lejos |
| Qué suele representar | Afianzar la base: lo aprendido empieza a salir con soltura |
| Mensaje de felicitación | Nidan (二段) significa «segundo grado». Ya no solo colocas números: sabes descartar y mirar más lejos. Completa la senda de sandan (0 de 10) y ganarás el grado sandan. |

## Sandan

<img src="grados/sandan.png" alt="Icono de sandan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Sandan |
| Kanji | 三段 |
| Título | ¡Tercer dan! |
| Significado literal | Tercer grado |
| Qué dice de él | Pocos sudokus se te van a resistir |
| Qué suele representar | Madurez técnica: dominar las técnicas y adaptarlas a cada situación |
| Mensaje de felicitación | Sandan (三段) significa «tercer grado». Has resuelto cinco Maestros: pocos sudokus se te van a resistir. Completa la senda de yondan (0 de 11) y ganarás el grado yondan. |

## Yondan

<img src="grados/yondan.png" alt="Icono de yondan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Yondan |
| Kanji | 四段 |
| Título | ¡Cuarto dan! |
| Significado literal | Cuarto grado |
| Qué dice de él | La paciencia vale tanto como la técnica |
| Qué suele representar | El paso de practicante avanzado a experto, a menudo ya capaz de enseñar |
| Mensaje de felicitación | Yondan (四段) significa «cuarto grado». Has entrado en los niveles extremos, donde la paciencia vale tanto como la técnica. Completa la senda de godan (0 de 8) y ganarás el grado godan. |

## Godan

<img src="grados/godan.png" alt="Icono de godan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Godan |
| Kanji | 五段 |
| Título | ¡Quinto dan! |
| Significado literal | Quinto grado |
| Qué dice de él | Sigues un razonamiento largo sin perderte |
| Qué suele representar | Maestría: comprender el porqué, no solo el cómo |
| Mensaje de felicitación | Godan (五段) significa «quinto grado». Sigues el hilo de un razonamiento largo sin perderte: eso es maestría. Completa la senda de rokudan (0 de 2) y ganarás el grado rokudan. |

## Rokudan

<img src="grados/rokudan.png" alt="Icono de rokudan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Rokudan |
| Kanji | 六段 |
| Título | ¡Sexto dan! |
| Significado literal | Sexto grado |
| Qué suele representar | Responder con naturalidad: la forma ya no se piensa, se tiene |
| Mensaje de felicitación | Rokudan (六段) significa «sexto grado». Lo que antes te costaba empieza a salir con naturalidad. Completa un sudoku Extremo II sin errores ni ayudas y ganarás el grado nanadan. |

## Nanadan

<img src="grados/nanadan.png" alt="Icono de nanadan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Nanadan |
| Kanji | 七段 |
| Título | ¡Séptimo dan! |
| Significado literal | Séptimo grado |
| Qué suele representar | La constancia: seguir practicando cuando ya no hay que demostrar nada |
| Mensaje de felicitación | Nanadan (七段) significa «séptimo grado». Has vuelto al tablero difícil sin perder el cuidado: eso también se entrena. Completa un sudoku Extremo II sin errores ni ayudas y ganarás el grado hachidan. |

## Hachidan

<img src="grados/hachidan.png" alt="Icono de hachidan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Hachidan |
| Kanji | 八段 |
| Título | ¡Octavo dan! |
| Significado literal | Octavo grado |
| Qué suele representar | Muchos años de dedicación; pocas personas llegan hasta aquí |
| Mensaje de felicitación | Hachidan (八段) significa «octavo grado». Cada sudoku limpio confirma el anterior: ya no es suerte, es oficio. Completa un sudoku Extremo II sin errores ni ayudas y ganarás el grado kudan. |

## Kudan

<img src="grados/kudan.png" alt="Icono de kudan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Kudan |
| Kanji | 九段 |
| Título | ¡Noveno dan! |
| Significado literal | Noveno grado |
| Qué suele representar | La antesala del décimo dan |
| Mensaje de felicitación | Kudan (九段) significa «noveno grado». Estás a un paso del décimo dan, y sabes que ese paso se da igual que el primero. Completa la senda de jūdan (0 de 11) y ganarás el grado jūdan. |

## Jūdan

<img src="grados/judan.png" alt="Icono de jūdan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Jūdan |
| Kanji | 十段 |
| Título | ¡Décimo dan! |
| Significado literal | Décimo grado |
| Qué dice de él | Has completado diez sudokus del nivel más difícil |
| Qué suele representar | La cima en muchas artes marciales, reservada a poquísimas personas |
| Mensaje de felicitación | Jūdan (十段) significa «décimo grado», el más alto en muchas artes marciales. Has completado diez sudokus del nivel más difícil. Completa un sudoku Extremo III sin errores ni ayudas y ganarás el grado jūichidan. |

## Jūichidan

<img src="grados/juichidan.png" alt="Icono de jūichidan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Jūichidan |
| Kanji | 十一段 |
| Título | ¡Undécimo dan! |
| Significado literal | Undécimo grado |
| Qué suele representar | Un grado poco habitual, que algunas escuelas asocian a la tierra (地, chi): la firmeza |
| Mensaje de felicitación | Jūichidan (十一段) significa «undécimo grado». Pasada la cima habitual, el camino continúa con los pies en el suelo. Completa un sudoku Extremo III sin errores ni ayudas y ganarás el grado jūnidan. |

## Jūnidan

<img src="grados/junidan.png" alt="Icono de jūnidan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Jūnidan |
| Kanji | 十二段 |
| Título | ¡Duodécimo dan! |
| Significado literal | Duodécimo grado |
| Qué suele representar | Un grado poco habitual, que algunas escuelas asocian al agua (水, sui): la adaptación |
| Mensaje de felicitación | Jūnidan (十二段) significa «duodécimo grado». Cada tablero es distinto y tú te adaptas a todos. Completa un sudoku Extremo III sin errores ni ayudas y ganarás el grado jūsandan. |

## Jūsandan

<img src="grados/jusandan.png" alt="Icono de jūsandan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Jūsandan |
| Kanji | 十三段 |
| Título | ¡Decimotercer dan! |
| Significado literal | Decimotercer grado |
| Qué suele representar | Un grado poco habitual, que algunas escuelas asocian al fuego (火, ka): la decisión |
| Mensaje de felicitación | Jūsandan (十三段) significa «decimotercer grado». Ves la jugada y no dudas: decidir también es una técnica. Completa un sudoku Extremo III sin errores ni ayudas y ganarás el grado jūyondan. |

## Jūyondan

<img src="grados/juyondan.png" alt="Icono de jūyondan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Jūyondan |
| Kanji | 十四段 |
| Título | ¡Decimocuarto dan! |
| Significado literal | Decimocuarto grado |
| Qué suele representar | Un grado poco habitual, que algunas escuelas asocian al viento (風, fū): la ligereza |
| Mensaje de felicitación | Jūyondan (十四段) significa «decimocuarto grado». Resuelves lo más difícil con ligereza. Solo queda un grado por delante. Completa la senda de jūgodan (0 de 16) y ganarás el grado jūgodan. |

## Jūgodan

<img src="grados/jugodan.png" alt="Icono de jūgodan" width="140">

| Dato | Contenido |
| --- | --- |
| Nombre del grado | Jūgodan |
| Kanji | 十五段 |
| Título | ¡Decimoquinto dan! |
| Significado literal | Decimoquinto grado |
| Qué dice de él | Has llegado hasta la cima |
| Qué suele representar | Un grado más allá de la escala habitual, que muy pocas escuelas usan, como la Bujinkan |
| Mensaje de felicitación | Jūgodan (十五段) significa «decimoquinto grado», el más alto de Sudoku Nueve. Con muy pocos números has llegado hasta la cima. Has conseguido todos los grados. ¡Enhorabuena! |

## Los grados y exámenes de la Bujinkan

La Bujinkan solo tiene un examen oficial: la prueba sakki, que da acceso a godan ([Longmont](https://www.longmontbujinkan.com/lessons/bujinkan-ranks-1/)). Para los demás grados no hay criterios fijos y cada dojo decide cómo evaluar ([Wikipedia](https://en.wikipedia.org/wiki/Bujinkan)). Los grados son los mismos que en Sudoku Nueve, que reúne los nueve kyū en uno.

| Grado | Kanji | En Sudoku Nueve | Examen en la Bujinkan | Descripción |
| --- | --- | --- | --- | --- |
| Mukyū (sin grado) | 無級 | Sí | Ninguno | El principiante, con cinturón blanco |
| Kyū (clase) | 級 | Sí, reunidos en uno | Lo decide el dojo | Son nueve, del 9.º al 1.º. Antes del primero hay que saber rodar con seguridad en varias direcciones |
| Shodan (1.er dan) | 初段 | Sí | Lo decide el dojo | Cinturón negro. La base suele seguir el *Ten Chi Jin Ryaku no Maki*, los rollos del cielo, la tierra y el ser humano |
| Nidan (2.º dan) | 二段 | Sí | Lo decide el dojo | Se afianza la base. Emblema con una estrella plateada |
| Sandan (3.er dan) | 三段 | Sí | Lo decide el dojo | Se sigue puliendo la forma. Emblema con dos estrellas plateadas |
| Yondan (4.º dan) | 四段 | Sí | Lo decide el dojo | Último grado que puede conceder un *shidōshi* y paso previo a la prueba sakki. Tres estrellas plateadas |
| Godan (5.º dan) | 五段 | Sí | **Prueba sakki**, la única oficial | Esquivar un golpe por la espalda. Permite obtener la licencia de *shidōshi* (士道師), maestro con dojo propio |
| Rokudan (6.º dan) | 六段 | Sí | Sin examen oficial | La atención pasa de la forma a responder con naturalidad. Emblema de *shidōshi* con una estrella dorada |
| Nanadan o shichidan (7.º dan) | 七段 | Sí | Sin examen oficial | Continúa esa etapa. Dos estrellas doradas |
| Hachidan (8.º dan) | 八段 | Sí | Sin examen oficial | Continúa esa etapa. Tres estrellas doradas |
| Kudan o kyūdan (9.º dan) | 九段 | Sí | Sin examen oficial | Último grado antes de *shihan*. Cuatro estrellas doradas |
| Jūdan (10.º dan) | 十段 | Sí | Sin examen: recomendación de tres jūdan o superiores | Desde aquí se suele llamar *shihan* (師範), maestro veterano |
| Jūichidan (11.º dan) | 十一段 | Sí | Sin examen oficial | Nivel de la tierra (*chi*, 地) |
| Jūnidan (12.º dan) | 十二段 | Sí | Sin examen oficial | Nivel del agua (*sui*, 水) |
| Jūsandan (13.er dan) | 十三段 | Sí | Sin examen oficial | Nivel del fuego (*ka*, 火) |
| Jūyondan (14.º dan) | 十四段 | Sí | Sin examen oficial | Nivel del viento (*fū*, 風) |
| Jūgodan (15.º dan) | 十五段 | Sí | Sin examen oficial | Nivel del vacío (*kū*, 空). Puede dirigir la prueba sakki con autorización; algunos reciben el título de *daishihan* (大師範) |

Las estrellas y la recomendación para jūdan proceden de Longmont; otros dojos pueden aplicarlas de otra forma.

### Parches de los grados añadidos

Siguen el estilo de los nueve primeros: rojo con borde blanco, como godan, y naranja con borde azul, como jūdan. Las estrellas doradas distinguen cada grado. Son diseños propios, no los emblemas oficiales. Se generan con `python3 tools/make_patches.py`.

| Rokudan | Nanadan | Hachidan | Kudan |
| --- | --- | --- | --- |
| <img src="grados/rokudan.png" alt="Parche de rokudan" width="140"> | <img src="grados/nanadan.png" alt="Parche de nanadan" width="140"> | <img src="grados/hachidan.png" alt="Parche de hachidan" width="140"> | <img src="grados/kudan.png" alt="Parche de kudan" width="140"> |

| Jūichidan | Jūnidan | Jūsandan | Jūyondan |
| --- | --- | --- | --- |
| <img src="grados/juichidan.png" alt="Parche de jūichidan" width="140"> | <img src="grados/junidan.png" alt="Parche de jūnidan" width="140"> | <img src="grados/jusandan.png" alt="Parche de jūsandan" width="140"> | <img src="grados/juyondan.png" alt="Parche de jūyondan" width="140"> |

### Shin gi tai, por encima de los dan

<img src="grados/shingitai.png" alt="Parche de shin gi tai" width="140">

*Shin gi tai* (心技体) une tres kanji: 心, la mente o el corazón; 技, la técnica; y 体, el cuerpo. Es el ideal de que los tres actúen como uno solo.

- **Qué es:** un reconocimiento muy poco frecuente, que la escuela IBDA sitúa por encima de cualquier grado ([IBDA](https://ninjutsu.com/ibda/ninjutsu-ibda-curriculum)). No es un decimosexto dan: la escala termina en jūgodan.
- **Cómo se obtiene:** no consta ningún examen. Según IBDA, es un certificado escrito a mano por Masaaki Hatsumi, que se entrega con un parche rojo y dorado.
- **En qué se diferencia de *daishihan*:** *daishihan* (大師範) es un título que pueden recibir los jūgodan ([Kumablog](https://kumablog.org/2015/05/25/what-type-of-shihan-are-you/)).
- **En Sudoku Nueve:** de momento no forma parte de la app. Se incluye solo para completar este documento.

El parche es un diseño propio: toma el rojo y el dorado de esa descripción, porque no se ha encontrado ninguna imagen del original. No lleva estrellas, ya que no es un dan. Falta contrastar este apartado con el dojo central.

### Sōke, quien dirige la escuela

<img src="grados/soke.png" alt="Parche de sōke" width="140">

*Sōke* (宗家) une 宗, el origen o la línea principal, y 家, la casa o la familia. Significa «casa principal» y, por extensión, la persona que dirige una escuela tradicional.

- **Qué es:** un cargo, no un grado. No se alcanza subiendo de dan: se recibe por sucesión o corresponde a quien funda la escuela. El *sōke* tiene la última palabra sobre los grados y las enseñanzas ([Wikipedia](https://en.wikipedia.org/wiki/S%C5%8Dke)).
- **Examen:** no consta ninguno.
- **En la Bujinkan:** Masaaki Hatsumi reunió nueve escuelas en la organización que fundó. En diciembre de 2019, al cumplir 88 años, nombró sucesores para las nueve: ocho personas, una de ellas al frente de dos ([Wikipedia](https://en.wikipedia.org/wiki/Bujinkan)).
- **En qué se diferencia de shin gi tai:** shin gi tai reconoce a quien practica; *sōke* es la responsabilidad de conservar y transmitir una escuela.
- **En Sudoku Nueve:** no forma parte de la app. Se incluye solo como documentación.

El parche es un diseño propio. Según el dojo Sanami, el emblema del *sōke* es dorado sobre rojo ([Sanami](https://www.bujinkansanamidojo.com/pages/bujinkan-basics)). Aquí los colores están invertidos, rojo sobre dorado, para no confundirlo con el de shin gi tai.

### La prueba sakki

*Sakki* (殺気) es la intención de matar. El aspirante se arrodilla con los ojos cerrados y, detrás, quien dirige la prueba baja una espada de bambú hacia su cabeza. Debe percibir la intención y apartarse, normalmente rodando. Si se mueve antes de tiempo, se repite; si recibe el golpe, no supera ese intento.

El dojo Iyashi pide al menos un año como yondan y permite dos intentos ([Iyashi](http://www.bujinkaniyashidojo.com/grading-system/)). Al principio solo la dirigía Masaaki Hatsumi; después autorizó a los jūgodan, que fuera de Japón deben ser al menos tres.

### Los otros grados

- **Hasta yondan:** los concede el dojo. En Iyashi, la evaluación suele ser informal y muchas veces el alumno no sabe que lo están evaluando.
- **De rokudan en adelante:** Iyashi pide entrenar con regularidad en el dojo central de Japón o con un *shihan* o *daishihan*.
- **De jūichidan a jūgodan:** nacieron como cinco licencias para los jūdan, una por elemento. Más tarde pasaron a ser grados oficiales. Los cinco elementos del examen de jūgodan de Sudoku Nueve son los mismos, pero sus pruebas son propias del juego.

Fuentes consultadas el 26 de diciembre de 2026: [Wikipedia](https://en.wikipedia.org/wiki/Bujinkan), [Bujinkan Longmont Dōjō](https://www.longmontbujinkan.com/lessons/bujinkan-ranks-1/) y [Bujinkan Iyashi Dōjō](http://www.bujinkaniyashidojo.com/grading-system/). Para shin gi tai y sōke, también las páginas enlazadas en sus apartados. No son documentos del dojo central.
