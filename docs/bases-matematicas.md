# Bases matemáticas del sudoku

25 de diciembre de 2026

## Resumen

El sudoku es un problema de combinatoria, no de aritmética: consiste en completar un cuadrado latino de orden 9 con una condición adicional sobre las cajas. Se estudia con conteo, teoría de grupos, grafos, lógica y complejidad computacional.

| Dato del sudoku 9 × 9 | Valor |
| --- | --- |
| Soluciones completas | [6.670.903.752.021.072.936.960](https://oeis.org/A107739) |
| Soluciones esencialmente distintas | [5.472.730.538](http://www.afjarvis.org.uk/sudoku/sudgroup.html) |
| Mínimo de pistas con solución única | [17](https://arxiv.org/abs/1201.0749) |
| Mínimo de dígitos distintos entre las pistas | [8](https://plus.maths.org/solving-sudokus-colouring-numbers) |
| Complejidad del caso general n² × n² | [NP-completo](https://en.wikipedia.org/wiki/Mathematics_of_sudoku) |

## Definición formal

Una solución de sudoku es una función que asigna a cada celda un símbolo del 1 al 9 sin repetir ninguno en una misma fila, columna o caja. Si las filas y columnas se numeran de 0 a 8:

```math
g:\{0,\dots,8\}^2\to\{1,\dots,9\},\qquad \text{caja}(f,c)=3\left\lfloor \tfrac{f}{3}\right\rfloor+\left\lfloor \tfrac{c}{3}\right\rfloor
```

Las 9 filas, 9 columnas y 9 cajas forman 27 **unidades**. La solución es válida cuando g es biyectiva en cada unidad: como hay nueve celdas y nueve símbolos, «sin repetir» equivale a «aparecen todos».

- **Cuadrado latino:** si solo se exigen filas y columnas, g es un cuadrado latino de orden 9. El sudoku añade la condición de las cajas.
- **Puzle:** es una función parcial, es decir, algunas celdas ya fijadas (las **pistas**). Resolverlo es extenderla a una solución.
- **Puzle propio:** tiene exactamente una solución.
- **Puzle minimal:** es propio y deja de serlo al quitar cualquier pista.
- **Generalización:** el sudoku de orden n usa un tablero de n² × n² con cajas de n × n. El clásico es n = 3.

Los símbolos no tienen valor numérico: no se suma nada, y nueve letras o colores servirían igual.

## Conteo de soluciones

Hay unas 6,67 × 10²¹ soluciones, cifra obtenida combinando argumentos de simetría con cálculo por ordenador. No se conoce una fórmula cerrada para n general. El total se factoriza así:

```math
N = 9!\cdot 72^2\cdot 2^7\cdot 27\,704\,267\,971 = 6\,670\,903\,752\,021\,072\,936\,960
```

El factor 9! se entiende sin ordenador. Renombrar los dígitos convierte una solución en otra, así que basta contar las que tienen la primera caja fija y multiplicar por 9!.

- **Caso pequeño:** el sudoku 4 × 4 tiene solo [288 soluciones](https://oeis.org/A107739), que sí se pueden contar a mano.
- **Frente a los cuadrados latinos:** hay [unos 5,52 × 10²⁷ de orden 9](https://oeis.org/A002860). Solo uno de cada 830.000, aproximadamente, cumple además la condición de las cajas.

## Simetrías

Cada solución pertenece a una familia de soluciones equivalentes, y existen 5.472.730.538 familias. Dos soluciones son equivalentes si una se obtiene de la otra mediante estas transformaciones, que conservan la validez y la unicidad:

| Transformación | Número de posibilidades |
| --- | --- |
| Permutar filas dentro de su banda y permutar las tres bandas | 3!⁴ = 1.296 |
| Permutar columnas dentro de su torre y permutar las tres torres | 3!⁴ = 1.296 |
| Trasponer el tablero | 2 |
| Renombrar los dígitos | 9! = 362.880 |

Una banda son tres filas de cajas alineadas; una torre, tres columnas. Las rotaciones y reflexiones ya salen de combinar trasposición y permutaciones. Las tres primeras filas de la tabla generan el grupo G de reordenaciones de celdas:

```math
|G| = 1296^2\cdot 2 = 3\,359\,232,\qquad |G\times S_9| = 3\,359\,232\cdot 9! = 1\,218\,998\,108\,160
```

Dividir N entre ese total da unos 5.472.447.994, algo menos que el valor real. La diferencia procede de las soluciones con simetría propia, cuyas familias son más pequeñas. El lema de Burnside hace la cuenta exacta:

```math
\#\text{familias} = \frac{1}{|G|}\sum_{\sigma\in G}\operatorname{Fix}(\sigma)
```

Fix(σ) es el número de soluciones, salvo renombrado de dígitos, que σ deja iguales. Russell y Jarvis lo calcularon con [las 275 clases de conjugación de G](http://www.afjarvis.org.uk/sudoku/sudgroup.html), de las que [solo 27 tienen puntos fijos](https://en.wikipedia.org/wiki/Mathematics_of_sudoku).

## Unicidad y mínimo de pistas

Ningún puzle con 16 pistas o menos tiene solución única, y existen puzles propios con 17. McGuire, Tugemann y Civario lo demostraron con una [búsqueda exhaustiva por ordenador](https://arxiv.org/abs/1201.0749); no se trata de una demostración puramente teórica.

La idea central es el **conjunto inevitable**: un grupo de celdas de una solución cuyo contenido puede cambiarse para obtener otra solución válida. El más pequeño tiene cuatro celdas, situadas en dos filas, dos columnas y dos cajas:

|  | Columna 1 | Columna 4 |
| --- | --- | --- |
| Fila 1 | a | b |
| Fila 2 | b | a |

Intercambiar a y b no altera el contenido de ninguna fila, columna o caja. Por tanto, si ninguna de esas celdas es pista, el puzle tiene al menos dos soluciones. En general:

> Un conjunto de pistas determina una solución si y solo si contiene al menos una celda de cada conjunto inevitable de esa solución.

Buscar 16 pistas equivale así a buscar un conjunto de impacto (*hitting set*) de tamaño 16. Otras consecuencias:

- **Al menos 8 dígitos distintos:** si faltan dos dígitos entre las pistas, intercambiarlos en la solución produce otra.
- **Muchas pistas no garantizan unicidad:** un tablero con 77 pistas y solo ese rectángulo vacío tiene dos soluciones.
- **Tener 17 pistas no basta:** 17 es una condición necesaria, y la mayoría de elecciones de 17 celdas deja varias soluciones.

### El mínimo con las técnicas de Sudoku Nueve

También es 17. No puede ser menor, porque con 16 no hay solución única, y la app ya resuelve sudokus de 17. Este, por ejemplo, tiene solución única (los ceros son celdas vacías):

```text
000 000 010
400 000 000
020 000 000
000 050 407
008 000 300
001 090 000
300 400 200
050 100 000
000 806 000
```

El motor lo completa solo con Última celda libre, Único candidato y Único oculto. Lo mismo ocurrió con los 11 sudokus de 17 pistas, emparentados entre sí, que se probaron. Pocas pistas no significa, por tanto, gran dificultad.

- **No todos los de 17 están comprobados:** la colección de Gordon Royle reúne [49.151 sudokus de 17 pistas](https://content.iospress.com/articles/icga-journal/icg36302). Falta pasarla por el motor para saber si los resuelve todos.
- **El banco de la app no llega al mínimo:** su sudoku con menos pistas tiene 20, y casi todos los del nivel Pocos números tienen 22.

### ¿Podrían otras técnicas resolver sudokus con menos de 17?

No, ni siquiera las que aún no se han inventado. El límite depende del sudoku, no de quien lo resuelve:

1. Una técnica es correcta si nunca descarta un número que aparezca en alguna solución.
2. Con 16 pistas o menos hay siempre dos soluciones o más, o ninguna.
3. Si hay dos, difieren en alguna celda, y en ella ambos números son posibles.
4. Ninguna técnica correcta puede descartar uno de ellos, así que esa celda queda sin decidir.

Las técnicas que suponen la unicidad, como el Rectángulo único, tampoco sirven: con 16 pistas, esa suposición es falsa. En la prueba, al quitar una pista cualquiera a los 11 sudokus de 17, aparecieron siempre 91 soluciones o más.

Para bajar de 17 hay que cambiar las reglas. Cada regla añadida aporta información que sustituye a algunas pistas:

| Variante | Regla añadida | Mínimo conocido |
| --- | --- | --- |
| Clásico | Ninguna | 17, demostrado |
| Sudoku X | Las dos diagonales también contienen del 1 al 9 | [12](https://sudocue.net/minx.php), sin demostración encontrada |
| Windoku X | Diagonales y cuatro cajas interiores | [9](https://sudocue.net/minx.php), sin demostración encontrada |

La conclusión para Sudoku Nueve es que las técnicas nuevas no permiten usar menos números, pero sí resolver sudokus más difíciles con los mismos. Ese camino se analiza en [Algoritmos de resolución de sudokus](algoritmos-resolucion.md).

## Modelos matemáticos equivalentes

El mismo puzle puede expresarse como coloración de un grafo, cobertura exacta o fórmula lógica. Cada modelo permite aplicar los teoremas y algoritmos de su campo.

### Coloración de grafos

Cada celda es un vértice, y dos vértices se unen si comparten fila, columna o caja. Una solución es una coloración con 9 colores en la que ningún par de vértices unidos coincide.

![Tablero con una celda elegida y sus 20 vecinas: 8 en la fila, 8 en la columna y 4 más en la caja](bases-matematicas/vecindad.png)

Cada celda tiene 8 + 8 + 4 = 20 vecinas, y el grafo completo, 81 × 20 / 2 = 810 aristas.

Resolver un puzle es extender una coloración parcial. Herzberg y Murty probaron que el número de extensiones con λ colores es [un polinomio en λ](https://plus.maths.org/solving-sudokus-colouring-numbers); el puzle es propio cuando ese polinomio vale 1 en λ = 9.

### Cobertura exacta

Hay 9³ = 729 decisiones posibles, «poner el dígito d en la fila f y la columna c». Cada una satisface exactamente cuatro de las 324 condiciones:

| Condición | Cantidad |
| --- | --- |
| La celda (f, c) tiene un dígito | 81 |
| La fila f contiene el dígito d | 81 |
| La columna c contiene el dígito d | 81 |
| La caja b contiene el dígito d | 81 |

Una solución elige 81 decisiones que cubren cada condición una sola vez. En forma matricial, se buscan filas de una matriz binaria de 729 × 324 cuya suma sea el vector de unos.

### Satisfacibilidad (SAT) y programación entera

Se define una variable binaria por decisión, que vale 1 si la celda (f, c) contiene d. Las reglas son igualdades lineales; por ejemplo, para celdas y filas:

```math
x_{fcd}\in\{0,1\},\qquad \sum_{d=1}^{9}x_{fcd}=1\ \ \forall f,c,\qquad \sum_{c=0}^{8}x_{fcd}=1\ \ \forall f,d
```

Para SAT bastan 7.371 cláusulas: 81 que exigen al menos un dígito por celda y 810 × 9 = 7.290 que prohíben repetirlo entre celdas vecinas. Cada pista fija una variable.

## Fundamento lógico de las técnicas

Las técnicas habituales son teoremas sencillos sobre conjuntos de candidatos. Se llama C(x) al conjunto de dígitos aún posibles en la celda x; cada técnica elimina elementos de C(x) sin perder ninguna solución.

Muchas se reducen al **principio del palomar**, en la forma relacionada con el teorema de Hall: si k celdas de una unidad solo admiten k dígitos entre todas, esos dígitos ocupan esas celdas y se eliminan del resto de la unidad.

| Técnica | Justificación |
| --- | --- |
| Único desnudo | C(x) tiene un solo elemento: caso k = 1 |
| Único oculto | Un dígito solo cabe en una celda de la unidad |
| Pares, tríos y cuartetos desnudos | Principio anterior con k = 2, 3 y 4 |
| Pares, tríos y cuartetos ocultos | k dígitos solo caben en k celdas: es el caso complementario |
| Candidatos bloqueados | En una caja, el dígito solo cabe en una fila o columna: se elimina del resto de esa línea |
| X-Wing, Swordfish y Jellyfish | Un dígito, en k filas, solo cabe en k columnas (k = 2, 3 y 4) |
| Cadenas | Sucesión de implicaciones «si no es A, es B» |
| Rectángulo único | Evita un conjunto inevitable sin pistas; exige suponer que el puzle es propio |

**Dualidad.** En una unidad con m celdas vacías, un grupo desnudo de k celdas deja un grupo oculto de m − k dígitos en las demás. Por eso basta buscar grupos de hasta cuatro elementos.

**Corrección y completitud.** Estas técnicas son correctas, pero un repertorio fijo no garantiza resolver todos los puzles. La búsqueda con retroceso sí es completa.

## Complejidad y algoritmos

Decidir si un sudoku general de n² × n² tiene solución es [NP-completo](https://en.wikipedia.org/wiki/Mathematics_of_sudoku). Comprobar una solución es rápido, pero no se conoce un algoritmo de tiempo polinómico para encontrarla; existiría si y solo si P = NP.

Este resultado describe cómo crece la dificultad con n. El caso 9 × 9 tiene un número finito de tableros, y un ordenador lo resuelve sin dificultad en la práctica.

El problema de la **otra solución** (ASP) pregunta si, dada una solución, existe una segunda. También es NP-completo en general, y es la pregunta que afronta quien diseña puzles.

Los métodos exactos más comunes son:

- **Retroceso con propagación:** se elige la celda con menos candidatos, se prueba un valor, se propagan las eliminaciones y se retrocede si aparece una contradicción.
- **Enlaces danzantes:** es la técnica de [Knuth](https://arxiv.org/abs/cs/0011047) para recorrer coberturas exactas; quita y restaura filas y columnas con listas doblemente enlazadas.
- **Resolutores SAT:** trabajan directamente sobre la fórmula lógica.

Para verificar que un puzle es propio, se continúa la búsqueda tras la primera solución y se detiene al hallar la segunda. Si la búsqueda termina con una sola, el puzle es propio.

## Referencias

Fuentes consultadas:

- OEIS, [A107739: número de sudokus completos](https://oeis.org/A107739) y [A002860: número de cuadrados latinos](https://oeis.org/A002860).
- E. Russell y F. Jarvis, [There are 5472730538 essentially different Sudoku grids](http://www.afjarvis.org.uk/sudoku/sudgroup.html).
- G. McGuire, B. Tugemann y G. Civario, [There is no 16-Clue Sudoku](https://arxiv.org/abs/1201.0749) (consultado el resumen).
- D. E. Knuth, [Dancing links](https://arxiv.org/abs/cs/0011047), 2000 (consultado el resumen).
- Plus Magazine, [Solving sudokus: colouring by numbers](https://plus.maths.org/solving-sudokus-colouring-numbers), 2007, sobre el artículo de Herzberg y Murty.
- Wikipedia, [Mathematics of sudoku](https://en.wikipedia.org/wiki/Mathematics_of_sudoku).
- SudoCue, [Minimum Sudoku-X Collection](https://sudocue.net/minx.php).
- ICGA Journal, [artículo sobre los sudokus de 17 pistas](https://content.iospress.com/articles/icga-journal/icg36302) (consultado solo a través de un buscador).

Para profundizar, citados en las fuentes anteriores y no consultados directamente:

- B. Felgenhauer y F. Jarvis, *There are 6670903752021072936960 Sudoku grids*.
- A. M. Herzberg y M. R. Murty, *Sudoku squares and chromatic polynomials*, Notices of the AMS 54 (6), 2007.
- T. Yato y T. Seta, *Complexity and Completeness of Finding Another Solution and Its Application to Puzzles*, IEICE Transactions, 2003.
- J. Rosenhouse y L. Taalman, *Taking Sudoku Seriously*, Oxford University Press, 2011.
