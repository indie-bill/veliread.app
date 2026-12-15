---
title: "Why automatic hyphenation is off until you ask for it"
summary: "Justified text in a narrow column needs hyphenation to avoid rivers. Automatic hyphenation needs a language it can trust, and a document does not always have one. The default is ragged right, and here is the reasoning."
date: "2026-10-14"
order: 5
readingMinutes: 7
language: "es"
---

Abre un artículo en PDF recompuesto a una columna en el teléfono y mira el borde derecho. Si el texto está justificado y la partición de palabras está apagada, verás el síntoma clásico: varias líneas seguidas con huecos enormes entre palabras, formando ríos diagonales pálidos por el párrafo. Parece un error porque lo es.

El arreglo es la partición de palabras. Activarla por defecto sería el movimiento obvio, y no lo hicimos. Esta es la razón.

## Qué necesita la partición para funcionar

Un motor de partición necesita tres cosas: un idioma, un conjunto de patrones o un diccionario para ese idioma, y una forma de decidir en qué idioma está un tramo de texto.

La tercera es la difícil. Un archivo tiene una etiqueta de idioma en los metadatos, y la etiqueta falla a menudo: los conversores emiten `en` para todo, las obras traducidas conservan el idioma de origen, y los PDF académicos suelen contener tres idiomas en un mismo documento: cuerpo en inglés, resumen en alemán, epígrafe en francés. El flujo de texto recompuesto no lleva información de idioma por párrafo, porque el PDF original rara vez la lleva tampoco.

Particiona texto en inglés con patrones alemanes y no obtienes una tasa pequeña de error. Obtienes palabras cortadas en sitios que no son fronteras silábicas, varias veces por página, de una forma inmediatamente visible para cualquier hablante del idioma e imposible de arreglar sin abrir el original.

## Cuánto cuesta equivocarse

Un texto alineado a la izquierda con algunas líneas flojas es una imperfección estética. Un documento en el que cada cuarta línea corta una palabra mal es un defecto de lectura: interrumpe el ojo justo en el momento en que el ojo va más rápido.

Hay un segundo coste que solo aparece después: los guiones suaves viajan. Copia un pasaje con la partición activada de un documento recompuesto y puedes llevarte caracteres invisibles de corte a otra aplicación, donde o se dibujan como cajas o rompen la búsqueda en silencio. Es una clase de error conocida y pesada, y es del todo evitable si no insertas guiones salvo que el lector los haya pedido.

## El compromiso

La partición es un ajuste por documento, expuesto en los ajustes de texto, desactivada por defecto.

Cuando está activa, el idioma viene de los metadatos del documento si existen y de la configuración regional del sistema si no. No hay heurística de detección: adivinar el idioma de un párrafo por la frecuencia de caracteres acierta la mayoría de las veces y falla estrepitosamente en textos cortos, que es justo donde un guion mal puesto se ve peor.

Cuando está apagada, la justificación sigue funcionando; simplemente se permite que los huecos sean mayores. En una medida estrecha eso es un intercambio real, y la decisión es del lector.

## El punto más amplio

Esta es la misma decisión que la de las zonas táctiles y los subrayados, aplicada al texto: el valor por defecto tiene que ser el estado que falla con elegancia. La partición apagada produce líneas algo flojas. La partición activada con el diccionario equivocado produce palabras visiblemente rotas que el lector no puede diagnosticar ni desactivar por párrafo.

Un lector debe partir del modo de fallo que una persona puede entender. Todo lo demás es un ajuste.

## Y las escrituras que no dividen palabras

El chino, el japonés y el coreano no cortan palabras en guiones; cortan líneas entre caracteres, con reglas sobre qué caracteres no pueden empezar ni terminar una línea. Aplicar un diccionario de partición latino a texto CJK no produce nada útil y produce cierta cantidad de daño.

El ajuste, por tanto, está al tanto del idioma en lugar de ser global: se aplica a los idiomas para los que el motor tiene patrones y se ignora para el resto. Suena obvio y es fácil de equivocar, porque el idioma de un documento y el idioma de un párrafo dentro de él son preguntas distintas, y solo la primera tiene respuesta.

## El único caso en que pisamos el valor por defecto

Hay exactamente una situación en la que la partición se activa sin que se pida: un PDF recompuesto a una medida muy estrecha, en un dispositivo que declara una pantalla pequeña, con texto justificado.

En ese caso los ríos no son una cuestión estética; el interlineado colapsa en canales verticales reconocibles y el párrafo se vuelve difícil de escanear. La anulación se aplica solo a la vista recompuesta —nunca a un EPUB, donde se respeta la tipografía del propio archivo— y es visible en los ajustes, para que un lector a quien no le guste pueda ver que está activada y desactivarla.

## Por qué no detectar el idioma

Porque la detección es justo la parte que falla en silencio.

Un pie de foto de tres líneas en francés dentro de un artículo en inglés es demasiado corto para que lo clasifique cualquier modelo de frecuencia de caracteres, y una clasificación equivocada lo particiona mal. El idioma de los metadatos, cuando existe, es al menos una afirmación de quien produjo el archivo; un idioma adivinado es una afirmación nuestra, y cuando es falsa nadie puede decir por qué el texto parece roto.

La siguiente nota es sobre escuchar: por qué el texto a voz es un problema de permisos antes que un problema de voz.
