---
title: "The shelf that insisted on being full"
summary: "A fresh install, an empty Downloads folder, and the library still showed one book. The empty state everyone designs for is unreachable when the app quietly plants a sample on the shelf — and the fix was not a better empty screen, it was removing the book nobody asked for."
date: "2026-10-22"
order: 10
readingMinutes: 6
language: "es"
---

Una aplicación de lectura debería tener una respuesta para el día en que se encuentra con una persona que no tiene ningún libro. Todo el mundo diseña esa respuesta: una ilustración, una frase, un botón. La nuestra existió en el código durante semanas antes de que pudiéramos verla. La estantería no se quedaba vacía el tiempo suficiente para dibujarla.

## La estantería de un solo libro

La prueba era sencilla. Toma una instalación nueva en un emulador limpio, dale una carpeta de Descargas sin nada dentro, abre la biblioteca y confirma que aparece el estado vacío. Nunca aparecía. La insignia de recuento decía 1. La cuadrícula mostraba una tarjeta. El título era *Alicia en el País de las Maravillas*.

Borramos el archivo. Seguía 1. Limpiamos los datos de la aplicación. Seguía 1. Borramos el directorio de perfil que la aplicación mantiene en el almacenamiento compartido, porque esta aplicación guarda sus ajustes fuera de su propio entorno aislado y así sobrevive a una desinstalación. Seguía 1, y ahora el archivo había reaparecido en el disco, byte por byte, con una marca de tiempo nueva.

El libro renacía en cada arranque.

## Qué estaba pasando realmente

El trabajador de escaneo tenía un plan B para un escaneo que no devuelve nada: descomprimía una muestra empaquetada de los propios recursos de la aplicación, la copiaba a la carpeta temporal y la indexaba. Lógica del proyecto original, heredada en bloque. Para el fork tenía un efecto visible y uno invisible.

El efecto visible es que todo usuario nuevo recibía un libro que nunca descargó. Inofensivo, diría alguien, salvo que una biblioteca es un sitio que una persona organiza, y un libro que aparece de la nada se lee como un error aunque sea intencionado.

El efecto invisible importaba más. Nuestro estado vacío estaba conectado a «la lista está vacía», y la lista no podía estar nunca vacía. Toda prueba de la pantalla vacía era una prueba de la semilla en su lugar. Llevábamos verificando una pantalla que no existía en producción.

## La reversión

Esperábamos que el estado vacío estuviera a una línea de código de estar terminado. Estaba, en cambio, a dos semanas y a una cacería de causa raíz, y el trabajo que de verdad importó fue un borrado: quitar el bloque de siembra del todo. La estantería ahora se queda vacía cuando está vacía, el estado vacío se dibuja y lleva una sola acción —*Añadir una carpeta*—, que es lo único que una persona sin libros necesita de verdad a continuación.

Hay una costumbre aquí que merece nombrarse. Cuando un estado diseñado es inalcanzable, la primera pregunta no debería ser «por qué está mal el diseño» sino «qué está manteniendo el estado abierto». Arreglamos la pantalla vacía dos veces antes de encontrar el sembrador. Ninguno de los arreglos era observable.

## Qué no resuelve esto

Una estantería vacía no es el único estado en el que un lector puede quedarse atascado. La misma clase de error —un plan B que llena un estado que el diseñador quería vacío— puede vivir en la pestaña de marcadores, en los resultados de búsqueda, en la lista de recientes. Encontramos y arreglamos la variante de la búsqueda en la misma pasada: una búsqueda sin resultados mostraba el mensaje de «no hay libros», diciéndole a una persona con una biblioteca llena que sus libros habían desaparecido. El principio es el mismo. Los estados solo son distintos hasta que miras.

## La decisión de producto

Una aplicación de lectura no necesita plantar libros para ser amable. Una estantería que dice lo que necesita —una carpeta, un toque— es más amable que una que inventa contenido. Todo plan B «útil» que añade datos que la persona no pidió merece la misma auditoría: qué estado mantiene abierto y quién pidió los datos.
