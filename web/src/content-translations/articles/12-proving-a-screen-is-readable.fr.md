---
title: "Proving a screen is readable without looking at it"
summary: "A hierarchy dump tells you what is on the screen, never what it looks like. When the tooling cannot view a screenshot, the contrast of a label becomes a number you can measure from raw pixels - and the measurement caught a 1.8:1 failure that every earlier check had missed."
date: "2026-10-26"
order: 12
readingMinutes: 6
language: "fr"
---

Tester l'interface d'un lecteur sans une paire d'yeux, c'est résoudre, encore et encore, la question de ce qu'une capture d'écran peut et ne peut pas vous dire. Pendant longtemps la réponse ici était simple : le vidage de hiérarchie porte tout texte, tout contrôle, toute description. Ce qu'il ne porte pas, c'est la couleur.

Alors quand quelqu'un a demandé si le message de l'étagère vide reste lisible en mode nuit, la réponse honnête était « probablement ». Le thème dit fond noir, le thème de la plateforme dit texte clair, et une probabilité n'est pas une vérification.

## La mesure

L'écran fait 1080 sur 1920. Le vidage donne les limites exactes du titre. Une capture donne les pixels. Entre les deux tient un script très court : prenez la bande à l'intérieur des limites, prenez la bande d'à côté, comparez la luminance. Les pixels des glyphes du titre mesuraient 179 sur un fond de 0. Cela donne un rapport de contraste d'environ quatorze pour un. Pas « probablement lisible » : lisible, mesuré.

Le même script, pointé sur la carte de reprise de lecture dans le thème clair, a renvoyé 1,8 pour 1. L'étiquette verte était posée sur une carte translucide par-dessus une barre verte : la couleur de marque avait annulé la couleur de marque, et aucune vérification antérieure ne l'avait remarqué, parce qu'aucune vérification antérieure ne regardait la couleur. Le correctif a été d'arrêter de peindre l'étiquette en vert et de la laisser hériter la couleur de texte du thème, qui est la seule couleur que le design garantit déjà dans les deux modes.

## Le retour en arrière

On s'attendait à ce que la partie difficile du test visuel soit les yeux. La découverte réelle est qu'une petite mesure ennuyeuse attrape des échecs que les yeux auraient eu besoin de chance pour voir — une étiquette une fois et huit plus claire que son fond ressemble à une coquille, pas à un oubli. Et la mesure passe à l'échelle : une fois le script écrit, toute question future de couleur est à une exécution de distance, y compris celles que personne n'a encore posées.

## Ce que cela ne résout pas

L'échantillonnage de pixels mesure le texte par rapport à son fond. Il ne dit rien sur le fait que le texte soit les bons mots, qu'un glyphe soit un carré tofu, ou qu'une mise en page soit belle. Un écran peut passer toute mesure de contraste et rester faux. La mesure est un plancher, pas une revue.

## La décision produit

Une application de lecture est surtout du texte sur un fond. Le contraste est la seule propriété visuelle qui décide si le produit fonctionne du tout pour une large part de ses utilisateurs. Elle mérite le même traitement que toute autre affirmation du code : vérifiée, avec un nombre, ou non affirmée.
