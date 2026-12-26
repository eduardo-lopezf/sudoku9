# Los grados de Sudoku Nueve

Sudoku Nueve tiene nueve grados, que se ganan en orden, inspirados en los *kyū* y *dan* de las artes marciales japonesas. Son grados simbólicos del juego: no equivalen a los de ningún arte marcial.

La app usa estos mismos textos, que están en `src/app/sudokunueve/engine/Grade.java`. Si cambias uno, cambia también el otro y su traducción en `assets/en.txt`: `TextTest` avisa si no coinciden. La única diferencia es que la app no nombra a la Bujinkan: solo se menciona en este documento.

| Grado | Kanji | Significado literal | Cómo se consigue | Tema que desbloquea |
| --- | --- | --- | --- | --- |
| Mukyū | 無級 | Sin grado | 1 sudoku de cualquier nivel (se recomienda Fácil) | Papel (desde el principio) |
| Kyū | 級 | Clase | Los 9 retos de la senda de kyū | Bosque |
| Shodan | 初段 | Primer grado | Los 10 retos de la senda de shodan |  |
| Nidan | 二段 | Segundo grado | 4 lecciones, 5 sudokus Experto sin errores ni ayudas y las dos caras | Arena |
| Sandan | 三段 | Tercer grado | 4 lecciones, 5 sudokus Maestro sin errores ni ayudas y el shuhari |  |
| Yondan | 四段 | Cuarto grado | 4 lecciones, 6 sudokus Extremo I sin errores ni ayudas y el muro | Ciruela |
| Godan | 五段 | Quinto grado | 7 sudokus Extremo II sin errores ni ayudas y el reto sakki | Noche |
| Jūdan | 十段 | Décimo grado | 10 sudokus Extremo III sin errores ni ayudas y la prueba de enseñar |  |
| Jūgodan | 十五段 | Decimoquinto grado | 15 sudokus Pocos números sin errores ni ayudas y los cinco elementos |  |

En la app, cada grado tiene su senda dentro de «Senda del Sudoku», con las lecciones que preparan para él y lo que hay que completar. Las sendas se abren de una en una, al conseguir el grado anterior; mientras tanto, sus lecciones y retos se ven desactivados. Todos los niveles se pueden jugar desde el principio en «Partida nueva».

**Senda de kyū:** aprender las tres primeras lecciones (Última celda libre, Único oculto y Único candidato), completar las lecciones «Notas rápidas» y «Llenar casillas rápido», completar 3 sudokus Fáciles sin errores ni ayudas y superar el examen final.

**Los fundamentos, examen final de kyū:** se abre al completar las 5 lecciones y los 3 sudokus. *Kihon* (基本) son los fundamentos. Son 3 preguntas con tres respuestas cada una: la primera, siempre sobre los kanji de sudoku (数独), y las otras dos, al azar y con preferencia por las frases que el jugador ya ha visto. Hay que acertar las 3, sin límite de tiempo ni de intentos. Las frases salen al completar un Fácil sin errores ni ayudas y están, con las preguntas, en `src/app/sudokunueve/engine/Wisdom.java`.

**Senda de shodan:** completar las lecciones «Usar las Marcas» y «Ubicar casillas», aprender cuatro técnicas (Candidatos alineados, Candidatos confinados, Pareja desnuda y Pareja oculta), completar 3 sudokus Difícil sin errores ni ayudas y superar el examen final. Las sendas de nidan, sandan y yondan piden también sus cuatro lecciones antes del examen. Godan y jūdan solo repasan las dos últimas de yondan, que ya se han completado.

**La guardia, examen final de shodan:** se abre al completar las 6 lecciones y los 3 sudokus. *Kamae* (構え) es la guardia, la postura desde la que empieza todo; en el sudoku son las notas. La app sombrea una fila, columna o bloque de un Difícil y hay que escribir todas las notas de sus celdas vacías, sin que falte ni sobre ninguna. Son 5 zonas, de 3 a 7 celdas vacías. Se perdona un fallo; al segundo se empieza de nuevo. No hay límite de tiempo. Es una prueba propia de Sudoku Nueve.

**Las dos caras, examen final de nidan:** se abre al completar las 4 lecciones y los 5 sudokus. *Omote* (表) es la cara visible y *ura* (裏), la que queda detrás. La app sombrea una fila, columna o bloque; hay que tocar las celdas que forman una pareja o un trío y decir si es desnudo (*omote*) u oculto (*ura*). Se supera con 7 aciertos y se perdona un fallo; al segundo se empieza de nuevo. No hay límite de tiempo. Es una prueba propia de Sudoku Nueve.

**Shuhari, examen final de sandan:** se abre al completar las 4 lecciones y los 5 sudokus. Son tres etapas de 3 ejercicios en los que hay que descartar un candidato, cada vez con menos ayuda. En *shu* (守, seguir la forma) la app dice qué técnica usar; en *ha* (破, romperla) da tres posibles; en *ri* (離, dejarla) no dice nada y vale cualquier descarte justificado. Se perdona un fallo por etapa; al segundo se repite solo esa. No hay límite de tiempo y el avance se guarda por etapas. Es una prueba propia de Sudoku Nueve.

**El muro, examen final de yondan:** se abre al completar las 4 lecciones y los 6 sudokus. Se muestra un sudoku Extremo I detenido donde ya no queda ninguna jugada sencilla, con sus notas puestas, y hay que encontrar un número que se pueda deducir. Se supera con 5 muros seguidos y un solo intento en cada uno; un fallo devuelve la cuenta a cero y obliga a esperar 30 segundos. No hay límite de tiempo y el avance se guarda. Simboliza *nintai* (忍耐), la perseverancia: mantener el corazón (心) sereno bajo la hoja (刃). Es una prueba propia de Sudoku Nueve.

**Reto sakki, examen final de godan:** se abre al completar los 7 sudokus. Es una partida normal de Extremo II en la que, en cualquier momento, uno de los números del jugador cambia por otro incorrecto que no choca con ninguno a la vista, sin sonido ni aviso. Se esquiva tocándolo y pulsando «Esquivar» antes de 30 segundos (60 con más tiempo); señalar un número correcto termina el reto. Al esquivarlo empieza una cuenta atrás para terminar el sudoku: 20 segundos por cada celda vacía (45 con más tiempo) y 60 como mínimo. Durante ella, un solo error o salir de la app termina el reto. Hay notas, marcas y Deshacer, pero no Pista ni Auto, y se puede repetir sin límite. Se inspira en la prueba de godan de la Bujinkan.

**Enseñar, examen final de jūdan:** se abre al completar los 10 sudokus. Se muestran 10 jugadas de técnicas distintas y hay que elegir, entre cuatro, la que justifica cada una. Se supera con 8 aciertos y no tiene límite de tiempo. Simboliza al *shihan* (師範), el maestro que transmite lo aprendido.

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
| Mensaje de felicitación | Mukyū (無級) significa «sin grado». Es el cinturón blanco: el de quien empieza y tiene todo el camino por delante. Ya has dado el primer paso. Completa la senda de kyū (0 de 9) y ganarás el grado kyū. |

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
| Mensaje de felicitación | Godan (五段) significa «quinto grado». Sigues el hilo de un razonamiento largo sin perderte: eso es maestría. Completa la senda de jūdan (0 de 11) y ganarás el grado jūdan. |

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
| Mensaje de felicitación | Jūdan (十段) significa «décimo grado», el más alto en muchas artes marciales. Has completado diez sudokus del nivel más difícil. Completa la senda de jūgodan (0 de 16) y ganarás el grado jūgodan. |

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
| Mensaje de felicitación | Jūgodan (十五段) significa «decimoquinto grado», el más alto de Sudoku Nueve. Con muy pocos números has llegado hasta la cima. Has conseguido los nueve grados. ¡Enhorabuena! |

## Los grados y exámenes de la Bujinkan

La Bujinkan solo tiene un examen oficial: la prueba sakki, que da acceso a godan ([Longmont](https://www.longmontbujinkan.com/lessons/bujinkan-ranks-1/)). Para los demás grados no hay criterios fijos y cada dojo decide cómo evaluar ([Wikipedia](https://en.wikipedia.org/wiki/Bujinkan)). Esta tabla incluye los ocho dan que Sudoku Nueve no usa: del sexto al noveno y del undécimo al decimocuarto.

| Grado | Kanji | En Sudoku Nueve | Examen en la Bujinkan | Descripción |
| --- | --- | --- | --- | --- |
| Mukyū (sin grado) | 無級 | Sí | Ninguno | El principiante, con cinturón blanco |
| Kyū (clase) | 級 | Sí, reunidos en uno | Lo decide el dojo | Son nueve, del 9.º al 1.º. Antes del primero hay que saber rodar con seguridad en varias direcciones |
| Shodan (1.er dan) | 初段 | Sí | Lo decide el dojo | Cinturón negro. La base suele seguir el *Ten Chi Jin Ryaku no Maki*, los rollos del cielo, la tierra y el ser humano |
| Nidan (2.º dan) | 二段 | Sí | Lo decide el dojo | Se afianza la base. Emblema con una estrella plateada |
| Sandan (3.er dan) | 三段 | Sí | Lo decide el dojo | Se sigue puliendo la forma. Emblema con dos estrellas plateadas |
| Yondan (4.º dan) | 四段 | Sí | Lo decide el dojo | Último grado que puede conceder un *shidōshi* y paso previo a la prueba sakki. Tres estrellas plateadas |
| Godan (5.º dan) | 五段 | Sí | **Prueba sakki**, la única oficial | Esquivar un golpe por la espalda. Permite obtener la licencia de *shidōshi* (士道師), maestro con dojo propio |
| Rokudan (6.º dan) | 六段 | No | Sin examen oficial | La atención pasa de la forma a responder con naturalidad. Emblema de *shidōshi* con una estrella dorada |
| Nanadan o shichidan (7.º dan) | 七段 | No | Sin examen oficial | Continúa esa etapa. Dos estrellas doradas |
| Hachidan (8.º dan) | 八段 | No | Sin examen oficial | Continúa esa etapa. Tres estrellas doradas |
| Kudan o kyūdan (9.º dan) | 九段 | No | Sin examen oficial | Último grado antes de *shihan*. Cuatro estrellas doradas |
| Jūdan (10.º dan) | 十段 | Sí | Sin examen: recomendación de tres jūdan o superiores | Desde aquí se suele llamar *shihan* (師範), maestro veterano |
| Jūichidan (11.º dan) | 十一段 | No | Sin examen oficial | Nivel de la tierra (*chi*, 地) |
| Jūnidan (12.º dan) | 十二段 | No | Sin examen oficial | Nivel del agua (*sui*, 水) |
| Jūsandan (13.er dan) | 十三段 | No | Sin examen oficial | Nivel del fuego (*ka*, 火) |
| Jūyondan (14.º dan) | 十四段 | No | Sin examen oficial | Nivel del viento (*fū*, 風) |
| Jūgodan (15.º dan) | 十五段 | Sí | Sin examen oficial | Nivel del vacío (*kū*, 空). Puede dirigir la prueba sakki con autorización; algunos reciben el título de *daishihan* (大師範) |

Las estrellas y la recomendación para jūdan proceden de Longmont; otros dojos pueden aplicarlas de otra forma.

### Parches de los grados que faltaban

Siguen el estilo de los nueve de Sudoku Nueve: rojo con borde blanco, como godan, y naranja con borde azul, como jūdan. Las estrellas doradas distinguen cada grado. Son diseños propios, no los emblemas oficiales. Se generan con `python3 tools/make_patches.py`.

| Rokudan | Nanadan | Hachidan | Kudan |
| --- | --- | --- | --- |
| <img src="grados/rokudan.png" alt="Parche de rokudan" width="140"> | <img src="grados/nanadan.png" alt="Parche de nanadan" width="140"> | <img src="grados/hachidan.png" alt="Parche de hachidan" width="140"> | <img src="grados/kudan.png" alt="Parche de kudan" width="140"> |

| Jūichidan | Jūnidan | Jūsandan | Jūyondan |
| --- | --- | --- | --- |
| <img src="grados/juichidan.png" alt="Parche de jūichidan" width="140"> | <img src="grados/junidan.png" alt="Parche de jūnidan" width="140"> | <img src="grados/jusandan.png" alt="Parche de jūsandan" width="140"> | <img src="grados/juyondan.png" alt="Parche de jūyondan" width="140"> |

### La prueba sakki

*Sakki* (殺気) es la intención de matar. El aspirante se arrodilla con los ojos cerrados y, detrás, quien dirige la prueba baja una espada de bambú hacia su cabeza. Debe percibir la intención y apartarse, normalmente rodando. Si se mueve antes de tiempo, se repite; si recibe el golpe, no supera ese intento.

El dojo Iyashi pide al menos un año como yondan y permite dos intentos ([Iyashi](http://www.bujinkaniyashidojo.com/grading-system/)). Al principio solo la dirigía Masaaki Hatsumi; después autorizó a los jūgodan, que fuera de Japón deben ser al menos tres.

### Los otros grados

- **Hasta yondan:** los concede el dojo. En Iyashi, la evaluación suele ser informal y muchas veces el alumno no sabe que lo están evaluando.
- **De rokudan en adelante:** Iyashi pide entrenar con regularidad en el dojo central de Japón o con un *shihan* o *daishihan*.
- **De jūichidan a jūgodan:** nacieron como cinco licencias para los jūdan, una por elemento. Más tarde pasaron a ser grados oficiales. Los cinco elementos del examen de jūgodan de Sudoku Nueve son los mismos, pero sus pruebas son propias del juego.

Fuentes consultadas el 26 de diciembre de 2026: [Wikipedia](https://en.wikipedia.org/wiki/Bujinkan), [Bujinkan Longmont Dōjō](https://www.longmontbujinkan.com/lessons/bujinkan-ranks-1/) y [Bujinkan Iyashi Dōjō](http://www.bujinkaniyashidojo.com/grading-system/). No son documentos del dojo central.
