---
title: "CBZ and CBR on Android: what the format is and which readers open it"
description: "A CBZ is a ZIP file of images with a misleading name. That explains both why comic readers on phones look strange and why some apps refuse to open a file that is, technically, a valid archive."
category: "Where to Read"
pubDate: "2026-11-13"
authorNote: "Added comic archive support so that image-only CBZ files open without converting them first."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Los archivos de cómic son el formato más malentendido en Android. Un CBZ es un archivo ZIP de imágenes, opcionalmente con un `ComicInfo.xml` que describe la serie, renombrando un `.zip` a `.cbz`. Un CBR es lo mismo en un archivo RAR. No hay DRM, ni índice, ni tabla de contenidos: solo páginas, en orden alfabético.

Esa simplicidad es la razón por la que los archivos de cómic son portables y por la que los lectores no se ponen de acuerdo sobre ellos.

## Por qué algunas aplicaciones rechazan un archivo válido

Tres razones, todas comunes:

**El filtro de extensión.** Una aplicación que solo reconoce `epub`, `pdf` y `txt` no mostrará el archivo en absoluto, aunque pudiera abrirlo como un ZIP de imágenes.

**El orden de las páginas.** Los archivos se leen en orden de clasificación natural, así que `page10.png` va antes que `page2.png` en una ordenación numérica ingenua. Los buenos lectores ordenan naturalmente; los malos muestran las páginas en un orden que parece aleatorio.

**La memoria.** Un cómic de 200 páginas con 2.000 píxeles de ancho no es un documento; es un álbum de fotos. Los lectores que decodifican cada página en memoria se quedan sin ella. Los que decodifican una página a la vez, no.

## Qué comprobar antes de comprometerte con un lector

Abre un cómic de al menos 20 páginas y comprueba cuatro cosas:

1. ¿Aparece en la lista de archivos sin renombrar la extensión?
2. ¿Están las páginas en el orden correcto?
3. ¿Sigue siendo instantáneo pasar páginas hacia delante y hacia atrás después de la décima?
4. ¿Recuerda la página en la que paraste, por archivo?

El cuarto punto es donde fallan en silencio la mayoría de los lectores. Un cómic se lee en muchas sesiones cortas; si el lector siempre empieza en la página uno, dejarás de usarlo.

## ¿Y convertir en su lugar?

Convertir CBZ a PDF no resuelve nada en un teléfono: cambias un formato bien entendido por uno más pesado. Convertir a EPUB es peor: los cómics no son texto, y el contenedor EPUB de maquetación fija añade una especificación sin añadir una función.

La única conversión que merece la pena es renombrar `.cbr` a `.cbz` cuando el archivo es en realidad un ZIP mal etiquetado por una herramienta vieja. Compruébalo con cualquier visor de archivos: si se abre como un ZIP normal, renómbralo.

## Qué lectores de Android manejan cómics

Moon+ Reader, KOReader, Librera y OmniShelf abren CBZ y CBR. Las diferencias están en el orden de las páginas, en la velocidad de paso con imágenes grandes y en si el lector recuerda tu sitio por archivo. En un teléfono, la pantalla es lo bastante pequeña como para que un lector que ajusta la página al ancho y te deja tocar dos veces para ampliar suela ser más cómodo que uno con navegación elaborada viñeta a viñeta.

Si tu biblioteca es de cómics *y* de libros, elige el lector que hace bien las dos cosas en lugar de instalar dos: cambiar de aplicación por un formato es una fricción que pagas en cada sesión.
