---
title: "What a reader should say when the file will not open"
summary: "An inherited error dialog offered to hand the book to a different app — one sold by the upstream author. It looked helpful. It was a sales funnel wearing an error message."
date: "2026-10-21"
order: 9
readingMinutes: 7
language: "es"
---

Todo lector tiene un diálogo para el archivo que no puede abrir. Es la pantalla menos diseñada de la aplicación y la que la gente ve en su peor momento: acaba de intentar leer algo y ha fallado.

El nuestro heredó uno malo, y tardamos en darnos cuenta de por qué era malo.

## Qué hacía el diálogo

Cuando un documento no se abría —una descarga corrupta, un formato que el motor no podía analizar, un archivo que ya había tumbado la aplicación en el intento anterior—, la aplicación mostraba un mensaje y ofrecía dos opciones.

La primera era reintentar. Razonable.

La segunda ofrecía abrir el archivo en otra aplicación, descrita como un lector más nuevo del mismo autor. Si esa aplicación no estaba instalada, la segunda opción se convertía en un enlace a su ficha de la tienda.

Léelo otra vez: el camino de error para un archivo que la aplicación no podía abrir era también un anuncio de un producto de pago del mismo desarrollador.

Nadie escribió eso como una decisión cínica. Se añadió, de forma plausible, como una salida de emergencia útil: este archivo no funcionó aquí, quizá funcione allí. Pero el efecto es lo que importa: un momento de fallo se convirtió en un momento de monetización, en una aplicación cuya propuesta entera es no hacer eso.

## Por qué sobrevivió al cambio de marca

Porque no era un banner ni un botón de compra. Era un diálogo sobre el fallo, enterrado en una clase con el nombre de aquella otra aplicación, y solo aparecía cuando algo iba mal, lo que durante las pruebas con archivos bien formados no pasaba nunca.

Esa es la forma general de los problemas heredados: el código que te avergüenza es el código que se ejecuta en el camino desgraciado, porque el camino feliz es el que todo el mundo prueba.

## Qué hace ahora

El diálogo informa del fallo, ofrece un reintento y se para.

Sin oferta de terceros, sin enlace a la tienda, sin sugerencia de que el problema del lector se resolvería instalando otra cosa. Si el archivo tumbó la aplicación la última vez, el mensaje lo dice explícitamente, porque «falló» y «nos mató la última vez» son hechos distintos, y el segundo cambia lo que hace después un lector sensato.

Tres detalles hacen el nuevo diálogo más útil que el anterior:

**Distingue los modos de fallo.** Un archivo que lanzó una excepción durante el análisis, un archivo que produjo cero páginas y un archivo que se llevó por delante el proceso son tres problemas distintos con tres causas probables distintas. El mensaje nombra cuál ocurrió.

**Mantiene el reintento.** Algunos fallos son pasajeros: un archivo que todavía está escribiendo otra aplicación, un volumen de almacenamiento momentáneamente no disponible.

**No finge saber por qué.** El diálogo no adivina que el archivo está corrupto, porque normalmente no lo sabe. Dice que el documento no se pudo abrir, que es la única afirmación que el código puede sostener.

## El bucle de cuelgues

Hay una versión peor del mismo camino: un archivo que no solo falla al abrirse, sino que se lleva por delante el proceso mientras lo abre. Los analizadores nativos hacen de esto una categoría real y no teórica.

Si la aplicación reintenta automáticamente en el siguiente arranque —porque el libro era el último abierto—, el resultado es un cuelgue en cada inicio, sin manera de entrar en la aplicación para desactivar la función. Así es como un único archivo malformado se convierte en una desinstalación.

La protección es un registro pequeño escrito antes de analizar el archivo y borrado cuando la apertura sale bien. Si el registro sigue ahí en el siguiente arranque, el archivo tumbó la aplicación la última vez: se avisa al lector, se salta la reapertura automática y el libro se marca en la biblioteca para que no se toque por accidente.

Dos líneas de estado persistente, escritas en el único sitio donde la aplicación no puede permitirse ser lista. Es el código menos elegante del lector y la razón de que un solo archivo malo no le cueste al usuario su biblioteca.

## Lo que el mensaje se niega a decir

No dice que el archivo esté corrupto, porque la aplicación no lo sabe. Un archivo que falla al analizarse puede estar truncado, cifrado, protegido con contraseña o perfectamente válido de una forma que el analizador no implementa.

No sugiere que otra aplicación podría abrirlo, porque eso es un anuncio disfrazado de consejo y porque la respuesta honesta es que el lector ya tiene la aplicación que se suponía que servía.

No se disculpa. Un mensaje de error que gasta su primera frase en sentimientos gasta su única frase en algo que no es el fallo.

## La regla detrás

El camino desgraciado es donde se ven los valores de un producto, porque nadie lo está mirando en una demostración.

Una aplicación que promete no tener publicidad tiene que significar ninguna publicidad en el diálogo de error, ninguna publicidad en el aviso de actualización que no existe y ninguna publicidad en el estado vacío que sugiere qué leer después. Cada uno de esos es un sitio por donde normalmente se filtraría un modelo de negocio, y cada uno tiene que comprobarse a propósito en lugar de darse por supuesto.

El nuestro lo encontramos leyendo las cadenas, no usando la aplicación. Esa es la lección incómoda: el camino feliz está bien probado, y los valores viven en todo lo demás.
