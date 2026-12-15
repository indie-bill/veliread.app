---
title: "A highlight that disappears on an e-ink screen"
summary: "Colour highlighters are chosen on a colour screen and read on a greyscale one. The palette has to survive a luminance conversion, or the annotation becomes a slightly darker paragraph."
date: "2026-10-12"
order: 3
readingMinutes: 8
language: "fr"
---

Les couleurs de surlignage se choisissent dans un éditeur, sur un écran lumineux, à côté de texte blanc sur une page blanche. Elles se lisent sur un téléphone en plein jour, sur un téléphone la nuit avec la luminosité à quatre pour cent et — pour un nombre significatif de lecteurs — sur un écran e-ink qui n'a aucune couleur.

Le dernier cas est celui qui décide de la palette, parce que les niveaux de gris sont impitoyables d'une manière précise : il n'échoue pas bruyamment. Un surlignage jaune à pleine saturation se convertit en un gris clair très proche du fond de la page. Il a l'air correct dans l'éditeur. Sur l'appareil il est invisible, et le lecteur conclut que le surlignage n'a pas été enregistré.

## Ce que les niveaux de gris préservent réellement

Un panneau e-ink convertit la couleur en luminance, et la conversion est à peu près perceptive : le vert contribue le plus, le bleu le moins. Deux couleurs de même *valeur* RVB peuvent donc finir en gris très différents — un bleu saturé et un jaune saturé ne sont pas à la même distance du papier une fois la couleur disparue.

La conséquence pratique pour un surligneur : le choix ne peut pas se faire sur la teinte. Il doit se faire sur l'écart de luminance entre le surlignage et la page, et cet écart doit être assez grand pour se voir d'un coup d'œil sur un écran réfléchissant mal éclairé.

Trois contraintes en découlent, et elles se contredisent :

- Le surlignage doit être visiblement plus sombre (ou plus clair, en mode sombre) que la page.
- Le texte par-dessus doit rester lisible, ce qui limite son obscurcissement.
- Le surlignage ne doit pas être si fort qu'une page qui en compte vingt devienne illisible.

## La palette que nous avons retenue

Quatre couleurs, toutes désaturées, toutes choisies pour leur valeur de gris et non pour leur teinte : un ambre sourd, un vert doux, un bleu poussiéreux et un violet-gris neutre. En couleur, elles se distinguent. En niveaux de gris, elles correspondent à quatre niveaux nettement séparés.

Le test est mécanique : convertissez la page en niveaux de gris, regardez-la à un mètre et demandez-vous si les phrases marquées se trouvent sans les chercher. Si deux des quatre se fondent dans le même gris, l'une est remplacée — même si c'est la plus jolie du lot.

Il y a une seconde règle, moins évidente : les surlignages sont dessinés *sous* le texte, jamais par-dessus. Dessiner un rectangle translucide sur les glyphes est plus joli sur une maquette et ruine l'anticrénelage sur un panneau à faible densité, parce que le texte est composé deux fois. Sous le texte, les bords des glyphes restent nets et le surlignage se comporte comme un marqueur sur papier.

## Le mode sombre est un autre problème

Inverser la page n'inverse pas le surlignage de façon sensée. Un jaune pâle qui se lit comme un surlignage sur blanc devient un bloc lumineux sur du quasi-noir, et le texte par-dessus — désormais clair — perd son contraste.

La palette est donc définie deux fois : une pour les surfaces claires, une pour les sombres, les variantes sombres étant décalées vers le milieu de la plage de luminance plutôt que simplement inversées. La règle est la même dans les deux cas : le surlignage doit se distinguer de la page et ne doit pas disputer l'attention au texte.

## Pourquoi ne pas laisser le lecteur choisir n'importe quelle couleur

Parce qu'un sélecteur de couleur libre garantit que quelqu'un choisira un surlignage invisible sur son appareil et ne comprendra pas pourquoi. Une palette fixe, vérifiée contre les niveaux de gris, le mode sombre et la lumière du jour, est une fonction plus petite et meilleure.

La palette n'est pas une affaire de goût. C'est l'ensemble des couleurs qui fonctionnent encore quand l'écran cesse de coopérer — ce qui, sur e-ink, est toujours.

## Pourquoi la couleur est stockée comme nom et non comme valeur

Une annotation dans le format de fichier porte une couleur, et l'implémentation la plus simple stocke ce que le lecteur a choisi — un triplet rouge, vert, bleu — et le redessine tel quel.

Cela casse au moment où la palette change, ce qui arrivera, parce qu'une palette est une décision de design et que les décisions de design se revoient. Tout surlignage fait sous l'ancienne palette devient orphelin : une couleur qui n'existe plus dans l'interface, qui ne peut plus être sélectionnée et qui n'aura pas de variante sombre.

La valeur stockée est donc un emplacement, pas une couleur : « la deuxième couleur de surlignage ». L'emplacement correspond à une valeur claire et à une valeur sombre au moment du dessin. Réajuster la palette met à jour tous les surlignages existants de tous les livres, y compris ceux faits il y a des années, parce que rien dans le fichier n'enregistrait l'ancien RVB.

Le coût, c'est que l'export d'annotations vers une autre application perd la couleur exacte — le nom de l'emplacement n'a de sens qu'ici. C'est un échange équitable pour une palette qu'on peut corriger après coup.

## La barre d'annotations

Les surlignages ne servent à rien s'ils ne peuvent pas être retrouvés. Une page de marques sans index est une décoration.

La liste d'annotations est triée par position, pas par date, parce que la question qu'un lecteur se pose est « qu'ai-je marqué dans ce chapitre », pas « qu'ai-je marqué mardi dernier ». Elle affiche le texte surligné et la ligne alentour, afin qu'une marque qui a glissé — parce que le livre a été recomposé, ou parce que le surlignage a été fait dans un autre moteur de rendu — puisse être reconnue même quand sa position est approximative.

La note suivante porte sur les gestes : pourquoi une zone tactile qui fonctionne bien sur une tablette échoue sur un téléphone tenu d'une main.
