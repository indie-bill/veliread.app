---
title: "A highlight that disappears on an e-ink screen"
summary: "Colour highlighters are chosen on a colour screen and read on a greyscale one. The palette has to survive a luminance conversion, or the annotation becomes a slightly darker paragraph."
date: "2026-10-12"
order: 3
readingMinutes: 8
language: "es"
---

Los colores de subrayado se eligen en un editor, en un monitor luminoso, junto a texto blanco sobre una página blanca. Se leen en un teléfono a la luz del día, en un teléfono de noche con el brillo al cuatro por ciento y —para un número significativo de lectores— en una pantalla de tinta electrónica que no tiene color alguno.

El último caso es el que decide la paleta, porque la escala de grises es implacable de una forma concreta: no falla en voz alta. Un subrayado amarillo a plena saturación se convierte en un gris claro muy cercano al fondo de la página. En el editor se ve bien. En el dispositivo es invisible, y el lector concluye que no se guardó el subrayado.

## Qué conserva en realidad la escala de grises

Un panel de tinta electrónica asigna color a luminancia, y la asignación es más o menos perceptiva: el verde contribuye más, el azul menos. Eso significa que dos colores con el mismo *valor* RGB pueden acabar con grises muy distintos: un azul saturado y un amarillo saturado no están a la misma distancia del papel cuando el color desaparece.

La consecuencia práctica para un rotulador: la elección no se puede hacer por el tono. Tiene que hacerse por la diferencia de luminancia entre el subrayado y la página, y esa diferencia tiene que ser lo bastante grande como para verse de un vistazo en una pantalla reflectante con mala luz.

De eso se siguen tres restricciones, y chocan entre sí:

- El subrayado tiene que ser visiblemente más oscuro (o más claro, en modo oscuro) que la página.
- El texto que va encima tiene que seguir siendo legible, lo que limita cuánto puede oscurecerse.
- El subrayado no puede ser tan fuerte que una página con veinte de ellos se vuelva ilegible.

## La paleta que elegimos

Cuatro colores, todos desaturados, todos elegidos por su valor de gris y no por su tono: un ámbar apagado, un verde suave, un azul empolvado y un violeta grisáceo neutro. En color se distinguen. En escala de grises se asignan a cuatro niveles claramente separados.

La prueba es mecánica: convierte la página a escala de grises, mírala desde un metro y pregunta si las frases marcadas se encuentran sin buscarlas. Si dos de los cuatro colapsan en el mismo gris, uno de ellos se sustituye, aunque sea el más bonito del conjunto.

Hay una segunda regla menos obvia: los subrayados se dibujan *debajo* del texto, nunca encima. Dibujar un rectángulo translúcido sobre los glifos queda mejor en una maqueta y arruina el antialiasing en un panel de baja densidad, porque el texto se compone dos veces. Debajo del texto, los bordes de los glifos se mantienen nítidos y el subrayado se comporta como un rotulador sobre papel.

## El modo oscuro es otro problema

Invertir la página no invierte el subrayado de forma sensata. Un amarillo pálido que se lee como subrayado sobre blanco se convierte en un bloque brillante sobre casi negro, y el texto que va encima —que ahora es claro— pierde contraste.

Así que la paleta se define dos veces: una para superficies claras, otra para oscuras, con las variantes oscuras desplazadas hacia el centro del rango de luminancia en lugar de simplemente invertidas. La regla es la misma en los dos casos: el subrayado tiene que distinguirse de la página y no puede competir con el texto por la atención.

## Por qué no dejar que el lector elija cualquier color

Porque un selector de color libre garantiza que alguien elegirá un subrayado invisible en su dispositivo y no entenderá por qué. Una paleta fija, comprobada contra escala de grises, modo oscuro y luz del día, es una función más pequeña y mejor.

La paleta no es cuestión de gusto. Es el conjunto de colores que siguen funcionando cuando la pantalla deja de colaborar, que en tinta electrónica es siempre.

## Por qué el color se guarda como nombre y no como valor

Una anotación en el formato de archivo lleva un color, y la implementación más simple guarda lo que el lector eligió —un triple de rojo, verde y azul— y lo dibuja tal cual.

Eso se rompe en el momento en que cambia la paleta, que cambiará, porque una paleta es una decisión de diseño y las decisiones de diseño se revisan. Todo subrayado hecho con la paleta anterior queda huérfano: un color que ya no existe en la interfaz, que no se puede volver a seleccionar y que no tendrá variante para modo oscuro.

Así que el valor guardado es una ranura, no un color: «el segundo color de subrayado». La ranura se asigna a un valor claro y a un valor oscuro en el momento de dibujar. Reajustar la paleta actualiza todos los subrayados existentes en todos los libros, incluidos los hechos años atrás, porque nada en el archivo registraba el RGB antiguo.

El coste es que exportar anotaciones a otra aplicación pierde el color exacto: el nombre de la ranura solo tiene sentido aquí. Es un intercambio justo por una paleta que se puede arreglar a posteriori.

## La barra de anotaciones

Los subrayados solo son útiles si se pueden volver a encontrar. Una página de marcas sin índice es decoración.

La lista de anotaciones está ordenada por posición, no por fecha, porque la pregunta que un lector hace es «qué marqué en este capítulo», no «qué marqué el martes pasado». Muestra el texto subrayado y la línea de alrededor, para que una marca que se ha desplazado —porque el libro se recomponía, o porque el subrayado se hizo en un motor de representación distinto— se pueda reconocer aunque su posición sea aproximada.

La siguiente nota es sobre los gestos: por qué una zona táctil que funciona bien en una tableta falla en un teléfono sujeto con una mano.
