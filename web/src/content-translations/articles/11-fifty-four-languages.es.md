---
title: "Fifty-four languages and the line count that rules them"
summary: "Adding a language to this app is not adding a directory. It is translating 724 lines and landing every one of them at the same line number as the English, because the build refuses any file that disagrees. The rule looks bureaucratic. It caught things a reviewer would have missed."
date: "2026-10-23"
order: 11
readingMinutes: 6
language: "es"
---

Todo flujo de localización tiene un momento en que alguien pregunta si la aplicación podría «volver al inglés» para los idiomas que no conoce. La nuestra no puede, y la razón es un recuento de líneas.

El script de compilación recorre cada `values-*/strings.xml` y compara su longitud con el maestro en inglés. Un archivo con 723 líneas frente a 724 rompe la compilación con una sola frase: *values-zh-rTW/strings.xml tiene 723 líneas, values/strings.xml (en) tiene 724.* Sin diff, sin pista sobre qué línea. Solo el recuento.

## Qué no dice la regla

La regla no dice nada sobre la calidad. Un archivo puede pasar con todas las cadenas sin traducir, inglés pegado, siempre que las líneas cuadren. Esa es toda la razón por la que el proyecto lleva una segunda regla no escrita: nunca pegues inglés en un archivo de traducción. La máquina puede comprobar el recuento; solo un humano puede comprobar que el telugu para *tamaño de fuente* no es en silencio el inglés para *tamaño de fuente*.

Así que añadir un idioma significa producir una traducción real y completa de 724 líneas —cada nombre de ajuste, cada mensaje de error, cada descripción de accesibilidad— y hacer que cada línea caiga exactamente en la posición de su gemela en inglés, porque el siguiente desarrollador que compare los archivos los lee en paralelo, y una línea que se desplazó es una línea que nadie mantendrá nunca.

## La reversión

Esperábamos que la parte difícil de publicar doce idiomas más fuera el mecanismo: registrar códigos, conectar el selector, probar el cambio. Eso llevó una tarde y funcionó a la primera, verificado poniendo un dispositivo en bengalí y viendo cambiar las pestañas. La parte difícil fue la traducción en sí: doce archivos, 8.688 líneas, cada una de las cuales tenía que ser una traducción y no un marcador de posición.

Doce traductores en paralelo podrían hacerlo —un archivo cada uno, comprobado contra las mismas reglas—, y el fallo interesante no fue una traducción equivocada. Fueron los marcadores de formato. Una cadena como *«Página %1$s de %2$s»* traducida con los argumentos cambiados, o con uno perdido, dibuja basura o rompe una cadena formateada. Validamos las secuencias de `%` de cada línea contra el inglés antes de confirmar nada. Todos los archivos volvieron limpios, lo que o es señal de que las instrucciones eran buenas o de que la validación era demasiado débil. La compilación es el juez final, y la compilación pasó.

## Qué no resuelve esto

La regla del recuento de líneas no puede juzgar el tono. El alemán usa el formal *Sie*; el portugués de aquí es brasileño, *tela* y no *ecrã*; un servicio de traducción automática producirá los dos alegremente y lo llamará cobertura. La regla garantiza estructura, no voz. Quien añade un idioma a este código hereda las dos obligaciones: el recuento, que la compilación comprueba, y la voz, que nada comprueba salvo un lector del idioma.

## La decisión de producto

Una aplicación de lectura o habla un idioma o no lo habla. Un respaldo honesto al inglés es una decisión de producto; una página de ajustes a medio traducir es un defecto. La regla del recuento de líneas existe para hacer visible la diferencia: un archivo que no cuadra es un archivo que no está terminado, y la compilación lo dice en nombre de todo usuario que se habría encontrado con la mitad inacabada.
