---
title: "Inspection reading without a table of contents"
description: "Adler's second reading level assumes you can flip to the contents page. On a phone the contents page is a scrolling menu, and the chapter you want is often not in it at all. What survives, and what we changed."
category: "Reading Craft"
pubDate: "2026-11-03"
authorNote: "Spent two weeks timing how long it takes to reach a chapter on a phone before changing the outline panel described here."
readingMinutes: 8
related: ["marginalia-budget"]
---

La lecture d'inspection est le niveau que personne n'enseigne et que tout le monde utilise. Vous avez un livre dont vous n'êtes pas sûr de vouloir lire. Vous y passez dix minutes : page de titre, préface, table des matières, index, un paragraphe du milieu de deux chapitres. Puis vous décidez. Adler l'a appelée l'art de saisir l'essentiel avant de s'engager, et toute la méthode repose sur un fait physique : l'appareil d'un livre est disposé pour que l'œil puisse le parcourir vite.

Cet appareil est exactement ce qu'un téléphone détruit, et la destruction n'est pas uniforme.

## À quoi servait la page de sommaire

Un sommaire imprimé est un seul rectangle. Douze chapitres tiennent sur une page, et la forme de la liste — la longueur des titres, où se cassent les parties, quels chapitres ont des sous-sections — est une information que vous absorbez sans la lire. Vous voyez que le livre est chargé au début, ou qu'un chapitre fait trois fois la longueur des autres, avant d'avoir lu un mot de l'un ou l'autre.

Sur un téléphone de 6,7 pouces, le document de navigation d'un EPUB s'affiche comme une liste défilante. À une taille de texte confortable, un écran tient une dizaine de lignes. Un livre de quinze chapitres avec des sous-sections fait trente-cinq lignes. La lecture d'inspection devient donc un défilement : vous voyez les onze premières, vous balayez, vous voyez les onze suivantes, et vous avez perdu la forme.

Nous avons mesuré le coût de la façon la moins scientifique disponible : depuis une ouverture à froid d'un PDF de 320 pages jusqu'à avoir la phrase d'ouverture du chapitre cinq à l'écran, en utilisant le plan intégré. La première version de notre vue de plan prenait quatorze secondes. Après l'avoir aplatie en une seule colonne avec la profondeur préservée visuellement plutôt que structurellement, la même tâche a pris six.

Six secondes ne sont pas une victoire. C'est la différence entre une méthode que vous utilisez et une méthode que vous sautez.

## Le chapitre qui n'est pas dans la liste

C'est ici que la méthode classique et le format de fichier ne sont pas d'accord.

La lecture d'inspection d'Adler vous dit de regarder l'index et de choisir des entrées à échantillonner. Beaucoup d'EPUB n'ont pas d'index du tout — l'édition imprimée en avait un, l'édition numérique l'a abandonné parce qu'on ne pouvait pas le faire fonctionner comme une liste de liens. Beaucoup de PDF n'ont pas de plan : les livres numérisés n'en ont aucun par construction, et une grande partie de la littérature née numérique a un plan qui nomme « Chapitre 1 » à « Chapitre 12 » et rien d'autre.

Un PDF universitaire des vingt dernières années a en général un vrai plan, parce que le système de composition qui l'a produit en émet un automatiquement. Un scan d'un livre de poche de 1962 n'en a pas, et n'en aura jamais.

La lecture d'inspection sur un appareil se divise donc en deux cas qui n'ont presque rien en commun. Dans le premier, vous avez une structure de navigation et le problème est de la présenter de façon compacte. Dans le second, vous n'avez pas de structure, et la seule façon de survoler le livre est de le parcourir à l'aveugle en regardant les pages.

## Nous pensions que l'interface était le problème

La première version du panneau de plan était un vrai arbre : parties, chapitres, sous-sections, dépliables. Il était exact et lent à parcourir, parce qu'un arbre à la largeur d'un téléphone dépense la majeure partie de son espace horizontal en retrait.

Nous avons supposé que le correctif était un meilleur arbre. Le correctif était d'arrêter de dessiner un arbre et d'afficher le plan comme une liste unique en retrait, où la profondeur s'exprime par la taille de police et un filet fin, pas par de l'espace blanc à gauche. La structure est toujours là ; l'espace qu'elle occupe, non.

La seconde hypothèse que nous avons dû abandonner était que les lecteurs veulent sauter à un chapitre. Ils veulent sauter à un *moment de l'argument*, qui est souvent une section à l'intérieur d'un chapitre. Un plan au niveau du chapitre rend la lecture d'inspection impossible dans un livre dont les chapitres font quarante pages. C'est pourquoi la liste garde les entrées de sous-section visibles au lieu de les replier sous leur parent.

## Ce que le format de fichier promet vraiment

Il vaut la peine d'être précis sur ce qu'un lecteur peut attendre, parce que les deux formats dominants promettent des choses différentes et aucun ne promet un plan utilisable.

Un fichier EPUB 3 contient un document de navigation : une liste structurée de liens vers les endroits que l'éditeur a jugés navigables. Il est obligatoire dans la spécification et facultatif dans la pratique, parce que les fichiers EPUB 2 qui constituent la majeure partie du fonds du domaine public lui sont antérieurs. Quand un convertisseur en génère un à partir d'un balisage ancien, le résultat est souvent une liste de tous les titres du fichier, y compris « Chapitre » comme titre et le nom du chapitre comme un autre séparé, ce qui produit un plan avec deux fois plus d'entrées que de chapitres et aucun moyen de savoir laquelle est laquelle.

Un PDF contient un dictionnaire de plan facultatif : un arbre de titres pointant vers des numéros de page. Il n'est pas obligatoire, et les livres numérisés n'en ont jamais. Quand il existe, il est presque toujours exact, parce qu'il a été écrit par le même logiciel qui a composé les pages.

La conséquence pratique est que la qualité de la lecture d'inspection sur un appareil dépend du type de fichier que vous avez téléchargé par hasard, et le fichier ne vous prévient pas avant que vous l'ouvriez. Deux éditions du même livre, téléchargées au même endroit à des jours différents, peuvent se comporter complètement différemment.

Nous avons envisagé de détecter le plan à l'import et d'étiqueter les livres qui n'en ont pas, pour que le lecteur sache ce qu'il reçoit. Nous ne l'avons pas livré, parce que l'étiquette était exacte et inutile : savoir d'avance qu'un livre n'a pas de table des matières ne change pas ce que vous en faites.

## Ce que cela ne résout pas

Trois limites honnêtes.

Cela n'aide pas avec la fiction, parce que la fiction n'a pas d'argument à inspecter. Le premier chapitre est l'extrait ; c'est à cela que sert l'extrait.

Cela ne reconstruit pas un plan manquant. Si un PDF numérisé n'a pas de signets, le lecteur peut offrir des vignettes de page et rien de plus intelligent ; produire une table des matières à partir d'un scan exige de l'OCR et une supposition, et une mauvaise supposition est pire qu'un panneau vide, parce qu'elle vous envoie à la mauvaise page avec assurance.

Et cela ne remplace pas l'index. Un vrai index de fin de livre est une carte de *concepts*, et chercher un mot n'est pas la même opération — la recherche trouve la chaîne, l'index trouve l'idée sous un intitulé choisi par l'auteur. Rien dans une application de lecture ne peut inventer cela.

## La petite décision qui en découle

Le seul changement que nous avons gardé de tout cela n'a rien de glamour : le panneau de plan s'ouvre à une largeur fixe, sur une seule colonne, avec les entrées de sous-section visibles par défaut, et il se souvient jusqu'où vous êtes descendu.

C'est toute la fonction. Ce n'est pas un repenser de la lecture d'inspection. C'est la reconnaissance que la méthode a besoin de la forme entière d'un livre visible d'un coup d'œil, et qu'une liste défilante de trente-cinq lignes ne peut pas la fournir à moins que chaque ligne ait la même largeur.

Si vous voulez l'autre moitié de cet argument — ce qui se passe quand vous commencez à marquer le texte que vous avez inspecté —, elle est dans la note suivante, sur l'annotation et la taille d'une marge.
