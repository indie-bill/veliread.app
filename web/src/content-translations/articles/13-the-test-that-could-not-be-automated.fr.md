---
title: "The test that could not be automated"
summary: "Four stages, each needing a beat the device could not guarantee, and a permission prompt that hijacked every tap. The bookmark flow works - it is verified by hand. What failed was the attempt to make the machine say so, and the honest move was to let the gate stay smaller."
date: "2026-10-27"
order: 13
readingMinutes: 6
language: "fr"
---

Une suite de tests de fumée est une promesse : chaque exécution verte dit que ces chemins fonctionnent encore. Dès qu'une vérification échoue pour des raisons qui ne sont pas celles du produit, la promesse se casse de la pire façon — l'exécution signale un bug là où il n'y en a pas, et les gens qui lisent le rapport apprennent à s'en méfier.

Le parcours des signets a enseigné cela en quatre étapes.

## Le parcours

Ajouter un signet dans le lecteur prend quatre étapes : appuyer longuement sur un mot, déplier le panneau de sélection avec le bouton à trois points, toucher la ligne de signet, confirmer dans une boîte qui nomme la page. Chaque étape a d'abord été vérifiée à la main. Chaque étape fonctionne.

L'automatiser signifiait piloter les quatre avec des minutages fixes sur un émulateur qui venait de terminer le reste de la suite. La sélection a besoin d'un appui long qui doit tomber sur le texte ; le panneau a besoin d'un instant pour se déplier ; la boîte a besoin de son propre temps. Ratez un temps et l'appui suivant tombe sur la mauvaise chose — et l'échec ressemble exactement à un produit qui a oublié comment on ajoute un signet.

## La prise de contrôle

Il y a eu un second échec qui n'avait rien à voir avec l'application. Un appui raté antérieur avait lancé l'assistant de recherche, et il s'est mis à demander l'accès aux contacts. L'invite revenait à chaque fois qu'on la fermait, et chaque appui de la suite tant qu'elle était ouverte allait dans l'invite au lieu d'aller dans l'application. Sur un émulateur non rooté, il n'y avait pas de moyen propre de retirer le demandeur ; la boucle devait être fermée en accordant l'autorisation et en la laissant accordée.

Un environnement de test qui peut être pris par une boîte d'autorisation n'est pas un endroit pour des vérifications sensibles au temps.

## La décision

La vérification a été retirée, et la raison est écrite à côté de là où elle aurait vécu. Le parcours reste vérifié — à la main, étape par étape, avec la preuve au registre. Une porte toujours rouge est pire qu'aucune porte : les gens cessent de lire le rapport, et l'unique échec réel finit par se cacher dans le bruit.

Il y a une forme générale ici. L'automatisation vaut ce que ses échecs peuvent être réputés signifier. Quand un échec peut signifier « le produit s'est cassé » ou « l'appareil était fatigué » avec la même probabilité, la vérification appartient à la colonne manuelle jusqu'à ce que l'environnement puisse distinguer les deux.

## Ce que cela ne résout pas

Retirer une vérification n'est pas la même chose que couvrir le chemin. Le parcours des signets a maintenant moins de pression automatisée que les onze autres vérifications, et c'est un vrai trou. Il se fermera quand la suite tournera sur un appareil où un appui long est un appui long et une invite d'autorisation est un événement que la suite elle-même ouvre.

## La décision produit

La suite existe pour attraper des régressions, pas pour produire un nombre vert. Une porte honnête plus petite bat une plus grande qui ment. Chaque vérification gagne sa place en n'échouant que quand le produit le mérite.
