# Origen y aleatoriedad de los sudokus

25 de diciembre de 2026

## Resumen

Los 6.900 sudokus proceden de un generador propio, `tools/MakeBank.java`, y no de una colección externa. La app no crea sudokus nuevos: en cada partida elige uno de ese nivel y lo transforma al azar. Hay 300 de Fácil, Medio y Difícil y 1.000 de cada nivel desde Experto.

- **Variedad visual:** es enorme. Cada sudoku admite 1.218.998.108.160 variantes distintas.
- **Variedad lógica:** es limitada. Hay 300 o 1.000 estructuras por nivel, y una variante conserva la estructura y casi siempre la dificultad.
- **Repeticiones:** desde la versión 2.43, las partidas no repiten base hasta haber jugado todas las de su nivel. Antes, la primera repetición llegaba de media hacia la partida 22.
- **Pendiente:** decidir si se amplía la variedad con un generador y dónde se ejecutaría.

## Fuente del banco

El banco es `assets/puzzles.txt`: 6.900 líneas, cada una con un dígito de nivel y las 81 celdas. Se genera en un ordenador antes de publicar la app, con este procedimiento:

1. Rellenar un tablero vacío con el resolutor, que empieza por un dígito al azar en cada celda, y transformar el resultado.
2. Quitar pistas en orden aleatorio, comprobando cada vez que la solución siga siendo única.
3. Resolver el sudoku con las técnicas de `Logic` y asignarle un nivel.
4. Descartar los que no cumplen los requisitos de su nivel.
5. Comprobar diez variantes para confirmar que siguen en su nivel. En Maestro se perdona una.
6. En Extremo III, si el tablero tiene la carga pero la reparte mal, retocar sus pistas y repetir las comprobaciones. De cada tablero sale un sudoku como mucho.

| Niveles | Cómo se quitan las pistas | Pistas (mínimo, mediana y máximo) |
| --- | --- | --- |
| Fácil | Por parejas simétricas, con 36 pistas como mínimo | 36, 38 y 40 |
| Medio | Por parejas simétricas, con 30 como mínimo | 30, 32 y 34 |
| Difícil a Extremo III | Por parejas simétricas, sin mínimo | 22, 28 y 37 |
| Pocos números | Una a una, hasta que no sobra ninguna; se aceptan 22 o menos | 21, 22 y 22 |

Los datos concuerdan con ese origen: los 5.900 sudokus de los ocho primeros niveles tienen las pistas en simetría de 180°, y ninguno de Pocos números la tiene.

El generador usa semillas fijas, pero reparte el trabajo entre varios hilos y tiene un límite de tiempo. Por eso, volver a ejecutarlo no garantiza el mismo archivo, y el banco guardado es la referencia.

### Requisitos de cada nivel

El nivel no depende solo de la técnica más alta: también cuenta cuánto trabajo pide el sudoku. Los criterios están en `Logic.fits` y se ajustaron en la versión 2.44, después de medir todo el banco.

| Nivel | Técnica más alta | Otros requisitos |
| --- | --- | --- |
| Fácil | Únicos en un bloque | 36 pistas como mínimo |
| Medio | Único candidato y únicos en filas y columnas | 34 pistas como máximo |
| Difícil | Candidatos alineados y parejas | 5 pasos avanzados como máximo |
| Experto | Tríos, cuartetos y X-Wing | 4 pasos avanzados como mínimo |
| Maestro | Rascacielos, alas y pez espada | Entre 6 y 10 pasos avanzados, con dos patrones o más y un atasco temprano |
| Extremo I, II y III | Rectángulo único, W-Wing, cadenas y contradicciones | Menos de 20, de 20 a 49 y de 50 a 120 números que encadenar; el III, además, repartidos |
| Pocos números | Las mismas que en Extremo | La carga de un Extremo III con 22 pistas como máximo |

Un paso avanzado es el que pide algo más que únicos. Hasta la versión 2.43, Pocos números tenía la dificultad de un Extremo I, uno de cada seis Difíciles costaba más que un Experto y 34 Medios eran tan sencillos como un Fácil.

## Del banco a la pantalla

La app lee el banco la primera vez que necesita un tablero, elige una línea y la transforma antes de mostrarla.

![El generador llena un tablero, quita pistas sin perder la solución única, mide la dificultad y guarda el banco; la app elige uno del nivel, lo transforma y lo muestra](origen-aleatoriedad/recorrido.png)

`Grid.shuffle` aplica cuatro cambios al azar, que conservan la solución única:

- renombra los nueve dígitos;
- reordena las filas dentro de cada banda y las tres bandas entre sí;
- hace lo mismo con las columnas y las torres;
- traspone el tablero la mitad de las veces.

La transformación tiene un efecto visible: casi siempre rompe la simetría de las pistas. En 48.000 variantes de prueba, solo 16 la conservaron.

## Selección en cada modo

Todos los modos parten del mismo banco, salvo los retos diarios, que tienen el suyo, y los sudokus recibidos por código.

| Modo | De dónde sale | Qué cambia al repetir |
| --- | --- | --- |
| Partida nueva | Uno de los que faltan por jugar del nivel elegido | Base y transformación, al azar, sin repetir base hasta jugarlas todas |
| Reto diario | Uno de los 300 del nivel que toca ese día, en un banco aparte y fijo | Nada: la misma fecha da el mismo sudoku en todos los teléfonos |
| Lecciones de manejo y exámenes con partida: guardia, muro, sakki y cinco elementos | Uno cualquiera del nivel de cada prueba | Base y transformación, al azar |
| Práctica de técnicas y exámenes de técnicas: dos caras, shuhari y el alumno | 570 posiciones sacadas del banco, 30 por lección | Posición y transformación, al azar |
| Código compartido | El tablero exacto del código | Nada: solo se comprueba que la solución sea única |

Una partida a medias se guarda tal como está y no se vuelve a sortear.

Los retos van de menos a más: lunes, Fácil; martes y miércoles, Medio; jueves y viernes, Difícil; sábado, Experto; y domingo, Maestro. Para que coincidan entre teléfonos, la versión instalada debe tener el mismo banco de retos y el mismo código de transformación.

Desde la versión 2.42, los retos salen de `assets/daily.txt`: una copia de los 1.500 sudokus de Fácil a Maestro que había entonces, en el mismo orden. Así, el banco general puede crecer sin que cambie el reto de ninguna fecha. `DailyTest` compara los retos de 2020 a 2035 con los de la versión 2.41 y falla si uno solo es distinto.

## Grado de aleatoriedad

Es prácticamente imposible ver dos veces el mismo tablero. La misma base solo vuelve, con otro aspecto, después de jugar todas las de su nivel.

| Medida | Resultado |
| --- | --- |
| Sudokus del banco equivalentes entre sí | Ninguno: los 6.900 son esencialmente distintos |
| Variantes distintas de cada sudoku | 1.218.998.108.160 |
| Tableros posibles por nivel, en teoría | 3,66 × 10¹⁴ con 300 bases y 1,22 × 10¹⁵ con 1.000 |
| Límite por nivel del generador de números aleatorios | 2⁴⁸ ≈ 2,81 × 10¹⁴ |
| Variantes que conservaron su nivel | 2.684 de 2.700 (99,4 %) |

### Partidas nuevas

Cada partida crea un `java.util.Random` con una semilla nueva. La elección es prácticamente uniforme entre los sudokus del nivel que faltan por jugar.

La app apunta los que ya han salido, aunque la partida se abandone, y lo incluye en la copia de seguridad. Al completarlos empieza otra vuelta en otro orden, sin repetir el último. Si el banco crece por el final, los nuevos se suman a los que faltan.

Los retos diarios, las lecciones y los exámenes no cuentan para ese recorrido, así que pueden usar una base ya jugada. Hasta la versión 2.42 cada partida era independiente: tras 21 del mismo nivel había un 51 % de probabilidad de haber repetido alguna.

`Random` tiene un estado interno de 48 bits, así que no puede producir todos los tableros teóricos. Para jugar, este límite no tiene efecto práctico.

### Retos diarios

Los retos son **seudoaleatorios y predecibles**: la semilla es el número de día multiplicado por 7.919. Es intencionado, porque todos deben recibir el mismo.

Se simularon diez años de retos desde enero de 2026. En las primeras 52 semanas, cada día de la semana usa entre 43 y 47 bases distintas, un reparto similar al de un sorteo. También puede repetirse una base en dos semanas seguidas, con distinta transformación.

### Creación del banco

El generador no elige entre todos los sudokus posibles con la misma probabilidad. Influyen el orden de búsqueda del resolutor, la retirada simétrica de pistas y los filtros de dificultad. No afecta a la validez, solo a qué tipos de tablero son más frecuentes.

## Pendiente de discutir: generar más sudokus

**Propuesta:** generar en el teléfono los niveles rápidos. Los lentos salen desde la versión 2.44 de un banco ampliado a 1.000 sudokus por nivel, y las repeticiones se evitan desde la 2.43.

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

La unicidad es barata; lo costoso es acertar con la dificultad. Antes de la versión 2.44 se midió el método durante 25 segundos por variante, con un hilo de un Intel Core i7-9750H para cada una:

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
| Recorrer todos los de un nivel en orden aleatorio antes de repetir (hecho en la versión 2.43) | Cambio pequeño; elimina las repeticiones hasta jugarlos todos | No añade sudokus |
| Ampliar el banco en el ordenador (hecho en la versión 2.44, de Experto a Pocos números) | Calidad revisada; unos 27 bytes por sudoku ya comprimido | Sigue siendo finito y exige actualizar la app |
| Generar en el teléfono, en segundo plano | Variedad casi ilimitada, sin conexión | Consume batería y necesita una reserva de tableros preparados |
| **Combinar las tres (recomendada)** | Variedad en los niveles rápidos y calidad en los exigentes | Más código y pruebas |

Los retos diarios ya no dependen de esta decisión: tienen su propio **banco fijo** desde la versión 2.42.

### Decisiones pendientes

- [ ] ¿Basta con evitar repeticiones o se quieren sudokus realmente nuevos?
- [ ] ¿Qué niveles se generarían en el teléfono? Propuesta: Fácil, Medio y Difícil.
- [ ] ¿Cuántos tableros se guardan en reserva por nivel? Propuesta: cinco.
- [x] ¿Qué tamaño tendría el banco ampliado? 1.000 por nivel, de Experto a Pocos números.
- [ ] ¿Se quiere conservar la simetría de las pistas? Exigiría limitar las transformaciones.
- [ ] ¿Se medirá el generador en un teléfono modesto antes de decidir?

## Referencias

| Archivo | Qué contiene |
| --- | --- |
| `assets/puzzles.txt` | Banco de 6.900 sudokus |
| `assets/daily.txt` | Banco fijo de los retos diarios: 1.500 sudokus, de Fácil a Maestro |
| `assets/practice.txt` | 570 posiciones de práctica |
| `tools/MakeBank.java` | Generador del banco y filtros por nivel |
| `src/app/sudokunueve/Store.java` | Lectura de los dos bancos, partidas nuevas y retos diarios (`lines`, `newGame` y `daily`) |
| `src/app/sudokunueve/engine/Daily.java` | Nivel y sudoku de cada fecha |
| `src/app/sudokunueve/engine/Tour.java` | Recorrido de un nivel sin repetir |
| `src/app/sudokunueve/engine/Grid.java` | Resolutor (`solve`) y transformaciones (`shuffle`) |
| `src/app/sudokunueve/engine/Logic.java` | Técnicas, clasificación y requisitos de cada nivel (`profile`, `grade` y `fits`) |
| `test/EngineTest.java` | Comprobación de unicidad y nivel de todo el banco |
| `test/DailyTest.java` | Comprobación de que los retos de cada fecha no cambian |
| `test/TourTest.java` | Comprobación de que las partidas no repiten base |

Documentos relacionados: [Bases matemáticas del sudoku](bases-matematicas.md) y [Algoritmos de resolución de sudokus](algoritmos-resolucion.md).

Las mediciones se hicieron con el código y el banco del proyecto: las de variantes, con los 2.700 sudokus de la versión 2.41. La no equivalencia se comprobó en el banco actual con una huella que no cambia al transformar un tablero: las 6.900 resultaron distintas.
