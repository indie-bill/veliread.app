---
title: "The button that could never show"
summary: "A row promising to turn off ads in exchange for a video survived the fork for months, invisible because the flag that feeds it always says no. Hidden is not gone: dead monetisation is a promise waiting to contradict itself, and removing it is part of keeping the promise."
date: "2026-10-28"
order: 14
readingMinutes: 6
language: "es"
---

Un lector gratuito sin anuncios hace una promesa, y un código la hace miles de veces: cada fila que podría mostrar un anuncio, cada enganche que podría contar un clic, cada trozo de código que una vez esperó una red. La mayoría están muertos cuando ocurre el fork, protegidos por una bandera que siempre evalúa a falso. El código muerto no aparece en la interfaz, así que durante mucho tiempo nadie lo miró.

## La fila

El pie del lector llevaba una fila: mira un vídeo corto, desactiva los anuncios durante tres horas. Estaba en dos maquetaciones, con su icono, su texto, su método de enlace y su manejador de clic conectado a una retrollamada de recompensa. Nada de eso podía aparecer nunca, porque la decisión que lo gobierna —`isShowAdsInApp`— devuelve falso incondicionalmente en esta compilación. La fila era una promesa que el producto ya había roto, conservada en ámbar.

## La reversión

La historia esperada es que las cosas escondidas sigan escondidas. El riesgo real es más sutil: un cambio futuro en la bandera, un refactor inocente de la protección, una prueba que ejercite la rama; cualquiera de esos habría hecho aparecer la fila, y la aparición habría sido un error que nadie recordaba posible. Escondido no es ido. Es aplazado.

La retirada fue mecánica: dos bloques de maquetación, un enlace, dos puntos de llamada, dos campos. Lo interesante es lo que se quedó. El método de recompensa en sí permanece como código vacío, porque la política de sin anuncios vive en esa bandera, y ese código es la única fuente de verdad de la política. Quitar la interfaz y mantener la puerta es el mismo movimiento que quitar los síntomas y mantener el diagnóstico.

## Qué no resuelve esto

Hay otros residuos de la misma forma: tarjetas promocionales de otras aplicaciones, cadenas que describen funciones que la compilación no tiene, entradas de menú que no llevan a ninguna parte. Cada uno necesita la misma auditoría: qué tendría que volverse verdad para que esto aparezca, y quién lo notaría. La auditoría no tiene glamur. Es la diferencia entre una promesa implementada y una promesa afirmada.

## La decisión de producto

«Sin anuncios» es una afirmación de producto. En código, es una propiedad del árbol entero, no de las pantallas que casualmente se dibujan. Un lector que no puede mostrar un anuncio, ni por accidente, mantiene mejor la promesa que uno que simplemente elige no mostrarlo.
