# Algoritmos de resolución de sudokus

25 de diciembre de 2026

## Resumen

Para resolver un sudoku 9 × 9 basta el retroceso que elige siempre la celda con menos candidatos. En los 2.700 sudokus de Sudoku Nueve tardó una mediana de 46 µs por tablero, incluida la comprobación de que la solución es única.

| Objetivo | Algoritmo recomendado |
| --- | --- |
| Resolver o comprobar la unicidad con poco código | Retroceso con la celda de menos candidatos |
| Evitar los peores casos | Retroceso con propagación, o enlaces danzantes |
| Dar pistas y medir la dificultad para una persona | Técnicas lógicas, de la más sencilla a la más compleja |
| Tableros mucho mayores o reglas adicionales | Resolutor SAT o de restricciones |

## Representación del tablero

La representación más práctica guarda los dígitos como bits de un entero: el dígito d ocupa el bit d − 1, y los nueve juntos valen 511. Así, las operaciones con conjuntos se reducen a instrucciones muy rápidas.

| Operación | Con bits |
| --- | --- |
| Candidatos de una celda | `511 & ~(fila \| columna \| caja)` |
| Número de candidatos | Contar los bits a 1 |
| Tomar un candidato | `m & -m` |
| Quitar un candidato | `m & ~bit` |

Hay dos formas de mantener el estado:

- **Dígitos usados por unidad:** 27 máscaras, una por fila, columna y caja. Es fácil de actualizar y deshacer.
- **Candidatos por celda:** 81 máscaras. Es necesaria para la propagación y las técnicas lógicas, que eliminan candidatos por razones distintas de un dígito ya colocado.

Conviene calcular una sola vez las 27 unidades y las 20 vecinas de cada celda.

## Retroceso

El retroceso (*backtracking*) es una búsqueda en profundidad: coloca un dígito posible, continúa con otra celda y deshace la última decisión cuando no queda ninguna opción. Es completo, porque encuentra la solución si existe y, si no, demuestra que no la hay.

```text
resolver(tablero):
    si no quedan celdas vacías: devolver éxito
    celda ← elegir una celda vacía
    para cada candidato d de celda:
        colocar d
        si resolver(tablero): devolver éxito
        quitar d
    devolver fracaso
```

El orden de las celdas es decisivo:

- **Orden fijo:** recorre el tablero de izquierda a derecha y de arriba abajo. Es sencillo, pero vulnerable a tableros con pocas pistas al principio.
- **Celda con menos candidatos:** es la regla MRV (*minimum remaining values*). Si una celda no tiene candidatos, la rama se abandona de inmediato; si tiene uno, se coloca sin ramificar. En las pruebas redujo la mediana de intentos de 13.346 a 323.

## Propagación de restricciones

Propagar es extraer todas las consecuencias inmediatas de cada dígito antes de volver a suponer. [Norvig](https://norvig.com/sudoku.html) combina dos reglas con la búsqueda:

1. Si una celda tiene un solo candidato, se elimina de sus 20 vecinas.
2. Si un dígito solo cabe en una celda de una unidad, se coloca allí.

Cada eliminación puede provocar otras, de modo que las reglas se repiten hasta que nada cambia o aparece una contradicción.

![Ciclo de búsqueda: propagar, comprobar si hay contradicción o el tablero está completo, elegir celda, probar un candidato y retroceder si falla](algoritmos-resolucion/busqueda.png)

Si se agotan los candidatos de la primera celda elegida, el puzle no tiene solución.

En las pruebas, estas dos reglas resolvieron sin suponer nada todos los sudokus Fáciles y Medios. En el conjunto bastó una mediana de 4 suposiciones. Cada paso cuesta más que en el retroceso simple, así que la ventaja aparece sobre todo en los tableros difíciles.

Se puede propagar más, con parejas, tríos o la restricción global «todos distintos». Reduce aún más las ramas, a cambio de más trabajo en cada una.

## Cobertura exacta y enlaces danzantes

El algoritmo X resuelve el sudoku como una cobertura exacta: elige 81 de las 729 colocaciones posibles para que cada una de las 324 condiciones se cumpla una sola vez.

1. Si no quedan condiciones pendientes, hay solución.
2. Se elige la condición con menos colocaciones disponibles.
3. Para cada una de esas colocaciones, se añade a la solución y se retiran las condiciones que cumple y las colocaciones incompatibles.
4. Se continúa con el problema reducido y, al volver, se restaura lo retirado.

Los **enlaces danzantes** (DLX) son la técnica de [Knuth](https://arxiv.org/abs/cs/0011047) para hacer eficientes los pasos 3 y 4. La matriz se guarda en listas doblemente enlazadas, y un nodo x retirado conserva sus punteros, por lo que reinsertarlo es inmediato:

```text
retirar x:     der[izq[x]] ← der[x];   izq[der[x]] ← izq[x]
restaurar x:   der[izq[x]] ← x;        izq[der[x]] ← x
```

Las restauraciones deben hacerse en orden inverso a las retiradas.

La elección del paso 2 trata igual a celdas y unidades: detecta tanto una celda con un solo candidato como un dígito con un solo lugar posible. Por eso ramifica menos que el retroceso basado solo en celdas.

## Otros enfoques

Estos métodos sirven para el sudoku, pero en 9 × 9 rara vez compensan frente a los anteriores.

| Método | Cómo funciona | ¿Demuestra que la solución es única? |
| --- | --- | --- |
| SAT | Traduce las reglas a cláusulas lógicas y usa un resolutor general | Sí, prohibiendo la primera solución y buscando otra |
| Programación entera | Usa variables 0-1 y ecuaciones lineales | Sí, con el mismo procedimiento |
| Programación con restricciones | Declara 27 reglas «todos distintos» y combina propagación y búsqueda | Sí |
| Recocido simulado, algoritmos genéticos y búsqueda tabú | Parten de un tablero lleno con errores y lo modifican para reducirlos | No |

Los [métodos estocásticos](https://en.wikipedia.org/wiki/Sudoku_solving_algorithms) pueden estancarse y no demuestran que un puzle carezca de solución. Por eso no sirven para validar puzles.

## Resolución lógica

Un resolutor lógico imita a una persona: aplica la técnica más sencilla disponible, actualiza los candidatos y vuelve a empezar. Es más lento que la búsqueda, pero explica cada paso.

```text
repetir hasta completar el tablero:
    para cada técnica, de la más sencilla a la más compleja:
        si produce un paso: aplicarlo y volver a la primera técnica
    si ninguna avanza: detenerse
```

Ese recorrido permite estimar la dificultad con datos como:

- la técnica más compleja que hizo falta;
- cuántos pasos avanzados hubo y cómo se repartieron;
- cuántas celdas se llenaron antes del primer atasco.

El número de pistas y los intentos de un algoritmo de búsqueda son peores indicadores, porque no reflejan cómo razona una persona.

Este método tiene dos límites. Un repertorio fijo de técnicas puede no resolver todos los puzles, y el camino depende del orden de búsqueda: dos tableros equivalentes pueden recibir valoraciones algo distintas.

## Unicidad y generación

Un puzle es válido si la búsqueda, limitada a dos soluciones, encuentra exactamente una. No hace falta contarlas todas: al hallar la segunda se puede parar.

Con esa comprobación, el método habitual para generar puzles es:

1. Resolver un tablero vacío probando los dígitos en orden aleatorio.
2. Quitar una pista, o una pareja simétrica.
3. Si deja de haber solución única, devolverla a su sitio.
4. Repetir con todas las celdas en orden aleatorio.
5. Medir la dificultad con el resolutor lógico y descartar el puzle si no es la buscada.

Si se prueban una a una todas las pistas, el resultado es minimal: ninguna sobra. Al quitarlas por parejas simétricas, puede quedar alguna prescindible.

Este procedimiento no elige todos los puzles con la misma probabilidad y rara vez se acerca al mínimo de 17 pistas.

## Comparación medida

Elegir la celda con menos candidatos dio el mejor tiempo mediano; la propagación y DLX dieron los mejores tiempos máximos. Se midieron los 2.700 sudokus del banco de Sudoku Nueve, 300 por cada uno de sus nueve niveles, buscando siempre una segunda solución.

| Algoritmo | Intentos (mediana) | Tiempo mediano (µs) | Tiempo medio (µs) | Tiempo máximo (µs) |
| --- | --- | --- | --- | --- |
| Retroceso, orden fijo | 13.346 | 316 | 2.278 | 380.633 |
| Retroceso, menos candidatos | 323 | 46 | 116 | 4.888 |
| Menos candidatos y propagación | 4 | 103 | 110 | 372 |
| Enlaces danzantes | 109 | 90 | 96 | 695 |

La diferencia crece en el nivel Pocos números. Allí las medianas fueron de 4.888 µs con orden fijo, 263 µs con menos candidatos, 117 µs con propagación y 98 µs con DLX.

**Cómo leer los datos.** Son implementaciones propias en Java 26, ejecutadas en un Intel Core i7-9750H. Se tomó el mejor de cinco tiempos por tablero, salvo en orden fijo, que se midió una vez. Los intentos no son del todo comparables: con propagación solo cuentan las suposiciones, y en los demás, todas las colocaciones. Otra implementación o un teléfono darían tiempos distintos.

## Algoritmos en Sudoku Nueve

La app combina dos resolutores: uno rápido para comprobar y otro lógico para enseñar.

| Tarea | Código | Algoritmo |
| --- | --- | --- |
| Resolver y contar soluciones | `Grid.solve` | Retroceso con menos candidatos y máscaras por fila, columna y caja |
| Encontrar el siguiente paso | `Logic.next` | 20 técnicas, de Última celda libre a Contradicción |
| Medir la dificultad | `Logic.profile` y `Logic.grade` | Resolución lógica completa y análisis de sus pasos |
| Generar el banco | `tools/MakeBank.java` | Tablero aleatorio, retirada de pistas y filtro por nivel |
| Variar un sudoku | `Grid.shuffle` | Permutación de dígitos, filas y columnas, y trasposición |

**Contradicción** es el último recurso: supone un candidato, propaga los únicos y lo descarta si se llega a un imposible. Entre todos los candidatos que fallan, elige el que exige encadenar menos números.

Al analizar el banco, el resolutor lógico completó los 2.700 sudokus, como se esperaba, porque el generador descarta los que no puede resolver. El 85 % de los pasos fueron celdas únicas (Última celda libre, Único oculto y Único candidato) y el 3 %, contradicciones. La mediana fue de 1,7 ms por sudoku.

Con estos tiempos no hace falta cambiar `Grid.solve`. Si se generaran muchos más tableros con pocas pistas, añadir propagación reduciría los peores casos.

## Nuevas técnicas: explorar y desarrollar

Es posible ampliar el repertorio de la app con técnicas conocidas y también desarrollar otras propias. Lo que ninguna puede hacer es resolver un sudoku clásico con [menos de 17 pistas](bases-matematicas.md). Su valor está en explicar mejor los sudokus más difíciles.

### Hasta dónde llega hoy la app

Las 20 técnicas resolvieron 8.968 de 8.968 sudokus generados al azar, sin pistas sobrantes. En cambio, no bastaron para ninguno de estos seis, famosos por su dificultad:

| Sudoku | Pistas | Con las 20 técnicas | Añadiendo suposiciones a dos niveles |
| --- | --- | --- | --- |
| AI Escargot | 23 | No | Sí, con 2 descartes |
| Inkala 2010 | 23 | No | Sí, con 2 descartes |
| Inkala 2012 | 21 | No | Sí, con 3 descartes |
| Easter Monster | 21 | No | Sí, con 5 descartes |
| Golden Nugget | 21 | No | Sí, con 8 descartes |
| [Loki](https://billerbop.blogspot.com/2025/08/solving-loki-119-with-oddagons.html) | 26 | No | Sí, con 25 descartes |

La suposición a dos niveles prueba un número y, dentro de esa prueba, usa todas las técnicas, incluida Contradicción. Funciona, pero es casi imposible de seguir mentalmente. Ahí es donde hacen falta técnicas mejores.

### Técnicas conocidas por explorar

| Técnica | Idea | Interés para la app |
| --- | --- | --- |
| Peces con aleta | Un X-Wing o pez espada con alguna celda de más | Alto: amplía lecciones que ya existen |
| Cadenas alternas (AIC) | Unen en una sola cadena varios números y tipos de enlace | Alto: generalizan las dos cadenas actuales |
| Conjuntos casi bloqueados (ALS) | Grupos a los que les sobra un solo candidato | Medio: potentes, pero difíciles de ver |
| [Anillo de Phistomefel](https://jordaneldredge.com/phistomefel/) | Las cuatro esquinas de 2 × 2 contienen los mismos números que el anillo que rodea la caja central | Alto como conocimiento oculto: se cumplió en las 2.700 soluciones del banco |
| Tridagon | Doce celdas de cuatro cajas no pueden llenarse con solo tres números | Medio: vistoso, pero raro |
| [Exocet](https://www.sudokuwiki.org/Exocet) y SK-loop | Relacionan tres o cuatro números entre varias cajas | Bajo: propios de sudokus extremos |

### ¿Se pueden inventar técnicas nuevas?

Sí, y hay un precedente reciente. En 2022 se publicó [Loki](https://billerbop.blogspot.com/2025/08/solving-loki-119-with-oddagons.html), que popularizó el Tridagon y desmintió una conjetura de décadas sobre la dificultad máxima.

Se hizo una prueba para saber si un ordenador puede hallar un patrón así sin ayuda. Se examinaron las 1.296 formas de elegir tres celdas en cada una de cuatro cajas, sin repetir fila ni columna dentro de la caja. En 648 es imposible colocar solo tres números. Son exactamente aquellas en las que una de las cuatro cajas está orientada al revés que las otras tres: la regla del Tridagon.

El método se puede extender a otros patrones:

1. **Reunir los atascos:** guardar las posiciones en las que fallan las 20 técnicas.
2. **Buscar la causa mínima:** para cada número descartable, hallar el menor grupo de celdas y reglas que demuestra que no puede ir ahí. [Demystify](https://arxiv.org/abs/2104.15040) ya usa esta idea para explicar pasatiempos.
3. **Agrupar:** unir las causas equivalentes por simetría y contar cuáles se repiten.
4. **Demostrar:** probar que el patrón siempre es válido, con un argumento o revisando todos los casos.
5. **Valorar:** conservarlo solo si aparece con cierta frecuencia y una persona puede reconocerlo y explicarlo.
6. **Comparar:** buscarlo en foros y catálogos antes de presentarlo como nuevo.

### Qué no es posible, y por qué

- **Resolver más que la búsqueda:** el retroceso ya resuelve cualquier sudoku con solución única. Una técnica nueva no aumenta lo que un ordenador puede resolver, solo lo hace más comprensible.
- **Bajar de 17 pistas:** con menos hay varias soluciones, y ninguna deducción correcta puede elegir entre ellas.
- **Garantizar que la técnica sea inédita:** no existe un catálogo completo. Muchos patrones «nuevos» son casos de cadenas o conjuntos ya conocidos.
- **Asegurar que sea útil:** los atascos son rarísimos en sudokus al azar, así que un patrón nuevo puede ser correcto y no aparecer casi nunca.

### Propuesta para la hoja de ruta

Conviene avanzar de lo seguro a lo incierto:

1. Añadir peces con aleta y cadenas alternas, y medir cuántas contradicciones evitan en el banco.
2. Incorporar el anillo de Phistomefel como conocimiento oculto.
3. Reunir una colección de sudokus extremos y probar con ella el método de búsqueda.
4. Si aparece un patrón útil y no documentado, ponerle nombre y dedicarle una lección propia.

Quedan por decidir el esfuerzo que se dedicará al paso 3 y si la app debe incluir sudokus que hoy no puede explicar.

**Cómo leer los datos.** Los sudokus al azar se generaron quitando pistas una a una hasta que no sobraba ninguna, con 24 de media. Un resultado sin fallos en 8.968 casos indica que los atascos son muy raros, no que no existan.

## Referencias

- P. Norvig, [Solving Every Sudoku Puzzle](https://norvig.com/sudoku.html), 2006.
- D. E. Knuth, [Dancing links](https://arxiv.org/abs/cs/0011047), 2000 (consultado el resumen).
- Wikipedia, [Sudoku solving algorithms](https://en.wikipedia.org/wiki/Sudoku_solving_algorithms).
- J. Espasa y otros, [Using Small MUSes to Explain How to Solve Pen and Paper Puzzles](https://arxiv.org/abs/2104.15040), 2021 (consultado el resumen).
- [Solving Loki (11.9) with Oddagons](https://billerbop.blogspot.com/2025/08/solving-loki-119-with-oddagons.html), 2025.
- J. Eldredge, [The Phistomefel Ring](https://jordaneldredge.com/phistomefel/), 2022.
- SudokuWiki, [Exocet](https://www.sudokuwiki.org/Exocet).
- Fundamentos teóricos: [Bases matemáticas del sudoku](bases-matematicas.md).
- Código y banco de Sudoku Nueve: `engine/Grid.java`, `engine/Logic.java`, `tools/MakeBank.java` y `assets/puzzles.txt`.
