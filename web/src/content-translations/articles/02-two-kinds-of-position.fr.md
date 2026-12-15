---
title: "One shelf, two ideas of where I stopped"
summary: "A PDF knows its pages. An EPUB does not know its pages until the screen decides. Storing both kinds of position in one library is the least visible decision in the app, and the one users notice first when it is wrong."
date: "2026-10-09"
order: 2
readingMinutes: 8
language: "fr"
---

Mettez un roman et un article numérisé sur la même étagère et vous héritez d'un problème qui n'a rien à voir avec l'un ou l'autre fichier : les deux documents ne s'accordent pas sur ce qu'est une position.

## Deux sortes de position

Une position PDF est une coordonnée. Page 214, et à l'intérieur un rectangle — en général le haut de la page, parfois un point. La coordonnée est stable parce que la page est un objet stocké aux dimensions fixes. Rouvrez le fichier sur un autre appareil et la page 214 est la même page.

Une position EPUB est un pointeur dans un flux de texte. La réponse du format est un CFI : une expression qui identifie un emplacement dans l'arbre du document de contenu, quelque chose comme un chemin qui descend dans le spine, entre dans un fichier XHTML, puis dans un nœud de texte à un décalage de caractère. C'est précis et parfaitement illisible, et il n'y est jamais question de pages, parce qu'un EPUB n'a pas de pages : le système de lecture les fabrique à partir de l'écran, de la police et de la marge du moment.

La bibliothèque stocke donc deux choses différentes dans la même colonne. Pour les PDF, un numéro de page et un petit décalage. Pour les EPUB, une chaîne CFI. Aucune n'a de sens pour l'autre.

## Le pourcentage est le mensonge

La solution évidente est de normaliser les deux en pourcentage et de l'afficher. C'est ce que font la plupart des lecteurs, et c'est faux d'une manière difficile à contester tant qu'on n'a pas vu quelqu'un s'en servir.

Soixante-deux pour cent d'un roman est un endroit réel : vous lisez jusqu'à la fin du chapitre et vous arrêtez. Soixante-deux pour cent d'un PDF, c'est de l'arithmétique. Cela ne dit rien de ce qui s'y trouve, parce que le rapport entre les pages d'un PDF et son contenu est arbitraire : la page 300 d'une anthologie de 480 pages peut être le milieu d'une nouvelle, ou une page blanche, ou une planche. « 62 % » est une barre de progression, pas une position ; il répond à « combien reste-t-il » et à rien d'autre.

Nous affichons le pourcentage dans la grille de la bibliothèque, parce que c'est la seule chose comparable d'un format à l'autre d'un coup d'œil. Nous ne l'utilisons pas pour reprendre. Reprendre utilise le modèle propre au format.

## Ce que fait vraiment la reprise

Pour un PDF : restaurer la page, restaurer le zoom et le défilement dans la page, restaurer le mode de lecture. Si le document est affiché en reflow, traduire la page d'origine vers la position reflow et non l'inverse — la page d'origine est ce qui survit à un changement de police.

Pour un EPUB : restaurer le CFI, puis le vérifier. Un CFI est fragile d'une manière précise : il pointe dans un arbre de document, et si le livre a été régénéré, ou si un convertisseur a normalisé le XHTML entre deux sessions, le même CFI peut résoudre vers un autre nœud ou ne pas résoudre du tout. La restauration se fait donc en deux temps : résoudre et, en cas d'échec, retomber au début du chapitre le plus proche et le dire discrètement plutôt que d'ouvrir à la page un.

La partie discrète compte. Un lecteur qui rouvre silencieusement un livre au début parce qu'un pointeur s'est périmé apprend à l'utilisateur que sa progression n'est pas fiable. Un lecteur qui rouvre en haut du chapitre courant a perdu quelques pages, pas une semaine de lecture.

## Là où les deux modèles se heurtent

Les annotations sont le point de collision.

Un surlignage dans un PDF est un ensemble de rectangles sur une page fixe. Il survit à tout : la page ne change jamais, donc les rectangles ne bougent jamais. Un surlignage dans un EPUB est un intervalle de texte dans un document qui peut être recomposé ; si le lecteur change la taille de police, les rectangles qui représentaient le surlignage à l'écran n'ont plus de sens, et l'intervalle doit être remesuré sur la nouvelle mise en page.

Les deux sont stockés comme un intervalle de texte plus, pour le PDF, une géométrie en cache. La géométrie en cache est traitée comme une indication de rendu, jamais comme la vérité. Quand l'indication contredit la mise en page courante — ce qui arrive dès que l'écran change —, elle est écartée et l'intervalle est remesuré. C'est plus coûteux et c'est la seule façon pour un surlignage de survivre à la rotation, à la taille de police et au reflow.

L'alternative, stocker la géométrie comme vérité, produit le bug classique : tournez le téléphone et tous les surlignages du livre se retrouvent trois lignes au-dessus du texte qu'ils marquent.

## Le test qui compte

La vérification que nous lançons avant de déclarer une build terminée n'est pas « est-ce qu'il se souvient de la page ». C'est : ouvrez un PDF, lisez jusqu'à la page 40, changez la taille de police, fermez l'application, rouvrez-la, tournez l'appareil et retombez sur le même paragraphe.

Cette séquence est ennuyeuse et elle exerce toutes les décisions ci-dessus à la fois. Quand elle passe, l'étagère semble faite d'une seule chose. Quand elle échoue, les deux formats ressemblent à deux applications qui partagent par hasard une grille — ce qui est exactement ce qu'un lecteur remarque en une minute.

La note suivante porte sur la couleur : ce qui arrive à un surlignage quand l'écran n'en a aucune.
