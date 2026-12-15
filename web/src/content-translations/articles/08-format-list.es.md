---
title: "Thirty-four formats is not a feature, it is a promise about failure"
summary: "A format list is usually read as a score. It is better read as a statement about which parsers will run on your file, which of them are native code, and how the app behaves when the file is malformed."
date: "2026-10-20"
order: 8
readingMinutes: 8
language: "es"
---

Toda aplicación de lectura publica una lista de formatos compatibles, y toda lista se lee igual: cuanto más larga, mejor. El número se trata como una nota de capacidad, como si abrir cuarenta formatos fuera significativamente distinto de abrir treinta.

No es una nota. Es una afirmación sobre qué analizadores van a ejecutarse con tu archivo, y cada uno de esos analizadores tiene su propio modo de fallo.

## Qué cuenta en realidad el número

Cuenta las extensiones y un lector dirá treinta y cuatro. Cuenta los motores que hay detrás y el número baja a unos dieciocho, porque varios formatos comparten analizador: el mismo motor lee MOBI, AZW, AZW3, AZW4, PDB y PRC; otro lee CBZ y CBR porque los dos son archivos comprimidos llenos de imágenes.

Las extensiones son baratas. Un solo analizador que maneja seis variantes de Kindle produce seis entradas en la lista por una pieza de ingeniería. Eso no es deshonesto —son seis formatos reales que un lector puede tener—, pero explica por qué el número crece más rápido que la capacidad.

## Las cuatro clases de documento

Detrás de la lista hay cuatro problemas genuinamente distintos, y no se comportan nada parecido:

**Documentos de maquetación fija.** PDF, XPS, DJVU, archivos de cómic. La página es la unidad. El zoom, el recorte y la calidad de representación importan; el reflow es una transformación opcional que tiene que ser reversible, porque la maquetación original es la identidad del documento.

**Documentos recomponibles.** EPUB, FB2, MOBI. No hay página hasta que el lector fabrica una. La tipografía, la partición de palabras y el seguimiento del progreso son toda la experiencia, y el CSS del propio archivo puede pelearse con los ajustes de la aplicación.

**Documentos de oficina.** DOCX, DOC, ODT, RTF. Convertidos a algo legible, no representados con fidelidad. Un DOCX con tablas complejas no se verá como en Word, y fingir lo contrario es una carga de soporte.

**Contenedores y texto plano.** ZIP, TXT, HTML, Markdown. Triviales de analizar y fáciles de equivocar de forma sutil: codificación, fin de línea y el hecho de que un ZIP puede contener un libro o puede contener algo completamente distinto.

## Por qué algunos formatos son condicionales

La compatibilidad con DOCX depende del nivel de API de Android, porque la biblioteca de conversión lo necesita. En dispositivos antiguos el formato simplemente no está en la lista de la aplicación: ni roto, ni fallando en silencio, sino no ofrecido.

Ese es el comportamiento correcto y es impopular. Un usuario con un teléfono antiguo lee «DOCX» en la ficha de la tienda, instala y descubre que el formato no está. La alternativa —ofrecerlo y fallar al abrir— es peor, pero solo un poco.

El arreglo honesto es decirlo donde aparece la lista: DOCX requiere Android 8 o superior. Es una frase en la descripción de la tienda y una línea en esta nota, y es el único sitio donde la restricción es visible.

## El código nativo cambia el riesgo

Varios analizadores son bibliotecas nativas: código C compilado por arquitectura, que lee un formato con un historial largo de muestras malformadas. Un error de analizador en Java lanza una excepción. Un error de analizador en C puede tumbar todo el proceso.

Por eso el lector abre documentos de forma defensiva: una apertura fallida produce un diálogo y un reintento, no un cuelgue que devuelve al usuario a la pantalla de inicio sin explicación. También por eso la aplicación registra que un archivo la tumbó la última vez y avisa antes de intentarlo de nuevo.

La lista de formatos, leída así, es una lista de analizadores que pueden caerse. Treinta y cuatro no es un trofeo; son treinta y cuatro oportunidades de que un archivo malformado encuentre un error.

## Para qué no debe servir la lista

No debe ser lo primero de una ficha de tienda, y no debe ser el motivo para elegir un lector en lugar de otro, porque los formatos que la mayoría de la gente lee de verdad —EPUB, PDF y un archivo de cómic— los admite cualquier lector serio.

La lista importa en los bordes: la biblioteca de FB2 que alguien heredó, el escaneo DJVU de un libro que nunca se digitalizó bien, el AZW3 comprado en 2012. Esos son los archivos que deciden si un lector es útil para una persona concreta, y son la razón de que la lista sea larga.

## Los formatos que solo funcionan si hay una biblioteca nativa

DJVU y MOBI son los ejemplos más claros. Los dos se analizan con bibliotecas C compiladas para cada arquitectura de CPU, y los dos son la razón de que el tamaño de descarga de la aplicación varíe por arquitectura en lugar de ser un único archivo universal.

Una compilación que omite esas bibliotecas no falla con elegancia en el punto de uso. Falla en el punto de instalación, o entrega una interfaz que ofrece un formato que no puede abrir. La respuesta del proyecto es entregar todos los motores en todas las compilaciones y aceptar el tamaño, porque un lector que abre «la mayoría» de los formatos es un lector cuya lista de formatos es una suposición.

Esa decisión tiene un coste fácil de enunciar: el paquete universal son unos ciento treinta megabytes, unos setenta de los cuales son bibliotecas nativas para cuatro arquitecturas de CPU. La entrega por dispositivo desde la tienda lo reduce a la arquitectura que el dispositivo tiene de verdad, y es la única razón de que el tamaño sea aceptable.

## Qué pasa cuando se retira un formato

Todo formato que se lleva cuesta mantenimiento: un analizador que mantener compilando, un conjunto de muestras malformadas contra las que probar y un camino de representación que verificar en cada publicación.

Cuando se retira un formato —porque la biblioteca no tiene mantenimiento, o porque se cae con suficientes archivos como para que entregarlo sea peor que no entregarlo—, el movimiento honesto es decirlo en las notas de publicación en lugar de dejar la extensión en la lista y dejar que falle al abrir.

Esto aún no ha pasado en este proyecto. Pasará. La lista es un pasivo tanto como un activo, y tratarla como un marcador hace que la retirada inevitable parezca una regresión en lugar de mantenimiento.

La siguiente nota es sobre el otro extremo de ese riesgo: qué hace la aplicación cuando un archivo no se abre de ninguna manera.
