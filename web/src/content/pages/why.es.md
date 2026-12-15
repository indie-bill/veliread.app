---
title: "Por qué OmniShelf — un lector construido alrededor de una estantería"
description: "El desacuerdo de diseño detrás de OmniShelf: por qué el formato es una propiedad del archivo y no una vida lectora, por qué quitamos la publicidad y las cuentas, y lo que costó cada una de esas decisiones."
eyebrow: "Por qué OmniShelf"
---

# El desacuerdo está en dónde empieza la lectura

La mayoría de apps de lector empiezan por el archivo. Eliges un formato, luego un archivo, luego un
modo de lectura. OmniShelf empieza por el lector: retomas el libro en el que ya estabas. Todo lo
demás en la app se sigue de esa única inversión, incluidas las partes que resultan incómodas.

## El formato es una propiedad del archivo, no de la vida lectora

Una estantería que separa el PDF del EPUB es una estantería organizada por quienes la construyeron,
no por la persona que la usa. La lectura real es mixta. Una semana puede contener un artículo
escaneado, una novela comprada, un texto de dominio público sacado de un catálogo y un cómic que te
envió alguien. Eso no son cuatro actividades. Es una sola tarde.

Juntarlos es fácil de dibujar y difícil de construir. Un PDF tiene páginas fijas: la página es la
unidad, y la página 214 significa el mismo rectángulo de papel en cada dispositivo. Un EPUB no
tiene páginas en absoluto hasta que el sistema de lectura decide un tamaño de pantalla, un tamaño de
fuente y un margen, y entonces las fabrica. Una estantería que sostiene ambos tiene que almacenar
dos nociones distintas de «dónde me quedé» y presentarlas como un único indicador de progreso que
no mienta.

Elegimos mantener ambos modelos por debajo y unificar solo lo que el lector ve: la portada, el
título, la posición, la forma de volver a entrar. El coste es que algunas operaciones son
deliberadamente específicas del formato — el reflujo del texto existe para los PDF y no tiene
sentido para los EPUB — y la interfaz tiene que admitirlo en lugar de fingir lo contrario.

## Lo que quitamos es el argumento

OmniShelf no tiene publicidad, ni compras dentro de la app, ni suscripción, ni cuenta, ni analítica.
Esto se presenta normalmente como una virtud. Se entiende mejor como una restricción que estuvimos
dispuestos a aceptar.

La publicidad no es un rectángulo en la parte inferior de una pantalla. Es una reducción permanente
del área de lectura, pagada en cada página de cada libro, e introduce un incentivo que va contra el
lector: cuanto más tiempo permaneces en una pantalla, más inventario se vende, y la forma más
fiable de mantener a alguien en una pantalla es no terminar el capítulo. Un aviso de compra es peor
de otra manera — convierte una función ausente en un momento de venta.

Quitarlas también quitó una clase de fallo difícil de ver desde fuera: rutas de código que existen
solo para decidir si se muestra un anuncio, y las máquinas de estados que traen consigo. Lo que
queda es más pequeño, y es auditable. Puedes leer el código fuente completo de la aplicación y
confirmar que no se envía nada a ningún sitio.

## Lo sin conexión es el valor predeterminado, no un modo

Un lector que exige conexión para abrir un archivo que ya posees no es un lector. OmniShelf lee del
almacenamiento local, indexa carpetas locales y renderiza sin red. Los catálogos en línea (OPDS)
existen, pero son una forma de encontrar libros, no una forma de leerlos: una vez descargado un
archivo, se comporta exactamente como uno que siempre estuvo ahí.

Por eso la app pide acceso amplio a los archivos, y es la única justificación honesta para ello. Una
biblioteca tiene que encontrarse donde ya vive — en Descargas, en almacenamiento extraíble, en un
directorio que sincroniza un ordenador de escritorio — sin pedirle al lector que reautorice cada
carpeta mediante un selector del sistema en cada arranque. Si una versión futura puede encontrar
libros con un acceso más estrecho, el permiso debería eliminarse en lugar de defenderse.

## La tipografía no es decoración

La velocidad y la comprensión lectora cambian con la longitud de línea, el interlineado y la
separación silábica. Un lector que incluye una sola fuente y un solo margen pide a cada lector que
se adapte a los valores predeterminados de quien escribió la app. OmniShelf expone márgenes,
interlineado, alineación, separación silábica y elección de fuente, e incluye una familia serif como
predeterminada porque es en lo que se compone el texto largo en casi cualquier otro lugar.

Los valores predeterminados importan más que los controles. La mayoría de la gente nunca abre el
panel de ajustes, así que la primera página tiene que ser legible tal como sale: una medida que no
ocupe todo el ancho del teléfono, suficiente interlineado para que las líneas no se choquen, y la
separación silábica desactivada por defecto, porque la separación automática en un idioma que no
entiende produce un texto peor que un margen derecho desigual.

## Lo que la app no hará

No te pedirá crear una cuenta. No sincronizará tu biblioteca con un servidor nuestro, porque no
operamos ninguno. No te mostrará un feed de recomendaciones, porque un feed de recomendaciones es un
producto publicitario con una interfaz de lectura adjunta.

Tampoco fingirá que todos los formatos son igual de buenos. Un cómic renderizado como documento
refluible es un peor cómic; un PDF escaneado forzado a una sola columna es un peor papel. Donde un
formato tiene una forma nativa de leerse, esa es la predeterminada, y las alternativas se ofrecen en
lugar de imponerse.

## Para quién es esto

Alguien con una carpeta de libros que no compró en una sola tienda. Alguien que lee un artículo por
la mañana y una novela por la noche y no quiere pensar en qué aplicación abrir. Alguien que ha
notado que la experiencia de lectura se degrada un poco cada año a medida que el modelo de negocio
detrás de la app se vuelve más importante que la lectura.

Si ese eres tú, la app es gratuita y el código es público. Si no lo es, hay lectores excelentes que
te venderán una suscripción y te recomendarán libros; simplemente resuelven un problema distinto.
