---
title: "Listening with the screen off is a policy problem before it is a voice problem"
summary: "Text-to-speech on Android 14 stopped being a matter of calling a synthesiser. It became a foreground-service declaration, a required demonstration video, and a decision about what happens when the user locks the phone."
date: "2026-10-15"
order: 6
readingMinutes: 8
language: "es"
---

El texto a voz parece una función pequeña: le pasas una cadena a la voz del sistema, esperas a que termine, le pasas la siguiente. El problema interesante no es la voz. Es lo que pasa noventa segundos después, cuando el lector se guarda el teléfono en el bolsillo.

## El momento en que la pantalla se apaga

Android no mantiene vivo indefinidamente el proceso de una aplicación cuando pasa a segundo plano. Un servicio de lectura que sintetiza párrafo tras párrafo es, desde el punto de vista del sistema, una aplicación que ya no se está usando, y la detendrá, normalmente en mitad de un capítulo, sin un error que el lector pueda ver.

El arreglo es un servicio en primer plano: un componente que le dice al sistema «este trabajo es visible para el usuario y debe continuar», al precio de una notificación permanente. Para un lector ese es exactamente el intercambio correcto. Una notificación con un botón de reproducir y el título del libro es útil, no intrusiva, y es el precio de seguir leyendo en voz alta con la pantalla apagada.

## Qué cambió en Android 14

A partir de Android 14, un servicio en primer plano tiene que declarar *qué tipo* de trabajo hace, y el tipo tiene que justificarse. «Reproducción multimedia» es uno de los tipos, y leer un libro en voz alta es reproducción multimedia en el sentido que le da la plataforma: contenido audible, controlado por el usuario, que se espera que continúe mientras la aplicación no está en pantalla.

La declaración no es una casilla en el manifiesto. Es un formulario en la consola de la tienda que pregunta para qué tarea se usa el permiso y —para este tipo— exige un vídeo corto que muestre la función en uso. El razonamiento es sólido: el permiso se puede abusar, y una grabación del comportamiento real es más difícil de falsificar que un párrafo de prosa.

La consecuencia práctica es que la función tiene ahora un coste de mantenimiento más allá del código. Cada vez que cambia la declaración, hay que volver a grabar el vídeo. Ese coste se paga una vez por ciclo de publicación, lo que es aceptable; no sería aceptable si la función fuera marginal.

## Por qué la mantuvimos

Porque la alternativa no es «texto a voz sin notificación». Es texto a voz que se detiene cuando bloqueas el teléfono. Escuchar un libro es, para la mayoría de la gente, una actividad que se hace con la pantalla apagada: en la cama, de paseo, al volante. Una implementación que solo funciona con la pantalla encendida es una demostración de una función, no la función.

Hay un coste de batería, y es real: la síntesis más la salida de audio mantienen la CPU despierta mientras la lectura continúa. La mitigación es la misma que la de la plataforma: la notificación se puede descartar, el botón de parar está en ella y el servicio termina cuando el libro termina o cuando el lector lo detiene.

## Las partes de las que nadie te avisa

Tres detalles costaron más tiempo que la síntesis en sí.

El primero es el icono de la notificación. Un icono pequeño de notificación se trata como máscara alfa: el sistema ignora su color y usa solo su forma. Un icono dibujado con cuidado se convierte en una mancha gris a menos que se diseñe como silueta desde el principio. El nuestro son cuatro rectángulos apoyados en una barra, dibujados en blanco sobre transparente, y se lee correctamente a 24dp.

El segundo es el foco de audio. Una aplicación de lectura que sigue hablando cuando llega una llamada es un error; una aplicación de lectura que se pausa por el sonido de una notificación y nunca reanuda es peor. El servicio pide el foco, se pausa cuando lo pierde y reanuda cuando lo recupera, excepto durante una llamada, en la que se queda pausado hasta que el lector lo pide.

El tercero es el límite de frase. Alimentar a un sintetizador con una página entera produce un único enunciado sin forma de saltar una frase, resaltar la frase actual o reanudar desde el sitio correcto tras una pausa. El texto se divide primero en frases, se encola, y la posición en la cola es lo que mueven los botones de siguiente y anterior de la notificación. Esa cola es también lo que hace posible «reanudar donde dejé de escuchar», que es una posición distinta de «donde dejé de leer»: una distinción que la aplicación guarda por separado.

## La regla

Una función que solo funciona mientras el usuario mira la pantalla no está terminada. Si para terminarse necesita un permiso de la plataforma, el permiso es parte de la función, y también lo es el papeleo que la mantiene.

La siguiente nota es sobre el escaneo de la biblioteca: qué exige realmente «encontrar mis libros» a Android.
