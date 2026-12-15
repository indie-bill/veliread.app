---
title: "EPUB vs MOBI vs AZW3: which one should you keep"
description: "Three formats, one is a container of web pages, one is a 1990s Palm document, one is Amazon's version of the first. What each stores, who can open it, and when converting is worth the trouble."
category: "Where to Read"
pubDate: "2026-11-24"
authorNote: "Opens all three daily and has opinions about which one survives a decade."
readingMinutes: 7
related: ["kindle-books-on-android", "choosing-an-android-ebook-reader"]
---

Si estás reconstruyendo una biblioteca y solo puedes guardar un formato, guarda **EPUB**. Todo lo de abajo explica por qué, y qué pierdes.

## Qué es en realidad cada formato

**EPUB** es un archivo ZIP de XHTML, CSS e imágenes con un manifiesto. El texto se recompone: el mismo archivo se ve bien en un teléfono, una tableta y un lector de tinta electrónica. Admite fuentes incrustadas, SVG, notas al pie y, en EPUB 3, audio y matemáticas. Es un estándar abierto mantenido por el W3C, y por eso ninguna empresa sola puede retirarle el soporte.

**MOBI** es un formato de la era Palm, adoptado por Mobipocket y luego por Amazon. Es un único binario con HTML dentro, control de estilo mínimo y límites conocidos en imágenes y tablas. Amazon lo retiró para compras nuevas hace años.

**AZW3** es el sucesor de MOBI en Amazon: esencialmente Mobipocket con mejor soporte de CSS y fuentes incrustadas. Es un MOBI mejor, no un estándar portable. Fuera del ecosistema de Amazon, el soporte depende de lectores que lo ingenien a la inversa, y muchos lo consiguen lo bastante bien como para que los archivos AZW3 sin protección se abran sin problema en aplicaciones de terceros.

## La comparación práctica

| | EPUB | MOBI | AZW3 |
|---|---|---|---|
| Se recompone a cualquier pantalla | sí | sí, más o menos | sí |
| Fuentes incrustadas | sí | limitado | sí |
| Tablas y maquetación compleja | bueno | pobre | mejor |
| Notas al pie y emergentes | sí | incómodo | sí |
| Estándar abierto | sí | no | no |
| Soporte de lectores en Android | universal | amplio | amplio |
| Riesgo de perder el soporte | el menor | el mayor | medio |

## Qué cuesta de verdad «convertir»

Convertir entre formatos de texto recomponible suele ser sin pérdidas suficiente como para que nadie lo note. Convertir MOBI a EPUB con Calibre conserva capítulos, notas al pie e imágenes; las principales pérdidas son las elecciones exactas de estilo y a veces el índice. Convertir en el otro sentido es donde cae la calidad: las funciones de EPUB que MOBI no puede expresar se descartan en silencio.

Los libros de maquetación fija —cómics, libros de cocina, infantiles con texto como imagen— son otra cuestión. Convertirlos suele significar rasterizar páginas, y por eso los formatos de cómic existen por separado (véase la guía de CBZ).

## Cuándo convertir, y cuándo no

**Convierte** si tienes un montón de archivos MOBI y quieres una biblioteca en un solo formato, o si tu lector preferido maneja mejor EPUB.

**No conviertas** si el libro es de maquetación fija, si es un escaneo (mantén PDF o DJVU) o si el archivo ya se abre correctamente: convertir es un riesgo que corres sin ganancia.

**Nunca conviertas** una compra protegida con DRM con una herramienta de terceros: la conversión exige romper el cerrojo, lo que es una cuestión legal aparte del soporte del formato.

## La prueba de los diez años

Pregunta qué archivo seguirá abriéndose en 2036. El EPUB, como estándar del W3C con docenas de implementaciones independientes, es la apuesta más segura. Un archivo MOBI depende de la tolerancia continuada de una sola empresa hacia un formato viejo, y Amazon ya dejó de venderlos.

Si estás eligiendo qué archivar, elige EPUB. Guarda el original como copia de seguridad, y mantén instalado un lector diseñado en torno a archivos abiertos en lugar de a una tienda.
