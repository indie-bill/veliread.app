---
title: "Proving a screen is readable without looking at it"
summary: "A hierarchy dump tells you what is on the screen, never what it looks like. When the tooling cannot view a screenshot, the contrast of a label becomes a number you can measure from raw pixels - and the measurement caught a 1.8:1 failure that every earlier check had missed."
date: "2026-10-26"
order: 12
readingMinutes: 6
language: "es"
---

Probar la interfaz de un lector sin un par de ojos significa resolver, una y otra vez, la pregunta de qué puede y qué no puede decirte una captura de pantalla. Durante mucho tiempo la respuesta aquí era simple: el volcado de jerarquía lleva todo texto, todo control, toda descripción. Lo que no lleva es color.

Así que cuando alguien preguntó si el mensaje de la estantería vacía sigue siendo legible en modo nocturno, la respuesta honesta era «probablemente». El tema dice fondo negro, el tema de la plataforma dice texto claro, y probabilidad no es verificación.

## La medición

La pantalla es de 1080 por 1920. El volcado da los límites exactos del título. Una captura da los píxeles. Entre los dos cabe un script muy corto: toma la franja dentro de los límites, toma la franja de al lado, compara la luminancia. Los píxeles de los glifos del título midieron 179 sobre un fondo de 0. Eso da una relación de contraste de unos catorce a uno. No «probablemente legible»: legible, medido.

El mismo script, apuntado a la tarjeta de seguir leyendo en el tema claro, devolvió 1,8 a 1. La etiqueta verde estaba sobre una tarjeta translúcida encima de una barra verde: el color de marca había anulado el color de marca, y ninguna comprobación anterior lo notó, porque ninguna comprobación anterior miraba el color. El arreglo fue dejar de pintar la etiqueta de verde y dejar que heredara el color de texto del tema, que es el único color que el diseño ya garantiza en los dos modos.

## La reversión

La expectativa era que la parte difícil de las pruebas visuales fueran los ojos. El hallazgo real es que una medición pequeña y aburrida detecta fallos que los ojos habrían necesitado suerte para ver: una etiqueta una vez y ocho más clara que su fondo parece una errata, no un descuido. Y la medición escala: una vez que existe el script, toda pregunta futura de color queda a una ejecución de distancia, incluidas las que nadie ha hecho todavía.

## Qué no resuelve esto

El muestreo de píxeles mide texto contra su fondo. No dice nada sobre si el texto son las palabras correctas, sobre si un glifo es un cuadro de tofu o sobre si una maquetación es bonita. Una pantalla puede pasar toda medición de contraste y seguir estando mal. La medición es un suelo, no una revisión.

## La decisión de producto

Una aplicación de lectura es, en buena parte, texto sobre un fondo. El contraste es la única propiedad visual que determina si el producto funciona para una parte grande de sus usuarios. Merece el mismo trato que toda otra afirmación del código: verificada, con un número, o no afirmada.
