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

- [x] Recorrer los 300 sudokus de cada nivel sin repetir (versión 2.43)
- [ ] Medir el generador en un teléfono modesto
- [ ] Generar en el teléfono los niveles Fácil, Medio y Difícil
- [x] Calibrar los niveles: Pocos números pasa a ser el más exigente, Difícil y Experto dejan de solaparse y Medio pierde los sudokus tan sencillos como un Fácil (versión 2.44)
- [x] Ampliar el banco para los niveles más exigentes: de Experto a Pocos números, 1.000 sudokus de cada uno (versión 2.44)
- [x] Mantener un banco fijo para los retos diarios, para que no cambien los de cada fecha (versión 2.42)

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

Los ocho grados ya están en la app, con su parche y un solo sudoku cada uno. Esto es lo que falta por aprobar. La propuesta completa la escala de shodan a jūgodan: cuatro grados entre godan y jūdan, y otros cuatro entre jūdan y jūgodan. Los parches ya están en [Los grados de Sudoku Nueve](grados.md). Todos los sudokus se completan sin errores ni ayudas, y las cantidades son un punto de partida.

### De rokudan a kudan: cuatro exámenes nuevos

| Grado | Retos previos | Examen final | Qué simboliza |
| --- | --- | --- | --- |
| Rokudan (六段) | Lección de peces con aleta y 3 sudokus Extremo II | **Zanshin, ya en la app (2.40):** completar un tablero y seguir mirando para descubrir qué números cambian unos segundos en silencio, si alguno lo hace | 残心, la atención que permanece cuando todo parece acabado |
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
- [x] Pasar de nueve a diecisiete grados (versión 2.37). Los ocho nuevos piden de momento un sudoku sin errores ni ayudas, con la dificultad del grado anterior
- [x] Definir los trofeos de sabiduría de los ocho grados nuevos: tres por grado, de regalo al ganarlo (versión 2.38)
- [x] Examen final de rokudan, «Después del final» (versión 2.39)
- [x] Corregir tres exámenes (versión 2.40): el sakki ataca por la espalda y con lo difícil por delante, el muro pide justificar un descarte y en zanshin los cambios no dejan rastro
- [x] Cambiar el examen final de jūdan por «El alumno» (versión 2.41): explica sus jugadas y hay que decir si están bien o tocar dónde fallan
- [ ] Definir las lecciones de los ocho grados nuevos
- [x] Separar grados y niveles en el código y contar los sudokus de cada senda por separado, porque varios grados compartirían nivel
- [x] Conservar los grados ya conseguidos, también al restaurar copias de seguridad antiguas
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
- [ ] Decidir qué más se adopta de [El sistema de trofeos de Sudoku Nueve](trofeos.md). Sus ideas ya salen al final de cada partida limpia y se guardan en el Pergamino de Sabiduría de cada senda (versión 2.35); quedan la enseñanza de cada grado, las demostraciones del mes y elegir la idea según la técnica usada
- [ ] Revisar «Abrir un sudoku compartido» y decidir si se quita o se cambia. Hoy es un botón que pide pegar un código. Hay que tener en cuenta:
    - los mensajes de «Compartir» incluyen ese código, así que, si se quita, también hay que cambiarlos;
    - la app se fía del nivel escrito en el código y no comprueba la dificultad real. Si se mantiene, conviene calcularla o no contar esas partidas para los grados.

### Secretos de la app

El jugador no recibiría ningún aviso de que existen: tendría que descubrirlos.

- [ ] Crear un grado extra, superior a jūgodan, como *easter egg*. El candidato es shin gi tai
- [ ] Aprobar o cambiar la definición de shin gi tai (心技体), descrita más abajo, y hacer un prototipo de su prueba. Su parche ya está en [Los grados de Sudoku Nueve](grados.md)
- [ ] Decidir si sōke (宗家) también tiene un lugar entre los secretos. No es un grado, sino el título de quien dirige una escuela, así que encajaría mejor como título único que como un nivel más. Su parche y su explicación ya están en [Los grados de Sudoku Nueve](grados.md)
- [ ] Incorporar elementos ocultos, como retos secretos y conocimiento oculto
- [ ] Crear la sección secreta «Conocimiento oculto», con cinco hallazgos y tres técnicas. La propuesta está en [Conocimiento oculto de Sudoku Nueve](conocimiento-oculto.md). Falta decidir sus pergaminos y cómo se descubre cada pieza
- [ ] Estudiar lecciones nuevas sobre el anillo de Phistomefel, el Tridagon y el Exocet. Las dos últimas necesitan una colección de sudokus extremos que se pueda publicar
- [ ] Decidir cómo mantener el secreto: no mencionarlos en la app, las tiendas ni el marketing, y presentar jūgodan como el grado más alto hasta que se descubra el siguiente

### Shin gi tai: propuesta de grado secreto

Shin gi tai (心技体) no sería el decimosexto dan, sino un reconocimiento por encima de todos ellos. Une mente (心), técnica (技) y cuerpo (体), y su prueba pide las tres cosas a la vez, en un solo sudoku.

- **Cómo se descubre:** solo existe después de ganar jūgodan. Hay que mantener el dedo quieto unos segundos sobre el parche de jūgodan. La app no da ninguna pista.
- **Qué pide:** completar un sudoku Pocos números de principio a fin, sin Pista ni Auto. Un solo fallo termina la prueba, que se puede repetir con otro tablero.
- **Qué gana el jugador:** el parche de shin gi tai aparece junto al de jūgodan. Antes de ganarlo, nada indica que falte.
- **Qué enseña:** «La mente ve, la técnica explica y la mano coloca. Cuando ya no notas dónde acaba una y empieza otra, eso es shin gi tai.»

| Parte | Qué se exige durante el sudoku | De dónde sale |
| --- | --- | --- |
| Shin (心), la mente | Terminar sin ningún error | Las partidas limpias |
| Gi (技), la técnica | Hasta tres veces, cuando el tablero exige una técnica avanzada, justificar un descarte antes de seguir | El muro, examen de yondan |
| Tai (体), el cuerpo | No borrar ni deshacer: cada toque es definitivo | La prueba de la tierra, de jūgodan |

Hay tableros de sobra: 868 de los 1.000 sudokus Pocos números del banco tienen al menos tres descartes avanzados que se pueden justificar sin recurrir a una contradicción. Falta probar si el gesto se descubre por casualidad.

## Orden propuesto

1. Repasar lecciones y exámenes, y evitar las repeticiones del banco (hecho en la versión 2.43).
2. Añadir las nuevas técnicas con sus lecciones y medir su efecto en los niveles.
3. Definir los retos de los ocho grados nuevos y crear sus exámenes; rokudan y nanadan dependen de esas técnicas.
4. Decidir las frases o lecciones breves y mejorar la imagen, para traducir los textos una sola vez.
5. Traducir al japonés.
6. Definir el marketing y publicar en Google Play.
7. Adaptar a iOS y publicar en la App Store.

La búsqueda de patrones propios y la generación de sudokus pueden avanzar en paralelo.
