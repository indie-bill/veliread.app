---
title: "Shelf — qué hay en ella, y qué cambió"
description: "El estado del lector OmniShelf: pruebas cerradas en Google Play, qué está terminado, qué no, y un breve changelog de las decisiones que lo alteraron."
eyebrow: "Shelf"
---

# Qué hay en la estantería

Una app, en pruebas cerradas. Esta página es su estado honesto — qué funciona, qué todavía no, y qué
cambió recientemente. No es una lista de funciones; esa está en la ficha de la tienda.

## La app

OmniShelf para Android, versión 1.0.0, está en pruebas cerradas en Google Play. Cuando el periodo de
pruebas termine se publicará públicamente, gratis, sin publicidad ni compras. Si eres uno de los
testers, instala a través del enlace de invitación que te enviaron en lugar de buscar en la tienda —
un canal cerrado es invisible para la búsqueda hasta que se abre.

El código es público y la licencia es la AGPLv3:
[github.com/tt7247129-sys/omnishelf](https://github.com/tt7247129-sys/omnishelf).

## Lo que funciona hoy

Abrir y leer EPUB, PDF, MOBI, AZW3, FB2, DJVU, CBZ/CBR, DOCX, ODT, RTF, Markdown,
HTML y texto plano. Una única biblioteca que los mezcla. Progreso de lectura que sobrevive a un
reinicio. Subrayados, notas, marcadores, síntesis de voz con la voz del dispositivo y navegación de
catálogos OPDS. Modo nocturno, márgenes ajustables, espaciado y alineación.

## Lo que no está terminado

La sincronización en la nube no se ofrece, deliberadamente: requeriría una cuenta, y una cuenta
significaría que la app conserva algo sobre ti. El comportamiento del widget en launchers poco
comunes está sin probar. Algunas maquetaciones de derecha a izquierda aún se rompen en el modo de
dos páginas. Esto se registra aquí en lugar de descubrirlo un reseñador.

## Cambios

### Noviembre de 2026 — comienzan las pruebas cerradas

La versión 1.0.0 está en pruebas cerradas en Google Play. El lector está lo bastante completo para
leer con él: EPUB, PDF, MOBI, CBZ, TTS, subrayados, marcadores y un navegador de catálogos OPDS. No
está lo bastante completo para llamarlo terminado, y por eso existe el canal de pruebas.

### Noviembre de 2026 — se eliminó la entrada a la app de pago

Una entrada de menú heredada abría un lector de pago distinto del autor original, etiquetada con
nuestro propio nombre. Ya no está, junto con su fila de ajustes y el método detrás de ella. Ninguna
ruta en la app lleva ahora a una compra.

### Noviembre de 2026 — las carpetas dejaron de llamarse Librera

El cambio de marca no alcanzó a las rutas construidas por concatenación de cadenas: la carpeta de
sincronización, la carpeta temporal de TTS y el nombre de la hoja de estilos todavía llevaban el
nombre antiguo al sistema de archivos visible. Ahora dicen OmniShelf.
