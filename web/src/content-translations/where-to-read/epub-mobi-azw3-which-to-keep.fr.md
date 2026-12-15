---
title: "EPUB vs MOBI vs AZW3: which one should you keep"
description: "Three formats, one is a container of web pages, one is a 1990s Palm document, one is Amazon's version of the first. What each stores, who can open it, and when converting is worth the trouble."
category: "Where to Read"
pubDate: "2026-11-24"
authorNote: "Opens all three daily and has opinions about which one survives a decade."
readingMinutes: 7
related: ["kindle-books-on-android", "choosing-an-android-ebook-reader"]
---

Si vous reconstruisez une bibliothèque et ne pouvez garder qu'un format, gardez **EPUB**. Tout ce qui suit explique pourquoi, et ce que vous perdez.

## Ce qu'est réellement chaque format

**EPUB** est une archive ZIP de XHTML, CSS et images avec un manifeste. Le texte se recompose : le même fichier est correct sur un téléphone, une tablette et une liseuse. Il prend en charge les polices embarquées, le SVG, les notes de bas de page et — en EPUB 3 — l'audio et les mathématiques. C'est un standard ouvert maintenu par le W3C, et c'est pourquoi aucune entreprise seule ne peut en retirer la prise en charge.

**MOBI** est un format de l'ère Palm, adopté par Mobipocket puis par Amazon. C'est un binaire unique contenant du HTML, avec un contrôle de style minimal et des limites connues sur les images et les tableaux. Amazon l'a abandonné pour les nouveaux achats il y a des années.

**AZW3** est le successeur d'Amazon pour MOBI : essentiellement Mobipocket avec un meilleur support CSS et des polices embarquées. C'est un meilleur MOBI, pas un standard portable. Hors de l'écosystème d'Amazon, la prise en charge dépend de lecteurs qui le rétro-ingénierie — beaucoup y arrivent assez bien pour que les fichiers AZW3 non protégés s'ouvrent sans problème dans des applications tierces.

## La comparaison pratique

| | EPUB | MOBI | AZW3 |
|---|---|---|---|
| Se recompose sur tout écran | oui | oui, approximativement | oui |
| Polices embarquées | oui | limitées | oui |
| Tableaux et mise en page complexe | bon | médiocre | meilleur |
| Notes et infobulles | oui | malcommode | oui |
| Standard ouvert | oui | non | non |
| Prise en charge sur Android | universelle | large | large |
| Risque de perdre la prise en charge | le plus faible | le plus élevé | moyen |

## Ce que « convertir » coûte vraiment

Convertir entre formats de texte recomposables est généralement assez sans perte pour que personne ne le remarque. Convertir MOBI en EPUB avec Calibre conserve les chapitres, les notes et les images ; les principales pertes sont les choix de style exacts et parfois la table des matières. Convertir dans l'autre sens est là où la qualité chute : les fonctions EPUB que MOBI ne peut pas exprimer sont supprimées en silence.

Les livres à mise en page fixe — BD, livres de cuisine, livres pour enfants dont le texte est une image — sont une autre affaire. Les convertir signifie généralement rasteriser des pages, ce qui explique pourquoi les formats de BD existent séparément (voir le guide CBZ).

## Quand convertir, et quand ne pas le faire

**Convertissez** si vous avez une pile de fichiers MOBI et voulez une bibliothèque dans un seul format, ou si votre lecteur préféré gère mieux l'EPUB.

**Ne convertissez pas** si le livre est à mise en page fixe, s'il s'agit d'un scan (gardez le PDF ou le DJVU), ou si le fichier s'ouvre déjà correctement — la conversion est un risque pris pour rien.

**Ne convertissez jamais** un achat protégé par DRM avec un outil tiers : la conversion exige de casser le verrou, ce qui est une question juridique distincte de la prise en charge des formats.

## Le test des dix ans

Demandez-vous quel fichier s'ouvrira encore en 2036. L'EPUB, comme standard du W3C avec des dizaines d'implémentations indépendantes, est le pari le plus sûr. Un fichier MOBI dépend de la tolérance continue d'une seule entreprise envers un vieux format — et Amazon a déjà arrêté de les vendre.

Si vous choisissez quoi archiver, choisissez l'EPUB. Gardez l'original en sauvegarde, et gardez installé un lecteur conçu autour de fichiers ouverts plutôt qu'autour d'une boutique.
