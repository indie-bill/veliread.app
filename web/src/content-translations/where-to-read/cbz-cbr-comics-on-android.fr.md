---
title: "CBZ and CBR on Android: what the format is and which readers open it"
description: "A CBZ is a ZIP file of images with a misleading name. That explains both why comic readers on phones look strange and why some apps refuse to open a file that is, technically, a valid archive."
category: "Where to Read"
pubDate: "2026-11-13"
authorNote: "Added comic archive support so that image-only CBZ files open without converting them first."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Les archives de bande dessinée sont le format le plus mal compris sur Android. Un CBZ est une archive ZIP d'images, éventuellement avec un `ComicInfo.xml` décrivant la série, obtenue en renommant un `.zip` en `.cbz`. Un CBR est la même chose dans une archive RAR. Pas de DRM, pas d'index, pas de table des matières — juste des pages, en ordre alphabétique.

Cette simplicité est pourquoi les archives de bande dessinée sont portables et pourquoi les lecteurs ne sont pas d'accord à leur sujet.

## Pourquoi certaines applications refusent une archive valide

Trois raisons, toutes courantes :

**Le filtre d'extension.** Une application qui ne reconnaît que `epub`, `pdf` et `txt` n'affichera pas le fichier du tout, même si elle pourrait l'ouvrir comme une archive ZIP d'images.

**L'ordre des pages.** Les archives sont lues en ordre de tri naturel, donc `page10.png` se classe avant `page2.png` dans un tri numérique naïf. Les bons lecteurs trient naturellement ; les mauvais affichent les pages dans un ordre qui semble aléatoire.

**La mémoire.** Une bande dessinée de 200 pages à 2 000 pixels de large n'est pas un document ; c'est un album photo. Les lecteurs qui décodent chaque page en mémoire n'en ont plus assez. Ceux qui décodent une page à la fois, si.

## Ce qu'il faut vérifier avant de s'engager sur un lecteur

Ouvrez une bande dessinée d'au moins 20 pages et vérifiez quatre choses :

1. Apparaît-elle dans la liste des fichiers sans renommer l'extension ?
2. Les pages sont-elles dans le bon ordre ?
3. Le changement de page en avant et en arrière reste-t-il instantané après la dixième page ?
4. Retient-elle la page où vous vous êtes arrêté, par fichier ?

Le quatrième point est là où la plupart des lecteurs échouent en silence. Une bande dessinée se lit en de nombreuses sessions courtes ; si le lecteur commence toujours à la page un, vous cesserez de l'utiliser.

## Faut-il plutôt convertir ?

Convertir un CBZ en PDF ne résout rien sur un téléphone — vous échangez un format bien compris contre un plus lourd. Convertir en EPUB est pire : la bande dessinée n'est pas du texte, et le conteneur EPUB à mise en page fixe ajoute une spécification sans ajouter de fonction.

La seule conversion qui vaut la peine est de renommer un `.cbr` en `.cbz` quand l'archive est en réalité un ZIP mal étiqueté par un vieil outil. Vérifiez avec n'importe quel visualiseur d'archives : si elle s'ouvre comme un ZIP normal, renommez-la.

## Quels lecteurs Android gèrent la bande dessinée

Moon+ Reader, KOReader, Librera et OmniShelf ouvrent CBZ et CBR. Les différences portent sur l'ordre des pages, la vitesse de changement avec de grandes images, et le fait que le lecteur retienne votre place par fichier. Sur un téléphone, l'écran est assez petit pour qu'un lecteur qui ajuste la page à la largeur et vous laisse appuyer deux fois pour zoomer soit généralement plus confortable qu'un lecteur à la navigation élaborée case par case.

Si votre bibliothèque est faite de bandes dessinées *et* de livres, choisissez le lecteur qui fait bien les deux plutôt que d'en installer deux — changer d'application pour un format est une friction que vous payez à chaque session.
