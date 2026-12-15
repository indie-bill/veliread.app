---
title: "DJVU on Android: the format that scans better than PDF"
description: "DJVU exists because scanned pages are images, not text, and PDF stores them badly. The format is smaller, faster on old phones, and supported by fewer readers than it deserves."
category: "Where to Read"
pubDate: "2026-11-17"
authorNote: "Kept DJVU support in the fork because scanned academic books still arrive in this format."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Un fichier DJVU est un livre numérisé encodé pour la façon dont les scans sont réellement faits : beaucoup de papier blanc, un peu d'encre et un fond qui se répète. Le format a été conçu chez AT&T dans les années 1990 exactement pour cela, et pour un certain type de livre il bat encore le PDF sur un téléphone par une large marge.

## Où le DJVU gagne encore

Un livre universitaire numérisé de 300 pages en PDF fait souvent 60 à 200 Mo. Le même livre en DJVU fait généralement 5 à 20 Mo, et les pages s'affichent plus vite sur un appareil ancien parce que le décodeur fait moins de travail. Sur un téléphone avec 3 Go de RAM et une puce de milieu de gamme, cette différence est celle entre un livre utilisable et un indicateur de progression qui tourne.

Le DJVU gère aussi mieux les couches de texte dans un cas précis : l'OCR appliqué à une page numérisée peut être stocké à côté de l'image, donc le livre reste consultable sans être recomposé.

## Où il perd

Presque partout ailleurs. Il n'y a pas de moyen grand public de créer un fichier DJVU — il faut `djvulibre` et un flux de numérisation. L'édition n'existe pas. La sélection de texte ne fonctionne que si une couche OCR existe, et même alors la mise en page du texte n'est pas conservée. Et le nombre d'applications Android qui l'ouvrent est faible, ce qui est le vrai problème du format.

## Quels lecteurs Android ouvrent le DJVU

Librera et son fork OmniShelf ouvrent le DJVU, avec un décodeur natif. KOReader le prend en charge dans la plupart des compilations. Moon+ Reader, non. Si le DJVU fait partie de votre bibliothèque, cette seule ligne réduit le choix à deux ou trois applications.

## Convertir le DJVU en PDF

C'est possible, et c'est un choix raisonnable si vous devez utiliser un lecteur sans prise en charge du DJVU — l'outil habituel est `ddjvu` de djvulibre :

```
ddjvu -format=pdf -quality=85 book.djvu book.pdf
```

Attendez-vous à ce que le fichier grossisse de trois à dix fois. Les pages numérisées sont désormais stockées comme des images à la compression moins efficace, ce qui est précisément le problème que le DJVU a été inventé pour résoudre.

## Quand le téléphone est le mauvais appareil pour le fichier

Un scan A4 de 300 pages n'est pas confortable sur un écran de 6 pouces, quel que soit le format. Si vous lisez du DJVU régulièrement, un appareil à encre électronique ou une tablette vous servira mieux que n'importe quelle application de téléphone — le format est bon, l'écran est la contrainte. Pour un usage occasionnel, un lecteur qui ouvre le DJVU sans convertir suffit.
