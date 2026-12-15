---
title: "One shelf, two ideas of where I stopped"
summary: "A PDF knows its pages. An EPUB does not know its pages until the screen decides. Storing both kinds of position in one library is the least visible decision in the app, and the one users notice first when it is wrong."
date: "2026-10-09"
order: 2
readingMinutes: 8
language: "es"
---

Pon una novela y un artículo escaneado en la misma estantería y heredas un problema que no tiene nada que ver con ninguno de los dos archivos: los dos documentos no coinciden en qué es una posición.

## Dos clases de posición

Una posición de PDF es una coordenada. Página 214 y, dentro de ella, un rectángulo —normalmente la parte superior de la página, a veces un punto en ella—. La coordenada es estable porque la página es un objeto almacenado con dimensiones fijas. Vuelve a abrir el archivo en otro dispositivo y la página 214 es la misma página.

Una posición de EPUB es un puntero dentro de un flujo de texto. La respuesta del formato es un CFI: una expresión que identifica un lugar en el árbol del documento de contenido, algo así como una ruta que baja por el lomo, entra en un archivo XHTML y luego en un nodo de texto, en un desplazamiento de carácter. Es precisa y completamente ilegible, y no menciona páginas en ningún momento, porque un EPUB no tiene páginas: el sistema de lectura las fabrica a partir de la pantalla, la fuente y el margen actuales.

Así que la biblioteca guarda dos cosas distintas en la misma columna. Para PDF, un número de página y un pequeño desplazamiento. Para EPUB, una cadena de CFI. Ninguna tiene sentido para la otra.

## El porcentaje es la mentira

La solución obvia es normalizar los dos en un porcentaje y mostrarlo. Es lo que hace la mayoría de los lectores, y está mal de una forma difícil de rebatir hasta que ves a alguien usarlo.

El sesenta y dos por ciento de una novela es un lugar real: lees hasta el final del capítulo y paras. El sesenta y dos por ciento de un PDF es aritmética. No te dice nada sobre lo que hay allí, porque la relación entre las páginas de un PDF y su contenido es arbitraria: la página 300 de una antología de 480 puede ser el centro de un relato, o estar en blanco, o ser una lámina. «62 %» es una barra de progreso, no una posición; responde «cuánto queda» y nada más.

Mostramos el porcentaje en la cuadrícula de la biblioteca, porque es lo único que se puede comparar entre formatos de un vistazo. No lo usamos para retomar. Retomar usa el modelo del propio formato.

## Qué hace retomar en realidad

Para un PDF: restaurar la página, restaurar el zoom y el desplazamiento dentro de la página, restaurar el modo de lectura. Si el documento se muestra con reflow, traduce la página original a la posición con reflow y no al revés: la página original es lo que sobrevive a un cambio de fuente.

Para un EPUB: restaurar el CFI y luego verificarlo. Un CFI es frágil de una forma concreta: apunta dentro de un árbol de documento, y si el libro se regeneró, o si un conversor normalizó el XHTML entre sesiones, el mismo CFI puede resolver a un nodo distinto o no resolver en absoluto. Así que la restauración es en dos pasos: resolver y, si la resolución falla, caer al inicio del capítulo más cercano y decirlo discretamente en lugar de abrir en la página uno.

La parte discreta importa. Un lector que reabre un libro en silencio por el principio porque un puntero se quedó obsoleto le enseña al usuario que su progreso no es fiable. Un lector que reabre al principio del capítulo actual ha perdido unas páginas, no una semana de lectura.

## Donde chocan los dos modelos

Las anotaciones son el punto de choque.

Un subrayado en un PDF es un conjunto de rectángulos sobre una página fija. Sobrevive a todo: la página nunca cambia, así que los rectángulos nunca se mueven. Un subrayado en un EPUB es un rango de texto dentro de un documento que puede recomponerse; si el lector cambia el tamaño de la fuente, los rectángulos que representaban el subrayado en pantalla dejan de tener sentido, y el rango hay que medirlo de nuevo contra la maquetación nueva.

Los dos se guardan como un rango de texto más, en el caso del PDF, una geometría en caché. La geometría en caché se trata como una pista de representación, nunca como la verdad. Cuando la pista no concuerda con la maquetación actual —lo que pasa siempre que cambia la pantalla—, la pista se descarta y el rango se mide de nuevo. Eso cuesta más y es la única forma de que un subrayado sobreviva a la rotación, al tamaño de fuente y al reflow.

La alternativa, guardar la geometría como verdad, produce el error clásico: gira el teléfono y todos los subrayados del libro quedan tres líneas por encima del texto que marcan.

## La prueba que importa

La comprobación que hacemos antes de dar por terminada una compilación no es «¿recuerda la página?». Es: abre un PDF, lee hasta la página 40, cambia el tamaño de la fuente, cierra la aplicación, vuelve a abrirla, gira el dispositivo y aterriza en el mismo párrafo.

Esa secuencia es aburrida y ejercita todas las decisiones anteriores a la vez. Cuando pasa, la estantería parece una sola cosa. Cuando falla, los dos formatos parecen dos aplicaciones que casualmente comparten una cuadrícula, que es exactamente lo que un lector nota en un minuto.

La siguiente nota es sobre el color: qué le pasa a un subrayado cuando la pantalla no tiene ninguno.
