---
title: "A PDF on a phone does not lose resolution — it loses the page number"
summary: "Reflow makes a two-column paper readable on a six-inch screen and quietly destroys the only thing a citation depends on: the page. What we do about it, and what we refuse to do."
date: "2026-10-07"
order: 1
readingMinutes: 9
language: "es"
---

Toda aplicación de lectura anuncia el reflow. El argumento es simple y verdadero: un PDF está maquetado para papel, un teléfono no es papel, así que el texto se vuelve a componer en una sola columna que cabe en la pantalla. En un artículo de revista a dos columnas, la diferencia es enorme. Sin él estás pellizcando y arrastrando una página diseñada para A4; con él lees igual que lees cualquier otra cosa.

El coste casi nunca se menciona, y no es visual.

## Qué es en realidad un número de página

En un PDF, una página es un objeto físico. La página 214 es un rectángulo de dimensiones fijas, y todo lo que necesita una cita — «véase p. 214, segunda columna» — depende de que ese rectángulo exista y sea estable. Dos personas con teléfonos distintos, tamaños de fuente distintos y márgenes distintos seguirán coincidiendo en qué hay en la página 214, porque la página 214 no se calcula. Se almacena.

El reflow calcula páginas. Toma el flujo de texto, lo mide contra la pantalla y la fuente actuales y produce una secuencia nueva de páginas que no tiene nada que ver con la original. En un teléfono de 6 pulgadas con un tamaño cómodo, un artículo de 300 páginas puede convertirse en 900. La experiencia de lectura mejora muchísimo. La cita deja de tener sentido: «p. 214» en la vista con reflow está en algún punto cerca de la página 640, y será otro número en el siguiente dispositivo, y otro más si el lector cambia el tamaño de la fuente.

Esto no es un error de ninguna aplicación concreta. Es lo que el reflow *es*. La pregunta es qué debe hacer un lector al respecto.

## La decisión

Mantenemos el modelo de página original como fuente de verdad, incluso cuando el texto se muestra con reflow.

En concreto: el lector sabe de qué página original viene cada párrafo recompuesto. El indicador de progreso, el marcador y el campo «ir a la página» hablan todos en números de página originales, no en los calculados. Por eso el contador de páginas al pie de un documento con reflow muestra algo un poco raro —no cuenta las páginas que estás pasando—, pero muestra el número que escribirías en una nota al pie.

La alternativa es lo que hace la mayoría de los lectores: mostrar el número calculado porque es lo que el lector ve en pantalla. Es más intuitivo durante diez segundos e inútil para todos los fines que tiene un número de página.

## Donde esto se vuelve incómodo

Las medias tintas son peores que cualquiera de los dos extremos.

Si la cita dice página 214 y el lector salta a la «página 214» del documento con reflow, aterriza en el lugar equivocado. Así que el salto tiene que resolverse contra la paginación original y luego traducirse de vuelta a la posición con reflow, lo que significa que un salto puede caer en mitad de un párrafo en lugar de al principio de una página, porque el salto de página original ocurrió en mitad de una frase que el reflow movió después.

Lo aceptamos. Un salto que cae una línea fuera es recuperable; uno que cae cuarenta páginas lejos no lo es.

El segundo caso incómodo son las figuras. Una figura en un artículo a dos columnas está anclada a una columna, y el reflow mueve el texto a su alrededor. Algunos lectores reanclan las figuras al párrafo que las cita, lo cual suele ser correcto y de vez en cuando catastrófico: una lámina a página completa que aparecía después de las referencias acaba en mitad de la sección 3, y el lector concluye que el documento está corrupto.

Nuestra regla es conservadora: las figuras se quedan cerca de su posición original en la página, y si eso significa que una figura aparece después del texto que la comenta, pues peor para la lectura. Seguir una referencia «véase Fig. 4» hacia atrás es una habilidad normal de lectura. Reconstruir un documento que alguien reordenó en silencio no lo es.

## Qué hace el reflow con la partición de palabras

El reflow a una columna estrecha la medida, y una medida estrecha con texto justificado produce ríos de espacio en blanco a menos que la partición de palabras esté activada. La mayoría de los sistemas la activan automáticamente.

Nosotros no, por defecto. La partición automática es tan buena como el diccionario del idioma que tiene detrás, y un artículo en inglés con un resumen en alemán partirá el alemán mal durante todo el tiempo que el lector tarde en darse cuenta. Un texto alineado a la izquierda con algunas líneas flojas es una pérdida estética menor; un documento en el que cada cuarta línea corta una palabra en el sitio equivocado es un problema de lectura.

La opción existe, solo que está apagada hasta que se pide.

## Lo que no vamos a hacer

No vamos a renumerar el documento y llamarlo página.

Existe la tentación, cuando el reflow funciona bien, de presentar la paginación recompuesta como la paginación del documento —de esconder la original del todo, como un procesador de textos esconde la diferencia entre un borrador y una prueba—. Hace la interfaz más simple y rompe en silencio el único contrato que un PDF tiene con el mundo exterior: que la página 214 es un sitio al que puedes apuntar.

Un lector que no se puede citar es un visor. Estamos intentando construir la otra cosa.

## Una nota sobre los dos motores

OmniShelf lleva dos motores de PDF, y la elección no es cosmética. Uno es la implementación de referencia que usa la mayoría de los lectores de código abierto; el otro es más rápido con gráficos vectoriales complejos, pero difiere en cómo trata la sustitución de fuentes y en lo que expone sobre el posicionamiento del texto.

El reflow necesita el segundo tipo de información —posiciones de carácter, no solo glifos—, así que el camino del reflow y el de la representación simple no siempre coinciden en dónde acaba una línea. Cuando no coinciden, gana el modelo de página original, porque es de él de quien depende la cita. Es un invariante pequeño, aplicado en un solo sitio, y es la razón por la que el número de página de la esquina se puede creer.

La siguiente nota es sobre la estantería en sí: por qué una novela y un artículo escaneado comparten una cuadrícula, y cuánto cuesta eso.
