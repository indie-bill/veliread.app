---
title: "How to set up an OPDS library on your own server"
description: "OPDS is a catalogue format, not a store: a plain feed of books that any compatible reader can browse. Here is a working setup with Calibre-Web, what the reader sees, and the security details that matter."
category: "Where to Read"
pubDate: "2026-12-04"
authorNote: "Runs one on a home server and reads from it on the commute."
readingMinutes: 9
related: ["epub-mobi-azw3-which-to-keep", "choosing-an-android-ebook-reader"]
---

OPDS significa Open Publication Distribution System: un canal Atom que lista libros y los enlaces para descargarlos. Es la parte de «una librería» sin pagos, cuentas ni recomendaciones: solo un catálogo que tu lector puede hojear.

¿Por qué molestarse? Porque convierte una carpeta de archivos en una biblioteca accesible desde cualquier sitio, con portadas, autores y series, sin subir nada a una empresa.

## Qué necesitas

- Una máquina que siga encendida: un servidor doméstico, un NAS o un VPS pequeño
- Tus libros en un solo directorio
- Una aplicación servidor que hable OPDS
- Un lector que pueda añadir un catálogo OPDS (OmniShelf, KOReader, Moon+ y varios más)

## La configuración de cinco minutos con Calibre-Web

Calibre-Web es la elección más común: sirve una biblioteca de Calibre por HTTP y expone OPDS en una ruta estable.

```
# 1. un sitio para la biblioteca
mkdir -p ~/books

# 2. ejecútalo (se muestra Docker; una instalación en Python funciona igual)
docker run -d --name calibre-web \
  -p 8083:8083 \
  -e PUID=1000 -e PGID=1000 \
  -v ~/calibre-library:/config \
  -v ~/books:/books \
  --restart unless-stopped \
  technosoft2000/calibre-web
```

Abre `http://tu-servidor:8083`, termina el asistente, apunta la biblioteca a `/books`. El catálogo OPDS está en:

```
http://tu-servidor:8083/opds
```

Si quieres el catálogo sin la interfaz web, COPS es una alternativa más ligera: sirve una carpeta de Calibre como OPDS y nada más, que es exactamente lo que alguna gente quiere.

## Añadirlo a un lector

En el lector, elige «Añadir catálogo» (o «OPDS») e introduce la URL de arriba. Si el servidor está detrás de una contraseña, introduce el mismo usuario y contraseña en la entrada del catálogo. El lector mostrará una lista navegable: por autor, por serie, por más reciente.

Descargar un libro lo baja al almacenamiento del propio lector, donde sigue disponible sin conexión, que es el objetivo de un catálogo en un teléfono.

## Los detalles de seguridad que importan de verdad

**No lo expongas a internet abierto sin TLS.** Ponlo detrás de un proxy inverso con certificado (Caddy y Traefik lo hacen en pocas líneas) y exige contraseña. Un punto de acceso de biblioteca que responde sin autenticación es un servidor de archivos abierto.

**Activa la autenticación en la propia aplicación.** Calibre-Web tiene usuarios y un modo invitado; mantén el invitado desactivado.

**Prefiere una VPN o Tailscale para uso personal.** Si el servidor es solo para ti, una red superpuesta privada significa que no hay nada que exponer y ningún certificado que renovar.

**Haz copia de seguridad del directorio de la biblioteca, no del contenedor.** El contenedor es desechable; los libros y la base de datos no.

## Problemas frecuentes

**El lector muestra un catálogo vacío.** Casi siempre es una cuestión de barra final: algunos servidores exponen `/opds/` y redirigen `/opds`, y algunos lectores no siguen esa redirección. Añade la barra.

**Faltan portadas.** Calibre genera portadas a partir de los metadatos. Si añadiste los archivos a mano, ejecuta una vez la descarga de metadatos en el servidor.

**Las descargas fallan con archivos grandes.** Algunos proxies tienen un límite de tamaño. Sube el límite en el proxy, no en el lector.

## Por qué esto importa a los lectores

Un catálogo OPDS privado es lo contrario de una tienda: sin recomendaciones, sin cerrojo, sin cuenta en la máquina de otra persona. Es también la única manera de leer entre dispositivos sin entregar la biblioteca a un servicio en la nube. Los lectores que lo admiten —y hay varios buenos— hacen que una biblioteca doméstica sea de verdad portable.
