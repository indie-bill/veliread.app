---
title: "Inspection reading without a table of contents"
description: "Adler's second reading level assumes you can flip to the contents page. On a phone the contents page is a scrolling menu, and the chapter you want is often not in it at all. What survives, and what we changed."
category: "Reading Craft"
pubDate: "2026-11-03"
authorNote: "Spent two weeks timing how long it takes to reach a chapter on a phone before changing the outline panel described here."
readingMinutes: 8
related: ["marginalia-budget"]
---

La lectura de inspección es el nivel que nadie enseña y todo el mundo usa. Tienes un libro del que no estás seguro de querer leer. Le dedicas diez minutos: portada, prefacio, índice, índice analítico, un párrafo del medio de dos capítulos. Luego decides. Adler lo llamó el arte de captar la esencia antes de comprometerse, y el método entero se apoya en un hecho físico: el aparato de un libro está dispuesto para que el ojo pueda recorrerlo deprisa.

Ese aparato es exactamente lo que un teléfono destruye, y la destrucción no es uniforme.

## Para qué servía la página del índice

Un índice impreso es un rectángulo único. Doce capítulos caben en una página, y la forma de la lista —lo largos que son los títulos, dónde rompen las partes, qué capítulos tienen subsecciones— es información que absorbes sin leerla. Puedes ver que el libro está cargado al principio, o que un capítulo triplica la longitud de los demás, antes de haber leído una palabra de ninguno.

En un teléfono de 6,7 pulgadas, el documento de navegación de un EPUB se dibuja como una lista con desplazamiento. Con un tamaño de texto cómodo, una pantalla cabe unas once líneas. Un libro de quince capítulos con subsecciones son treinta y cinco líneas. Así que la lectura de inspección se convierte en un desplazamiento: ves las primeras once, deslizas, ves las once siguientes y has perdido la forma.

Medimos el coste de la forma menos científica disponible: desde una apertura en frío de un PDF de 320 páginas hasta tener en pantalla la frase inicial del capítulo cinco, usando el esquema integrado. La primera versión de nuestra vista de esquema tardaba catorce segundos. Después de aplanarla a una sola columna con la profundidad conservada visualmente en lugar de estructuralmente, la misma tarea tardó seis.

Seis segundos no son un triunfo. Son la diferencia entre un método que usas y un método que te saltas.

## El capítulo que no está en la lista

Aquí es donde el método clásico y el formato de archivo discrepan más seriamente.

La lectura de inspección de Adler te dice que mires el índice analítico y elijas entradas para muestrear. Muchos EPUB no tienen índice analítico: la edición impresa tenía uno y la digital lo quitó porque no se podía hacer funcionar como lista de enlaces. Muchos PDF no tienen esquema: los libros escaneados no tienen ninguno por construcción, y buena parte de la literatura nacida digital tiene un esquema que nombra «Capítulo 1» hasta «Capítulo 12» y nada más.

Un PDF académico de los últimos veinte años suele tener un esquema de verdad, porque el sistema de composición que lo produjo emite uno automáticamente. Un escaneo de un libro de bolsillo de 1962 no lo tiene, y nunca lo tendrá.

Así que la lectura de inspección en un dispositivo se divide en dos casos que casi no tienen nada en común. En el primero tienes una estructura de navegación y el problema es presentarla de forma compacta. En el segundo no tienes estructura, y la única manera de sobrevolar el libro es recorrerlo a ciegas mirando las páginas.

## Creímos que el problema era la interfaz

La primera versión del panel de esquema era un árbol de verdad: partes, capítulos, subsecciones, desplegables. Era exacto y era lento de escanear, porque un árbol a la anchura de un teléfono gasta la mayor parte del espacio horizontal en sangría.

Supusimos que el arreglo era un árbol mejor. El arreglo era dejar de dibujar un árbol y mostrar el esquema como una lista única con sangría, donde la profundidad se expresa por el tamaño de la letra y una línea fina, no por espacio en blanco a la izquierda. La estructura sigue ahí; el espacio que ocupa, no.

La segunda suposición que tuvimos que abandonar era que el lector quiere saltar a un capítulo. Quiere saltar a un *punto del argumento*, que muchas veces es una sección dentro de un capítulo. Un esquema a nivel de capítulo hace imposible la lectura de inspección en un libro cuyos capítulos duran cuarenta páginas. Por eso la lista mantiene visibles las entradas de subsección en lugar de plegarlas bajo su padre.

## Qué promete de verdad el formato de archivo

Merece la pena ser preciso sobre qué puede esperar un lector, porque los dos formatos dominantes prometen cosas distintas y ninguno promete un esquema utilizable.

Un archivo EPUB 3 contiene un documento de navegación: una lista estructurada de enlaces a los sitios que el editor decidió que eran navegables. Es obligatorio en la especificación y opcional en la práctica, porque los archivos EPUB 2 que forman la mayor parte del fondo de dominio público son anteriores a él. Cuando un conversor genera uno a partir de marcado antiguo, el resultado suele ser una lista de todos los títulos del archivo, incluido «Capítulo» como un título y el nombre del capítulo como otro separado, lo que produce un esquema con el doble de entradas que de capítulos y sin forma de saber cuál es cuál.

Un PDF contiene un diccionario de esquema opcional: un árbol de títulos que apuntan a números de página. No es obligatorio, y los libros escaneados nunca lo tienen. Cuando existe, es casi siempre exacto, porque lo escribió el mismo software que maquetó las páginas.

La consecuencia práctica es que la calidad de la lectura de inspección en un dispositivo depende de qué tipo de archivo descargaste por casualidad, y el archivo no te avisa antes de abrirlo. Dos ediciones del mismo libro, descargadas del mismo sitio en días distintos, pueden comportarse de manera completamente distinta.

Consideramos detectar el esquema al importar y etiquetar los libros que no tienen ninguno, para que el lector supiera qué se lleva. No lo publicamos, porque la etiqueta era exacta e inútil: saber de antemano que un libro no tiene índice no cambia lo que haces con él.

## Qué no resuelve esto

Tres límites honestos.

No ayuda con la ficción, porque la ficción no tiene un argumento que inspeccionar. El primer capítulo es la muestra; para eso está la muestra.

No reconstruye un esquema que falta. Si un PDF escaneado no tiene marcadores, el lector puede ofrecer miniaturas de página y nada más listo; producir un índice a partir de un escaneo exige OCR y una suposición, y una suposición mala es peor que un panel vacío, porque te manda a la página equivocada con confianza.

Y no sustituye al índice analítico. Un índice analítico de verdad es un mapa de *conceptos*, y buscar una palabra no es la misma operación: la búsqueda encuentra la cadena, el índice encuentra la idea bajo un epígrafe que eligió el autor. Nada en una aplicación de lectura puede inventar eso.

## La pequeña decisión que produjo

El único cambio que conservamos de todo esto no tiene glamur: el panel de esquema se abre a una anchura fija, en una sola columna, con las entradas de subsección visibles por defecto, y recuerda hasta qué profundidad bajaste.

Esa es la función entera. No es un replanteamiento de la lectura de inspección. Es el reconocimiento de que el método necesita la forma entera de un libro visible de un vistazo, y de que una lista con desplazamiento de treinta y cinco líneas no puede darla a menos que cada línea tenga la misma anchura.

Si quieres la otra mitad de este argumento —qué pasa cuando empiezas a marcar el texto que inspeccionaste—, está en la nota siguiente, sobre la anotación y el tamaño de un margen.
