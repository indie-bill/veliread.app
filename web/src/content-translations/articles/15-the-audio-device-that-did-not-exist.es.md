---
title: "The audio device that did not exist"
summary: "For weeks every text-to-speech test failed with the same error, and every reading of the error blamed a missing Bluetooth route. The real problem was one boot flag: the emulator had been started with audio disabled, and a device that was never there cannot disconnect."
date: "2026-10-30"
order: 15
readingMinutes: 5
language: "es"
---

El error decía *Audio Bluetooth desconectado*, en el idioma de la configuración regional que el dispositivo tuviera por casualidad. Aparecía cada vez que el texto a voz del lector intentaba reproducir, y estaba mal de una forma concreta e instructiva: nada se había desconectado, porque nada se había conectado nunca. El emulador en el que corrían las pruebas se había arrancado con el subsistema de audio apagado, y el mensaje de error era lo más parecido que la aplicación podía decir sobre un dispositivo de audio que no existía.

## El camino largo

El panel estaba verificado: selección de voz, velocidad, tono, volumen, el botón de reproducir. El motor estaba verificado: elegía la voz correcta para el idioma del sistema. Lo único que seguía fallando era la reproducción en sí, y el fallo apuntaba al Bluetooth, así que mucho tiempo se fue al camino del Bluetooth: el receptor que deja de leer cuando se desconecta un auricular, el estado de la sesión multimedia, el foco de audio. Nada de eso era el problema.

El problema era una bandera en la línea de comandos del emulador. Arrancarlo con el interruptor de audio hizo existir un dispositivo de altavoz —visible en el volcado de audio como una sola línea—, y el mismo toque que siempre fallaba llegó a un estado de reproducción: velocidad uno, sin error, y la pequeña barra de reproducir y pausar que la aplicación dibuja en la página apareció por primera vez.

## La reversión

La expectativa era que un error persistente significara un defecto persistente. La realidad es que un mensaje de error es un informe sobre el mundo tal como lo vio el programa, y un programa que corre en una máquina sin dispositivo de audio ve un mundo en el que el audio es imposible. El mensaje era verdadero sobre ese mundo e inútil sobre el real. Toda sesión de depuración pasada dentro del mundo del mensaje se pasó en el mundo equivocado.

## Qué no resuelve esto

El estado de reproducción se observó, pero el sonido no se oyó: no hay oído en este entorno de pruebas, y una máquina de estados que llega a *reproduciendo* no es lo mismo que una frase que llega a una persona. La única afirmación que queda —que suena bien— pertenece a una prueba en dispositivo. Todo lo que la máquina podía confirmar, ahora lo tiene.

## La decisión de producto

Cuando un entorno de pruebas informa del mismo fallo durante semanas, audita el entorno antes de auditar el código. La bandera de arranque costó más que cualquiera de los caminos de código a los que parecía incriminar, y el arreglo no estaba en el código.
