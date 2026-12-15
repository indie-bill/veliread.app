---
title: "What 'find my books' actually requires from Android"
summary: "A reader has to index files it did not create, in folders it did not choose, across storage it does not own. The storage APIs were designed for the opposite case, and the gap between them is where the broad-file-access permission lives."
date: "2026-10-19"
order: 7
readingMinutes: 9
language: "es"
---

La primera pantalla de un lector es una mentira hasta que está poblada. Antes de que la biblioteca tenga algo, la aplicación es un caparazón con un menú. Todo lo que el lector vino a buscar depende de una operación —encontrar los libros que ya están en el dispositivo—, y esa operación es lo más difícil de hacer bien en la aplicación.

## La forma del problema

Los libros llegan a un teléfono por caminos que la aplicación no controla. Un archivo descargado de un navegador cae en Descargas. Un libro enviado por una aplicación de mensajería cae en la carpeta de esa aplicación. Una tarjeta SD lleva una biblioteca copiada de un portátil hace dos años. Una carpeta sincronizada refleja lo que una máquina de sobremesa decidió meter en ella.

El lector tiene que enumerar todo eso, identificar qué archivos son libros, extraer portadas y metadatos y mantener el resultado estable entre ejecuciones. Tiene que hacerlo sin pedirle al lector que señale cada carpeta, porque un lector con seiscientos libros en nueve carpetas no lo va a hacer.

## Qué ofrecen las API modernas, y por qué no basta

El Storage Access Framework es la respuesta sancionada. El lector le pide al usuario que elija un directorio mediante un selector del sistema y recibe una concesión de URI persistente para ese árbol.

Tres propiedades lo hacen un mal encaje aquí:

**Las concesiones son por árbol, elegidas de una en una.** Nueve carpetas significan nueve pasadas por el selector del sistema, y el selector es un navegador de archivos: el usuario tiene que navegar a cada carpeta a mano, que es justo el trabajo que la biblioteca debía eliminar.

**La enumeración está limitada al árbol.** Una concesión cubre un directorio y sus descendientes. Dos carpetas sin relación no tienen ancestro común que la aplicación pueda recorrer, así que no hay una pasada única que produzca la biblioteca. Hay N pasadas, una por concesión.

**No existe una ruta estable.** La aplicación recibe un URI de documento, no una ruta. El código que abre archivos por ruta —y un motor de representación escrito en C es ese código— no puede usarlo sin copiar antes el archivo al almacenamiento de la aplicación. Copiar un PDF escaneado de 300 MB para leerlo no es un apaño; es otro producto.

MediaStore es la otra respuesta sancionada, y es aún más estrecha: indexa medios. Contenido audiovisual, imágenes y —en versiones recientes— documentos de tipos reconocidos. Los formatos que de verdad le importan a un lector están en buena medida ausentes. EPUB, FB2, MOBI, CBZ, DJVU y DOCX no son tipos de medios en el sentido de la plataforma, así que una biblioteca construida sobre MediaStore no encuentra nada.

## Qué compra el acceso amplio a archivos

Rutas directas. La capacidad de enumerar, abrir e indexar archivos donde ya están, sin copiarlos y sin un selector por carpeta.

Esa es toda la justificación, y merece decirse sin rodeos porque el permiso es serio: da acceso a todos los archivos que el usuario puede leer. La forma honesta de tenerlo es usarlo lo menos posible y decirlo en la declaración:

- El escaneo filtra por extensión y tipo de contenido. Solo se leen formatos de libro electrónico y de documento.
- Las escrituras van a la carpeta de libros que el usuario elige y al directorio de la propia aplicación. No se modifica nada más.
- No se sube ningún archivo. No hay servidor al que subirlo.

## Qué pasa sin el permiso

La aplicación sigue funcionando, y eso importa para la revisión y para los lectores que lo rechazan.

Los archivos abiertos desde otra aplicación —un gestor de archivos, una descarga del navegador, una hoja de compartir— llegan como concesión de URI y se abren con normalidad. La biblioteca también se puede apuntar a una carpeta por el selector del sistema, y esa carpeta se indexa. Lo que se pierde es el escaneo automático: el lector tiene que abrir los libros de uno en uno, o apuntar la aplicación a cada carpeta.

Es una degradación real, y es por eso que se pide el permiso. No es una degradación que rompa la aplicación, y esa es la línea que un permiso tiene que pasar.

## La cuestión del mantenimiento

El acceso amplio a archivos es un permiso que Google audita, y la auditoría no es una formalidad. La declaración tiene que nombrar una función concreta, explicar por qué fallan las API más estrechas e ir acompañada de una grabación. Si una versión futura de Android hace práctica la enumeración de árboles por directorios sin relación, la justificación desaparece y el permiso debe retirarse en lugar de volver a argumentarse.

Un permiso defendido porque es cómodo es un permiso que acabará retirándose, y con razón.

La siguiente nota es sobre la propia lista de formatos: por qué treinta y cuatro extensiones no son una función.
