---
title: "Standard Ebooks versus the Gutenberg EPUB: where the difference is visible"
description: "Two editions of the same public-domain novel, one transcribed and one re-edited. The typographic gap is real, but it only shows up on certain screens and in certain reading modes — and the metadata difference matters more than the fonts."
category: "Where to Read"
pubDate: "2026-11-09"
authorNote: "Read the same chapter in both editions on three devices, which is how this comparison started."
readingMinutes: 9
related: ["gutenberg-three-books"]
---

Los dos son gratuitos, los dos son legales, los dos son de dominio público, y para un título como *Middlemarch* te darán un archivo con las mismas palabras en el mismo orden. La diferencia está en lo que rodea a las palabras, y es el tipo de diferencia que o es invisible o es inmediatamente obvia según dónde leas.

Leímos el mismo capítulo de la misma novela en las dos ediciones en tres dispositivos y anotamos qué cambiaba.

## Qué hace en realidad Standard Ebooks

El proyecto toma textos de dominio público —a menudo del propio Gutenberg, a veces de escaneos de Internet Archive— y los reedita: ortografía consistente según el periodo de la edición, errores de transcripción corregidos, marcado semántico moderno, una portada diseñada y una hoja de estilo consistente en todo el catálogo.

Ese último punto es el que la gente subestima. Los EPUB de Gutenberg se produjeron a lo largo de décadas por voluntarios distintos con herramientas distintas; el marcado interno va de cuidadoso a casi inexistente. Los archivos de Standard Ebooks son estructuralmente idénticos entre sí, lo que significa que un lector puede hacer suposiciones sobre ellos: sobre dónde están los saltos de capítulo, sobre si la énfasis está marcada, sobre si existe una portada interior.

## Dónde la diferencia es invisible

En un teléfono de 6 pulgadas con el tamaño de texto por defecto, con la hoja de estilo del editor sobrescrita, los dos archivos son casi indistinguibles.

Esto nos sorprendió. Esperábamos que la edición diseñada se sintiera distinta. No lo hace, porque a ese tamaño y con esa anchura de columna dominan los ajustes tipográficos del propio lector: ya has elegido una fuente, un tamaño, un margen y un interlineado, y esas elecciones borran la mayor parte de lo que fijó el editor.

Si lees en un teléfono con tus propios ajustes —que es lo que hace casi todo el mundo—, el argumento tipográfico a favor de Standard Ebooks en buena medida se evapora.

## Dónde se vuelve obvio

Tres condiciones cambian la respuesta.

**Una pantalla grande con el formato del editor activado.** En una tableta de 10 pulgadas o un lector de escritorio, la edición diseñada aparece de inmediato: una portada interior de verdad, epígrafes sangrados correctamente, verso compuesto como verso, cortes de escena como una marca centrada en lugar de tres líneas en blanco. El archivo de Gutenberg al mismo tamaño parece un documento, porque lo es.

**Poesía y teatro.** Es donde las ediciones solo de transcripción se rompen. Los saltos de verso en la poesía y las acotaciones en el teatro son estructurales, y un archivo que los codifica como párrafos con `<br>` se recompondrá en algo que ya no es un poema. Standard Ebooks los marca semánticamente, así que sobreviven a un cambio de fuente.

**Cualquier texto con notas.** Notas al pie que son enlaces de verdad al final de un capítulo, frente a notas dibujadas como números entre corchetes con el texto en un bloque al final del archivo.

## La parte que importa más que la tipografía

Consistencia de metadatos. Toda publicación de Standard Ebooks tiene portada, título limpio, nombre de autor consistente, fecha de publicación de la edición original y una lista de materias.

Los metadatos de Gutenberg son un registro bibliográfico escrito por un catalogador, y son exactos de una manera que no ayuda a una interfaz de biblioteca. Los nombres de autor aparecen en formas variantes; el campo «título» a veces incluye el subtítulo y a veces no; las fechas de publicación se refieren al ebook, no al libro.

Para un lector con cuarenta libros, eso es cosmético. Para un lector con cuatrocientos, decide si el estante es utilizable: ordenar por autor parte a un novelista en tres grafías, y buscar un título falla porque el registro lleva primero el subtítulo.

## Qué recomendaríamos de verdad

Usa Standard Ebooks cuando el título exista allí y pienses leerlo como libro: la edición es mejor, la estructura es fiable y, en una tableta o con los estilos del editor activados, parece un libro publicado.

Usa Gutenberg cuando el título no esté en el catálogo de Standard Ebooks (que es mucho más pequeño, unos mil títulos frente a setenta y cinco mil), cuando quieras una transcripción concreta de una edición concreta, o cuando necesites texto plano para procesarlo.

No supongas que la versión de Standard Ebooks es un *texto* mejor. Es una *edición* mejor de un texto que los dos proyectos tomaron de la misma fuente de dominio público. Si estás citando, comprueba a qué edición se refiere la cita; ninguno de los dos archivos te lo dice por sí solo.

## La cuestión de la portada, que no es cosmética

Una cantidad sorprendente de la diferencia entre las dos ediciones es la portada.

Los EPUB de Gutenberg normalmente no tienen imagen de portada alguna, o tienen una generada con el título en una tipografía por defecto. Standard Ebooks encarga un diseño consistente para todo el catálogo: el mismo formato, el mismo tratamiento tipográfico, un color distinto por género.

En una cuadrícula de biblioteca, eso decide si un estante parece una colección o una carpeta de archivos. La portada es como un lector reconoce un libro de un vistazo, y una portada generada solo es reconocible por el texto del título, lo que significa que lees el estante en lugar de escanearlo.

No esperábamos que esto importara tanto como importó. Cuando pusimos cuarenta títulos de dominio público en un estante, los que tenían portadas diseñadas fueron los que abrimos, y el efecto no era estético: era de navegación.

Hay un límite a hasta dónde llega este argumento. Una portada no hace mejor un texto, y pagar por diseño no sustituye a la edición. Standard Ebooks hace las dos cosas, y por eso la comparación vuelve siempre a la misma conclusión: la diferencia es trabajo editorial, y las partes visibles son las fáciles de fotografiar.

## Los detalles que deciden si un archivo se comporta

Más allá de la tipografía, tres diferencias estructurales aparecen en el uso diario.

**Enlaces internos.** Las notas al pie de Standard Ebooks son enlaces que saltan a una nota y vuelven. Las de Gutenberg a menudo son números entre corchetes con el texto al final del archivo, así que seguir una significa perder tu sitio. En un teléfono esa es la diferencia entre usar las notas e ignorarlas.

**Metadatos de idioma.** Todo archivo de Standard Ebooks declara su idioma, que es lo que permite a un sistema de lectura elegir un diccionario de partición y un corrector ortográfico. Los archivos de Gutenberg con frecuencia lo omiten, y un idioma omitido es la razón de que la partición automática se comporte de forma extraña en algunos títulos de dominio público.

**Marcado semántico.** Los títulos de capítulo están marcados como encabezados en lugar de párrafos con estilo. Suena a tarea doméstica, pero es lo que hace que el esquema del propio lector, su «ir al capítulo» y su índice funcionen. Un archivo con párrafos con estilo tiene un esquema con una sola entrada.

## Dónde se para esto

Esta comparación va de prosa, poesía y teatro en lengua inglesa del canon occidental. No dice nada sobre PDF escaneados, sobre libros ilustrados ni sobre los muchos títulos de Gutenberg en otros idiomas, donde la situación editorial es otra vez distinta.

Tampoco resuelve la cuestión de cuál guardar. Guardamos los dos para un puñado de títulos —la edición de Standard Ebooks para leer, el texto plano de Gutenberg para buscar—, y esa redundancia es en sí una pequeña admisión de que ninguno de los dos está completo.

La función que esto produjo en OmniShelf no tiene glamur: la biblioteca prefiere los metadatos incrustados en el EPUB al nombre del archivo y, cuando dos archivos reclaman el mismo título y autor, conserva los dos y marca el duplicado en lugar de elegir uno en silencio.
