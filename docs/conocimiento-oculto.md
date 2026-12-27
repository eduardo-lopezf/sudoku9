# Conocimiento oculto de Sudoku Nueve

26 de diciembre de 2026

«Conocimiento oculto» reuniría ocho piezas breves sobre lo que las máquinas y los análisis más avanzados han revelado del sudoku: cinco hallazgos y tres técnicas. Es una propuesta: nada de esto está aún en la app.

## Cómo funcionaría

- **Es secreto:** la app no avisa de que existe ni muestra cuánto falta.
- **Se descubre jugando:** cada pieza aparece al vivir algo relacionado con ella.
- **Cuenta una historia:** qué se descubrió, cómo y qué cambia al jugar.
- **Es honesto:** distingue lo demostrado de lo que un estudio propone. Casi ninguna técnica la ha encontrado un ordenador por sí solo: las máquinas han dado certezas, y las personas, las ideas.

## Lo que han revelado las máquinas

El texto entre comillas es el que leería el jugador.

### Siete millones de horas

«¿Puede haber un sudoku de 16 números con una sola solución? Un superordenador irlandés trabajó casi todo 2011 para averiguarlo. Un solo procesador habría tardado unos 800 años. La respuesta fue no: 17 es el mínimo.»

- **Dato:** 7,1 millones de horas de núcleo en Stokes, un sistema de 320 nodos ([McGuire, Tugemann y Civario](https://arxiv.org/abs/1201.0749)).
- **Se descubre:** al completar un Pocos números sin errores ni ayudas.

### El caos dentro del tablero

«Dos científicos convirtieron el sudoku en un sistema en movimiento, como una bola que busca dónde pararse. En los fáciles se detiene pronto. En los difíciles vaga de forma caótica antes de encontrar el sitio. Con eso crearon una escala de dificultad, como la de los terremotos.»

- **Dato:** los fáciles quedan entre 0 y 1, y los más duros pasan de 3. Los autores no conocían ninguno por encima de 4 ([Ercsey-Ravasz y Toroczkai](https://arxiv.org/abs/1208.0370), 2012).
- **Se descubre:** al completar el primer Extremo III.

### Los que piden 18

«17 números pueden bastar, pero no a cualquier sudoku. Hay tableros completos que, elijas las pistas que elijas, necesitan al menos 18. El mínimo del juego no es el mínimo de cada tablero.»

- **Dato:** los autores construyen un tablero así de 9 × 9, y otro de 16 × 16 que pide 80 ([Eppstein y Zhang](https://arxiv.org/abs/2607.05728), julio de 2026). Es una prepublicación.
- **Se descubre:** después de «Siete millones de horas», al completar otro Pocos números.

### El salto

«Quita pistas poco a poco y pensarás que el razonamiento se alarga poco a poco. Un estudio propone otra cosa: en problemas parecidos al sudoku puede dar un salto y volverse muchísimo más largo. Y no importa solo cuántas pistas hay, sino cómo están colocadas.»

- **Dato:** se estudió en redes al azar, no en el tablero de 9 × 9 ([Fajas Descamps y otros](https://arxiv.org/abs/2612.12049), diciembre de 2026). Es una prepublicación.
- **Se descubre:** al chocar con el primer muro largo de un Extremo.

### La mente diminuta

«Una inteligencia artificial de solo dos capas resolvió 87 de cada 100 sudokus muy difíciles. Su secreto no fue el tamaño. Fue volver una y otra vez sobre su respuesta para mejorarla.»

- **Dato:** 7 millones de parámetros y un 87 % de aciertos en la colección Sudoku-Extreme; el mejor resultado anterior era del 55 % ([Jolicoeur-Martineau](https://arxiv.org/abs/2510.04871), 2025).
- **Se descubre:** al terminar sin ayudas una partida retomada varias veces.

## Técnicas ocultas

### Tridagon, el martillo de Thor

<img src="conocimiento-oculto/tridagon.png" alt="Doce celdas en cuatro bloques con los candidatos 1, 2 y 3; las tres del bloque inferior derecho siguen la diagonal contraria" width="320">

«Doce celdas, cuatro bloques y solo tres números. Parece posible, pero no lo es: siempre falla algo. Así que, si ves esta figura, alguna de esas celdas esconde otro número. Lo imposible también da pistas.»

- **Cómo funciona:** cada bloque aporta tres celdas en filas y columnas distintas. Si una de las cuatro diagonales va al revés que las otras tres, los números 1, 2 y 3 no pueden llenar las doce celdas.
- **Para qué sirve:** si solo una de las doce celdas tiene candidatos de más, el número de esa celda es uno de ellos y se pueden borrar los otros tres.
- **Comprobado:** un programa propio probó todas las formas de llenar la figura de arriba y ninguna vale. Con las cuatro diagonales iguales hay 36.
- **Historia:** se hizo famoso en 2022 con Loki, un sudoku que desmintió una conjetura de décadas sobre la dificultad máxima ([Berthier](https://github.com/denis-berthier/Classifications-of-TE3-Sudokus), [análisis de Loki](https://billerbop.blogspot.com/2025/08/solving-loki-119-with-oddagons.html)). Las fuentes no coinciden en quién lo describió primero.
- **Se descubre:** al completar un Extremo III limpio después de «El caos dentro del tablero».

### Exocet

«En los sudokus más duros, dos celdas pueden gobernar a otras que están lejos. Lo que decidas en la base se cumple en los objetivos, aunque no compartan fila, columna ni bloque.»

- **Cómo funciona:** dos celdas de un bloque, en la misma línea, reúnen tres o cuatro candidatos. Bajo ciertas condiciones, los números que acaben en ellas también ocupan dos celdas objetivo de los otros bloques de la banda, y allí sobra todo lo demás.
- **Historia:** según [SudokuWiki](https://www.sudokuwiki.org/Exocet), Allan Barker vio el patrón por primera vez en un sudoku llamado Fata Morgana.
- **Pendiente:** escribir las condiciones exactas y comprobarlas por programa antes de enseñarlo.
- **Se descubre:** después del Tridagon.

### El anillo de Phistomefel

<img src="conocimiento-oculto/anillo.png" alt="Los cuatro cuadrados de 2 por 2 de las esquinas, en amarillo, y el anillo de 16 celdas que rodea el bloque central, en azul" width="320">

«Mira las cuatro esquinas y el anillo que rodea el centro. En cualquier sudoku resuelto contienen los mismos números, repetidos las mismas veces. Siempre estuvo ahí, en cada tablero que has completado.»

- **Por qué se cumple:** las columnas 1, 2, 8 y 9 contienen cuatro veces cada número. Las filas 3 y 7 junto con los bloques central izquierdo y central derecho, también. Al quitar las 20 celdas que comparten, quedan las esquinas y el anillo, con los mismos números.
- **Comprobado:** se cumple en 986 soluciones del banco, repartidas por todos los niveles.
- **Historia:** a diferencia de los hallazgos anteriores, se demuestra razonando, sin ordenador ([Eldredge](https://jordaneldredge.com/phistomefel/)). Es el contrapunto de la sección.
- **Se descubre:** es la última pieza, al reunir las otras siete.

## Lo que queda por decidir

- [ ] **Pergaminos.** Decidir si las ocho piezas van en un pergamino propio, qué aspecto tiene y cómo aparece sin desvelar que existe.
- [ ] **Condiciones.** Aprobar o cambiar cómo se descubre cada pieza.
- [ ] **Textos.** Revisar los ocho textos y traducirlos.

### Posibles lecciones

| Técnica | Qué aportaría | Qué falta antes |
| --- | --- | --- |
| Anillo de Phistomefel | Una lección vistosa y fácil de entender, que enseña a comparar conjuntos | Encontrar o crear tableros en los que ayude a avanzar |
| Tridagon | Razonar a partir de lo imposible | Sudokus que lo contengan: es muy raro en los creados al azar, como los del banco |
| Exocet | La técnica más avanzada de la app | Definir las condiciones exactas y reunir sudokus extremos |

Se recomienda empezar por el anillo. El Tridagon y el Exocet necesitan una colección de sudokus extremos cuya licencia permita publicarlos.

## Fuentes

Cada dato enlaza su fuente en el propio apartado. De los estudios se ha leído el resumen y, en los de 2012 sobre los 16 números y de 2025 sobre la inteligencia artificial, también los pasajes con las cifras citadas. Los textos para el jugador son propios. Falta leer completos los dos estudios de 2026, que son prepublicaciones, antes de publicar sus piezas.
