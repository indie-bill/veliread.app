---
title: "The left-edge tap zone that a one-handed reader cannot reach"
summary: "Page-turn zones are designed on a tablet and used on a phone. At 360dp wide, a 20% edge strip is eleven millimetres of glass under the base of your thumb — which is why the default changed."
date: "2026-10-13"
order: 4
readingMinutes: 7
language: "es"
---

Las zonas táctiles parecen la función más simple de un lector: la franja izquierda retrocede, la derecha avanza, el centro abre el menú. Luego lo usas en un teléfono, con una mano, en un autobús, y descubres que la geometría se diseñó para un dispositivo que nadie sujeta así.

## La aritmética

Un teléfono típico declara una anchura de unos 360 a 412 píxeles independientes de la densidad. Quedémonos con 360. Una zona de borde del 20 % son 72dp. Con la densidad estándar eso son unos 11 milímetros de cristal, más o menos la anchura de un pulgar medido desde el marco hacia dentro.

Ahora sujeta el teléfono con la mano derecha. La base del pulgar descansa cerca de la esquina inferior derecha, y el pulgar barre un arco cuyo centro es esa esquina. La esquina superior izquierda es el punto más lejano de ese arco: es el único sitio de la pantalla al que no llegas sin cambiar el agarre.

Pon ahí la zona de «página anterior» y pasan dos cosas. Los lectores dejan de usarla y pasan a deslizar, o cambian el agarre en cada vuelta hacia atrás, que es justo el movimiento que la zona debía ahorrar.

## Por qué existen las zonas

Porque el deslizamiento tiene su propio modo de fallo. Un deslizamiento horizontal sobre una página de texto compite con la selección de texto, con el desplazamiento horizontal en un PDF ampliado y con el gesto de volver del propio sistema en el borde de la pantalla. Un toque es inequívoco: o dio en una zona o no.

Así que las zonas merecen quedarse. La pregunta es dónde van y qué anchura tienen.

## Qué cambiamos

La anchura de borde por defecto es ahora menor que antes, y las zonas están reflejadas en vertical en lugar de ocupar toda la altura.

El razonamiento: en un teléfono, la franja alcanzable son los dos tercios inferiores. Una zona que ocupa toda la altura pone la mayor parte de su área donde el pulgar no está y —peor— pone una parte debajo de la palma cuando el teléfono se sujeta flojo. Una zona que solo ocupa la franja inferior es más pequeña, más fácil de acertar a propósito y mucho más difícil de acertar por accidente.

La franja vertical también resuelve una queja antigua sobre la tira superior: en un teléfono con notch o cámara perforada, el borde superior es área de gestos del sistema en algunos dispositivos, y el toque nunca llega a la aplicación.

## Una vuelta accidental es peor que una perdida

Una vuelta perdida cuesta un deslizamiento. Una vuelta accidental le cuesta al lector su sitio en el párrafo y —si no se da cuenta enseguida— un minuto de relectura confusa.

Así que las zonas están sesgadas a fallar antes que a dispararse: un toque tiene que caer dentro de la franja, no cerca de su borde, y un toque que llega pocos milisegundos después de un desplazamiento se descarta en lugar de interpretarse. Esa última regla existe porque un gesto de desplazamiento que termina con el dedo levantado es, geométricamente, un toque en el punto donde el dedo dejó de moverse.

## Por qué es configurable

Porque la respuesta correcta depende de la mano, del dispositivo y de la funda. Un teléfono de 6 pulgadas con una funda fina y una tableta de 10 pulgadas con una funda con cierre no son el mismo instrumento, y el mismo porcentaje produce una franja de 11 mm en uno y de 40 mm en el otro.

El valor por defecto es una suposición que vale para la mayoría de los teléfonos. La opción existe para los lectores a quienes la suposición les viene mal, y las anchuras se exponen en porcentaje en lugar de milímetros porque la aplicación no puede saber cuál es la anchura física de la pantalla.

## La regla que produjo esto

Cualquier interacción que un lector realiza más de cien veces por libro tiene que evaluarse por la geometría de la mano, no por la del diseño. El paso de página, el brillo y el gesto de menú cumplen todos. El resto —los ajustes que se tocan una vez— se puede diseñar en un monitor de sobremesa y nadie lo notará.

## Y la otra mano

Un lector zurdo sujeta el teléfono con la mano izquierda y llega al borde izquierdo con facilidad. Todo valor por defecto que asume la mano derecha está mal para más o menos un lector de cada diez, y está mal de una forma invisible si solo pruebas con tu propia mano.

Las zonas son, por tanto, simétricas: la misma franja en los dos bordes, reflejadas en vertical. La única asimetría es cuál avanza, y eso sigue la dirección de lectura y no la mano: un libro de izquierda a derecha avanza en el borde derecho, sea el lector diestro o zurdo.

Para las escrituras de derecha a izquierda la asignación se invierte, que es el comportamiento correcto y una fuente sorprendentemente común de errores en lectores que fijan en el código que «derecha significa siguiente».

## La trampa del doble toque

Un modo de fallo más que merece la pena registrar: el doble toque.

En una vista de dos páginas o ampliada, un doble toque significa «acercar». En una vista de página única no significa nada, así que cae en lo que hace el manejador de toque simple, que es pasar página. El resultado es que un lector que toca dos veces rápido, como hace la gente cuando una interfaz parece lenta, pasa dos páginas y pierde el sitio.

El arreglo es retener la acción del toque simple durante la ventana del doble toque antes de efectuarla. Eso añade unos 250 milisegundos de latencia a cada paso de página, lo que suena inaceptable y no lo es: el paso de página está animado de todos modos, y el retraso percibido es menor que la molestia de la alternativa.

La siguiente nota es sobre el texto mismo: por qué la partición automática de palabras está desactivada hasta que la pides.
