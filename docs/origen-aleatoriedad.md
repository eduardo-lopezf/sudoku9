# Origen y aleatoriedad de los sudokus

25 de diciembre de 2026

## Resumen

Los 2.700 sudokus proceden de un generador propio, `tools/MakeBank.java`, y no de una colección externa. La app no crea sudokus nuevos: en cada partida elige uno de los 300 de ese nivel y lo transforma al azar.

- **Variedad visual:** es enorme. Cada sudoku admite 1.218.998.108.160 variantes distintas.
- **Variedad lógica:** es limitada. Solo hay 300 estructuras por nivel, y una variante conserva la estructura y casi siempre la dificultad.
- **Repeticiones:** la app no evita repetir base. En un mismo nivel, la primera repetición llega de media hacia la partida 22, aunque con otro aspecto.
- **Pendiente:** decidir si se amplía la variedad con un generador y dónde se ejecutaría.

## Fuente del banco

El banco es `assets/puzzles.txt`: 2.700 líneas, cada una con un dígito de nivel y las 81 celdas. Se genera en un ordenador antes de publicar la app, con este procedimiento:

1. Rellenar un tablero vacío con el resolutor, que empieza por un dígito al azar en cada celda, y transformar el resultado.
2. Quitar pistas en orden aleatorio, comprobando cada vez que la solución siga siendo única.
3. Resolver el sudoku con las técnicas de `Logic` y asignarle un nivel.
4. Descartar los que no cumplen los requisitos de su nivel.
5. En Maestro y Extremo, comprobar además diez variantes para confirmar que la dificultad se mantiene.

| Niveles | Cómo se quitan las pistas | Pistas (mínimo, mediana y máximo) |
| --- | --- | --- |
| Fácil | Por parejas simétricas, con 36 pistas como mínimo | 36, 38 y 40 |
| Medio | Por parejas simétricas, con 30 como mínimo | 30, 32 y 39 |
| Difícil a Extremo III | Por parejas simétricas, sin mínimo | 23, 27-28 y 37 |
| Pocos números | Una a una, hasta que no sobra ninguna; se aceptan 22 o menos | 20, 22 y 22 |

Los datos concuerdan con ese origen: los 2.400 sudokus de los ocho primeros niveles tienen las pistas en simetría de 180°, y ninguno de Pocos números la tiene.

El generador usa semillas fijas, pero reparte el trabajo entre varios hilos y tiene un límite de tiempo. Por eso, volver a ejecutarlo no garantiza el mismo archivo, y el banco guardado es la referencia.

## Del banco a la pantalla

La app lee el banco la primera vez que necesita un tablero, elige una línea y la transforma antes de mostrarla.

![El generador llena un tablero, quita pistas sin perder la solución única, mide la dificultad y guarda el banco; la app elige uno de los 300, lo transforma y lo muestra](origen-aleatoriedad/recorrido.png)

`Grid.shuffle` aplica cuatro cambios al azar, que conservan la solución única:

- renombra los nueve dígitos;
- reordena las filas dentro de cada banda y las tres bandas entre sí;
- hace lo mismo con las columnas y las torres;
- traspone el tablero la mitad de las veces.

La transformación tiene un efecto visible: casi siempre rompe la simetría de las pistas. En 48.000 variantes de prueba, solo 16 la conservaron.

## Selección en cada modo

Todos los modos parten del mismo banco, salvo los sudokus recibidos por código.

| Modo | De dónde sale | Qué cambia al repetir |
| --- | --- | --- |
| Partida nueva | Uno de los 300 del nivel elegido | Base y transformación, al azar |
| Reto diario | Uno de los 300 del nivel que toca ese día | Nada: la misma fecha da el mismo sudoku en todos los teléfonos |
| Lecciones de manejo y exámenes con partida: guardia, muro, sakki y cinco elementos | Uno de los 300 del nivel de cada prueba | Base y transformación, al azar |
| Práctica de técnicas y exámenes de técnicas: dos caras, shuhari y enseñar | 570 posiciones sacadas del banco, 30 por lección | Posición y transformación, al azar |
| Código compartido | El tablero exacto del código | Nada: solo se comprueba que la solución sea única |

Una partida a medias se guarda tal como está y no se vuelve a sortear.

Los retos van de menos a más: lunes, Fácil; martes y miércoles, Medio; jueves y viernes, Difícil; sábado, Experto; y domingo, Maestro. Para que coincidan entre teléfonos, la versión instalada debe tener el mismo banco y el mismo código de transformación.

## Grado de aleatoriedad

Es prácticamente imposible ver dos veces el mismo tablero, pero sí es habitual volver a jugar la misma base con otro aspecto.

| Medida | Resultado |
| --- | --- |
| Sudokus del banco equivalentes entre sí | Ninguno: los 2.700 son esencialmente distintos |
| Variantes distintas de cada sudoku | 1.218.998.108.160 |
| Tableros posibles por nivel, en teoría | 3,66 × 10¹⁴ |
| Límite por nivel del generador de números aleatorios | 2⁴⁸ ≈ 2,81 × 10¹⁴ |
| Variantes que conservaron su nivel | 2.684 de 2.700 (99,4 %) |

### Partidas nuevas

Cada partida crea un `java.util.Random` con una semilla nueva. La elección entre los 300 es prácticamente uniforme e independiente de las partidas anteriores.

Esa independencia explica las repeticiones. Tras 21 partidas del mismo nivel hay un 51 % de probabilidad de haber repetido alguna base. Es difícil que alguien lo note, porque cambian los dígitos y las posiciones, pero el razonamiento necesario es esencialmente el mismo.

`Random` tiene un estado interno de 48 bits, así que no puede producir todos los tableros teóricos. Para jugar, este límite no tiene efecto práctico.

### Retos diarios

Los retos son **seudoaleatorios y predecibles**: la semilla es el número de día multiplicado por 7.919. Es intencionado, porque todos deben recibir el mismo.

Se simularon diez años de retos desde enero de 2026. En las primeras 52 semanas, cada día de la semana usa entre 43 y 47 bases distintas, un reparto similar al de un sorteo. También puede repetirse una base en dos semanas seguidas, con distinta transformación.

### Creación del banco

El generador no elige entre todos los sudokus posibles con la misma probabilidad. Influyen el orden de búsqueda del resolutor, la retirada simétrica de pistas y los filtros de dificultad. No afecta a la validez, solo a qué tipos de tablero son más frecuentes.

## Pendiente de discutir: generar más sudokus

**Propuesta:** evitar primero las repeticiones del banco actual y, después, generar en el teléfono los niveles rápidos. Los niveles lentos seguirían saliendo de un banco ampliado.

### Algoritmo propuesto

Es el método de `MakeBank`, con una elección más aleatoria del tablero inicial:

```text
generar(nivel):
    repetir:
        solución ← llenar un tablero, con los dígitos de cada celda en orden aleatorio
        puzle ← copia de solución
        para cada celda, o pareja simétrica, en orden aleatorio:
            si al quitarla quedan menos pistas que el mínimo del nivel: parar
            quitarla
            si contar_soluciones(puzle, máximo 2) ≠ 1: devolverla
        si puzle no cumple los requisitos del nivel: volver a empezar
        si es Maestro o Extremo y su dificultad no es estable: volver a empezar
        si equivale a uno ya usado: volver a empezar
        devolver puzle
```

La solución única está garantizada, porque ninguna pista se retira sin comprobarlo. Barajar los nueve dígitos en cada celda amplía la variedad respecto al método actual, que solo cambia el dígito inicial, aunque tampoco da una distribución uniforme.

### Coste por nivel

La unicidad es barata; lo costoso es acertar con la dificultad. Se midió el método actual durante 25 segundos por variante, con un hilo de un Intel Core i7-9750H para cada una:

| Nivel | Tiempo medio por sudoku aceptado | Filtros que faltan por aplicar |
| --- | --- | --- |
| Fácil | 0,5 ms | Ninguno |
| Medio | 3 ms | Ninguno |
| Difícil | 0,1 s | Ninguno |
| Experto | 8 s (solo 3 casos) | Ninguno |
| Maestro | 2,5 s (solo 10 casos) | Estabilidad |
| Extremo I y II | 0,3 s | Estabilidad |
| Extremo III | 0,8 s | Reparto de la dificultad y estabilidad |
| Pocos números | 0,7 s | Ninguno |

Con esos filtros, el coste real de Maestro y Extremo será mayor. Falta medirlo en un teléfono, que probablemente será más lento.

### Opciones

| Opción | Ventaja | Inconveniente |
| --- | --- | --- |
| Recorrer los 300 en orden aleatorio antes de repetir | Cambio pequeño; elimina las repeticiones durante 300 partidas | No añade sudokus |
| Ampliar el banco en el ordenador | Calidad revisada; unos 27 bytes por sudoku ya comprimido | Sigue siendo finito y exige actualizar la app |
| Generar en el teléfono, en segundo plano | Variedad casi ilimitada, sin conexión | Consume batería y necesita una reserva de tableros preparados |
| **Combinar las tres (recomendada)** | Variedad en los niveles rápidos y calidad en los exigentes | Más código y pruebas |

Cualquier opción debe **conservar un banco fijo para los retos diarios**. Si cambia el número o el orden de los sudokus de un nivel, cambian también los retos de cualquier fecha aún no guardada.

### Decisiones pendientes

- [ ] ¿Basta con evitar repeticiones o se quieren sudokus realmente nuevos?
- [ ] ¿Qué niveles se generarían en el teléfono? Propuesta: Fácil, Medio y Difícil.
- [ ] ¿Cuántos tableros se guardan en reserva por nivel? Propuesta: cinco.
- [ ] ¿Qué tamaño tendría el banco ampliado? Con 1.000 por nivel ocuparía unos 240 kB comprimidos.
- [ ] ¿Se quiere conservar la simetría de las pistas? Exigiría limitar las transformaciones.
- [ ] ¿Se medirá el generador en un teléfono modesto antes de decidir?

## Referencias

| Archivo | Qué contiene |
| --- | --- |
| `assets/puzzles.txt` | Banco de 2.700 sudokus |
| `assets/practice.txt` | 570 posiciones de práctica |
| `tools/MakeBank.java` | Generador del banco y filtros por nivel |
| `src/app/sudokunueve/Store.java` | Lectura del banco, partidas nuevas y retos diarios (`pick`, `newGame` y `daily`) |
| `src/app/sudokunueve/engine/Grid.java` | Resolutor (`solve`) y transformaciones (`shuffle`) |
| `src/app/sudokunueve/engine/Logic.java` | Técnicas y clasificación (`profile` y `grade`) |
| `test/EngineTest.java` | Comprobación de unicidad y nivel de todo el banco |

Documentos relacionados: [Bases matemáticas del sudoku](bases-matematicas.md) y [Algoritmos de resolución de sudokus](algoritmos-resolucion.md).

Las mediciones se hicieron con el código y el banco actuales del proyecto. La no equivalencia se comprobó con una huella que no cambia al transformar un tablero: las 2.700 resultaron distintas.
