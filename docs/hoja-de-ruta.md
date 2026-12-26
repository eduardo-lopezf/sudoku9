# Hoja de ruta de Sudoku Nueve

26 de diciembre de 2026

**Nuestra meta: ser la mejor app de sudoku del mundo.** Cada pendiente de esta hoja debe acercarnos a ella; si no lo hace, se replantea o se descarta.

Para lograrlo, el plan es publicar Sudoku Nueve en Google Play y en la App Store, con más variedad de sudokus y en español, inglés y japonés. La versión actual es solo para Android. Aún no hay fechas.

## Contenido y calidad

- [ ] Repasar las lecciones y los exámenes finales. Responsable: Eduardo
- [ ] Mejorar la imagen de la app: definir qué abarca (icono, pantallas, ilustraciones o identidad visual)
- [ ] Desactivar el modo de prueba al terminar el repaso y antes de publicar (`Store.TESTING = false`)

## Más sudokus, con solución única

El análisis, el algoritmo y las decisiones previas están en [Origen y aleatoriedad de los sudokus](origen-aleatoriedad.md).

- [ ] Recorrer los 300 sudokus de cada nivel sin repetir
- [ ] Medir el generador en un teléfono modesto
- [ ] Generar en el teléfono los niveles Fácil, Medio y Difícil
- [ ] Ampliar el banco para los niveles más exigentes
- [ ] Mantener un banco fijo para los retos diarios, para que no cambien los de cada fecha

## Técnicas y conocimiento

- [ ] Investigar nuevas técnicas de resolución y decidir cuáles merecen una lección o una pista
- [ ] Buscar conocimiento de difícil acceso que haya faltado consultar: artículos completos, libros, foros especializados y publicaciones japonesas
- [ ] Leer las fuentes que solo se han consultado en resumen o a través de otras: McGuire, Knuth, Felgenhauer y Jarvis, Herzberg y Murty, Yato y Seta, y Rosenhouse y Taalman

### Propuesta de nuevas técnicas

Servirían para explicar sudokus más difíciles, no para usar menos de 17 números, que es el mínimo demostrado. El análisis está en [Algoritmos de resolución de sudokus](algoritmos-resolucion.md).

- [ ] Añadir peces con aleta y cadenas alternas, cada una con su lección
- [ ] Medir cuántas contradicciones evitan en el banco y si cambian el nivel de algún sudoku
- [ ] Incorporar el anillo de Phistomefel como conocimiento oculto, dentro de los secretos de la app
- [ ] Reunir sudokus extremos y buscar en ellos patrones propios con el método de seis pasos
- [ ] Si aparece un patrón útil y no documentado, ponerle nombre y dedicarle una lección
- [ ] Comprobar si la app resuelve los 49.151 sudokus de 17 números conocidos; requiere descargar la colección

Falta decidir cuánto esfuerzo dedicar a buscar patrones propios y si la app debe incluir sudokus que hoy no puede explicar.

## Ocho grados nuevos: propuesta de retos y exámenes

La propuesta completa la escala de shodan a jūgodan: cuatro grados entre godan y jūdan, y otros cuatro entre jūdan y jūgodan. Los parches ya están en [Los grados de Sudoku Nueve](grados.md). Todos los sudokus se completan sin errores ni ayudas, y las cantidades son un punto de partida.

### De rokudan a kudan: cuatro exámenes nuevos

| Grado | Retos previos | Examen final | Qué simboliza |
| --- | --- | --- | --- |
| Rokudan (六段) | Lección de peces con aleta y 3 sudokus Extremo II | **Zanshin:** encontrar los 3 números equivocados de un tablero casi terminado. No chocan a simple vista y solo se perdona un fallo | 残心, la atención que permanece cuando todo parece acabado |
| Nanadan (七段) | Lección de cadenas alternas y 3 sudokus Extremo III | **Ma-ai:** resolver un Maestro en el que solo se ven la fila, la columna y el bloque de la celda elegida. Termina al tercer error | 間合い, la distancia justa: saber dónde mirar |
| Hachidan (八段) | 4 sudokus Extremo III | **Henka:** en 5 posiciones, encontrar dos descartes justificados con técnicas distintas. Se perdona un fallo | 変化, la variación: no depender de una sola respuesta |
| Kudan (九段) | 5 sudokus Extremo III | **Fudōshin:** en 5 tableros, seguir un candidato hasta el final y decir si se sostiene o dónde se rompe. Un fallo devuelve la cuenta a cero | 不動心, el corazón que no se altera |

### De jūichidan a jūyondan: un elemento por grado

Los cinco elementos ya existen como examen de jūgodan. Se propone repartirlos: cuatro pasan a los grados nuevos y jūgodan conserva el vacío, sin crear pruebas desde cero.

| Grado | Retos previos | Examen final | Qué simboliza |
| --- | --- | --- | --- |
| Jūichidan (十一段) | 3 sudokus Pocos números | **Tierra:** terminar un tablero empezado sin un solo error, sin borrar ni deshacer | 地, firmeza |
| Jūnidan (十二段) | 4 sudokus Pocos números | **Agua:** resolver un Maestro que cambia de forma | 水, adaptación |
| Jūsandan (十三段) | 5 sudokus Pocos números | **Fuego:** terminar un Difícil antes de que el fuego se apague | 火, decisión |
| Jūyondan (十四段) | 6 sudokus Pocos números | **Viento:** resolver un Medio entero sin notas | 風, ligereza |

Jūgodan mantendría sus 15 sudokus Pocos números y terminaría con el vacío (空): completar de memoria un tablero oculto.

### Pendientes

- [ ] Aprobar o cambiar los retos y exámenes de cada grado
- [ ] Decidir si los elementos se reparten o jūgodan conserva los cinco; en ese caso, faltarían cuatro exámenes nuevos
- [ ] Revisar la dificultad de tierra, fuego y viento, que hoy usan tableros Medio y Difícil, para grados tan altos
- [ ] Decidir si se abandona la idea de nueve grados, uno por nivel: pasarían a ser diecisiete
- [ ] Separar grados y niveles en el código y contar los sudokus de cada senda por separado, porque varios grados compartirían nivel
- [ ] Conservar los grados ya conseguidos, también al restaurar copias de seguridad antiguas
- [ ] Hacer un prototipo de los cuatro exámenes nuevos y comprobar en el banco que hay tableros suficientes
- [ ] Escribir los textos de cada grado y sus lecciones, y traducirlos

## Idiomas y plataformas

- [ ] Traducir la app al japonés, con revisión de una persona nativa, sobre todo en los grados y su simbolismo
- [ ] Adaptar una versión para iOS: decidir entre una app nativa y una base común con Android

## Publicación y marketing

- [ ] Publicar en Google Play: preparar el paquete AAB (ahora se genera un APK) y comprobar la versión de Android exigida
- [ ] Publicar en la App Store, cuando exista la versión para iOS
- [ ] Preparar las fichas de ambas tiendas: textos, capturas y política de privacidad
- [ ] Definir el plan de marketing: público, mensaje, canales, presupuesto y modelo de ingresos

## Ideas por decidir

- [ ] Mostrar algo breve al resolver un nivel de forma limpia, es decir, sin errores ni ayudas. Los nueve niveles ya muestran una idea de conocimiento (versión 2.33); falta decidir si también sale una frase según el contexto. Hay dos opciones, que también podrían combinarse:
    - una lección filosófico-matemática muy ligera;
    - una frase motivadora según el contexto, como el nivel, la racha o un grado recién conseguido.
- [ ] Aplicar en la app que una partida con Auto no es limpia. Hoy muestra «Perfecto» aunque se use Auto. Se propone quitarlo en ese caso y no contar esa partida para la estrella de la copa del mes, pero solo en partidas nuevas, para que nadie pierda lo ya ganado
- [ ] Decidir qué más se adopta de [El sistema de trofeos de Sudoku Nueve](trofeos.md). Sus ideas ya salen al final de cada partida limpia y se guardan en el rollo de cada senda (versión 2.34); quedan la enseñanza de cada grado, las demostraciones del mes y elegir la idea según la técnica usada

### Secretos de la app

El jugador no recibiría ningún aviso de que existen: tendría que descubrirlos.

- [ ] Crear un grado extra, superior a jūgodan, como *easter egg*. Falta decidir su nombre, su simbolismo y cómo se consigue
- [ ] Incorporar elementos ocultos, como retos secretos y conocimiento oculto
- [ ] Decidir cómo mantener el secreto: no mencionarlos en la app, las tiendas ni el marketing, y presentar jūgodan como el grado más alto hasta que se descubra el siguiente

## Orden propuesto

1. Repasar lecciones y exámenes, y evitar las repeticiones del banco.
2. Añadir las nuevas técnicas con sus lecciones y medir su efecto en los niveles.
3. Decidir los ocho grados nuevos y crear sus exámenes; rokudan y nanadan dependen de esas técnicas.
4. Decidir las frases o lecciones breves y mejorar la imagen, para traducir los textos una sola vez.
5. Traducir al japonés.
6. Definir el marketing y publicar en Google Play.
7. Adaptar a iOS y publicar en la App Store.

La búsqueda de patrones propios y la generación de sudokus pueden avanzar en paralelo.
