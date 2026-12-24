# Sudoku Nueve

App de sudoku para Android 7 o posterior, sin anuncios, sin permisos y sin conexión.

- `./build.sh` compila `build/SudokuNueve.apk` (JDK y SDK de Android; sin Gradle).
- `adb install -r build/SudokuNueve.apk` la instala conservando los datos.
- `keystore/` guarda la firma: haz copia, sin ella no se puede actualizar la app instalada.

`src/.../engine` es el motor (reglas, técnicas, pistas), independiente de Android.
`assets/puzzles.txt` es el banco: 300 sudokus por nivel, que la app transforma en cada partida.

Los efectos de sonido son propios: `java tools/MakeSounds.java assets/sounds` los sintetiza de nuevo.
Los trofeos se dibujan en `TrophyView.java`; se gana uno al completar todos los retos de un mes.

Pruebas del motor:

    javac -d build/jvm src/app/sudokunueve/engine/*.java tools/*.java test/*.java
    java -cp build/jvm EngineTest assets/puzzles.txt
    java -cp build/jvm DateTest

`python3 tools/check_api.py` comprueba que la APK compilada no use funciones posteriores a Android 7.

Regenerar niveles del banco (archivo, segundos máximos, sudokus por nivel, primer nivel).
Los retos diarios salen de los niveles 0-4: si los regeneras, cambian.

    java -cp build/jvm MakeBank assets/puzzles.txt 2400 300 7

Los grados de Extremo se deciden por la «carga»: cuántos números hay que encadenar en total
en los pasos difíciles (I: menos de 20, II: 20-49, III: 50-120). El III exige además al menos dos
tramos difíciles y 28 celdas fáciles al final como máximo, por eso tarda unos 20 minutos en generarse. `tools/Analyze.java` la mide.

El Fácil trae siempre 36 números o más. El Maestro exige al menos dos pasos con patrones (rascacielos, XY-Wing...), entre 6 y 10 pasos avanzados
y el primer atasco antes de la celda 16. Para regenerar solo ese nivel (cambia los retos de los domingos):

    java -cp build/jvm MakeBank assets/puzzles.txt 200 300 4 4

`PRUEBA=1 ./build.sh` crea una copia aparte (`app.sudokunueve.prueba`) para probar sin tocar tus datos.
# sudoku9
