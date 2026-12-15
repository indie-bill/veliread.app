---
title: "DJVU on Android: the format that scans better than PDF"
description: "DJVU exists because scanned pages are images, not text, and PDF stores them badly. The format is smaller, faster on old phones, and supported by fewer readers than it deserves."
category: "Where to Read"
pubDate: "2026-11-17"
authorNote: "Kept DJVU support in the fork because scanned academic books still arrive in this format."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Un archivo DJVU es un libro escaneado codificado para cómo son de verdad los escaneos: mucho papel blanco, poca tinta y un fondo que se repite. El formato se diseñó en AT&T en los años noventa exactamente para esto, y para cierto tipo de libro sigue ganando al PDF en un teléfono por un margen amplio.

## Dónde gana todavía el DJVU

Un libro académico escaneado de 300 páginas en PDF suele ocupar de 60 a 200 MB. El mismo libro en DJVU suele ocupar de 5 a 20 MB, y las páginas se dibujan más rápido en un dispositivo antiguo porque el decodificador hace menos trabajo. En un teléfono con 3 GB de RAM y un chip de gama media, esa diferencia es la diferencia entre un libro utilizable y un indicador de progreso girando.

El DJVU también maneja mejor las capas de texto en un caso concreto: el OCR aplicado a una página escaneada se puede guardar junto a la imagen, así que el libro sigue siendo consultable sin recomponerse.

## Dónde pierde

En casi todo lo demás. No hay una manera convencional de crear un archivo DJVU: necesitas `djvulibre` y un flujo de escaneo. Editar no es una cosa que exista. La selección de texto solo funciona cuando hay una capa de OCR, e incluso entonces la maquetación del texto no se conserva. Y el número de aplicaciones de Android que lo abren es pequeño, que es el problema real del formato.

## Qué lectores de Android abren DJVU

Librera y su fork OmniShelf abren DJVU, usando un decodificador nativo. KOReader lo admite en la mayoría de las compilaciones. Moon+ Reader, no. Si el DJVU forma parte de tu biblioteca, esa única fila reduce la elección a dos o tres aplicaciones.

## Convertir DJVU a PDF

Es posible, y es una elección razonable si tienes que usar un lector sin soporte para DJVU: la herramienta habitual es `ddjvu`, de djvulibre:

```
ddjvu -format=pdf -quality=85 book.djvu book.pdf
```

Espera que el archivo crezca de tres a diez veces. Las páginas escaneadas pasan a guardarse como imágenes con una compresión menos eficiente, que es exactamente el problema que el DJVU se inventó para resolver.

## Cuando el teléfono es el dispositivo equivocado para el archivo

Un escaneo A4 de 300 páginas no es cómodo en una pantalla de 6 pulgadas, sea cual sea el formato. Si lees DJVU con regularidad, un dispositivo de tinta electrónica o una tableta te servirá mejor que cualquier aplicación de teléfono: el formato está bien, la pantalla es la restricción. Para un uso ocasional, basta un lector que abra DJVU sin convertir.
