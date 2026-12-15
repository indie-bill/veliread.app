---
title: "The test that could not be automated"
summary: "Four stages, each needing a beat the device could not guarantee, and a permission prompt that hijacked every tap. The bookmark flow works - it is verified by hand. What failed was the attempt to make the machine say so, and the honest move was to let the gate stay smaller."
date: "2026-10-27"
order: 13
readingMinutes: 6
language: "es"
---

Una batería de pruebas de humo es una promesa: cada ejecución en verde dice que estos caminos siguen funcionando. En el momento en que una comprobación falla por motivos que no son del producto, la promesa se rompe del peor modo: la ejecución informa de un error donde no lo hay, y la gente que lee el informe aprende a desconfiar de él.

El flujo de marcadores enseñó esto en cuatro etapas.

## El flujo

Añadir un marcador en el lector lleva cuatro pasos: mantén pulsada una palabra, despliega el panel de selección con el botón de puntos suspensivos, toca la fila de marcador, confirma en un diálogo que nombra la página. Cada paso se verificó a mano primero. Cada paso funciona.

Automatizarlo significaba pilotar los cuatro con tiempos fijos en un emulador que acababa de ejecutar el resto de la batería. La selección necesita una pulsación larga que tiene que caer sobre el texto; el panel necesita un instante para desplegarse; el diálogo necesita su propio compás. Pierde un compás y el toque siguiente cae en la cosa equivocada, y el fallo se parece exactamente a que el producto olvidó cómo se añade un marcador.

## El secuestro

Hubo un segundo fallo que no tenía nada que ver con la aplicación. Un toque equivocado anterior había abierto el asistente de búsqueda, y este empezó a pedir acceso a los contactos. El aviso volvía cada vez que se descartaba, y todo toque de la batería mientras estaba abierto iba al aviso en lugar de a la aplicación. En un emulador sin root no había forma limpia de quitar al solicitante; el bucle tenía que cerrarse concediendo el permiso y dejándolo concedido.

Un entorno de pruebas que puede ser tomado por un diálogo de permisos no es sitio para comprobaciones sensibles al tiempo.

## La decisión

La comprobación se retiró, y el motivo está escrito junto a donde habría vivido. El flujo sigue verificado, a mano, paso a paso, con la evidencia en el registro. Una puerta siempre en rojo es peor que ninguna puerta: la gente deja de leer el informe, y el único fallo real acaba escondido entre el ruido.

Hay una forma general aquí. La automatización vale lo que se pueda confiar en que significan sus fallos. Cuando un fallo puede significar «el producto se rompió» o «el dispositivo estaba cansado» con igual probabilidad, la comprobación pertenece a la columna manual hasta que el entorno pueda distinguir las dos cosas.

## Qué no resuelve esto

Retirar una comprobación no es lo mismo que cubrir el camino. El flujo de marcadores tiene ahora menos presión automatizada sobre él que las otras once comprobaciones, y eso es un hueco real. Se cerrará cuando la batería se ejecute en un dispositivo donde una pulsación larga sea una pulsación larga y un aviso de permisos sea un evento que abre la propia batería.

## La decisión de producto

La batería existe para detectar regresiones, no para producir un número verde. Una puerta honesta y más pequeña vence a una más grande que miente. Toda comprobación se gana su sitio fallando solo cuando el producto lo merece.
