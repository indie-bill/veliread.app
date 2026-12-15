---
title: "A PDF on a phone does not lose resolution — it loses the page number"
summary: "Reflow makes a two-column paper readable on a six-inch screen and quietly destroys the only thing a citation depends on: the page. What we do about it, and what we refuse to do."
date: "2026-10-07"
order: 1
readingMinutes: 9
language: "fr"
---

Toute application de lecture vante le reflow. L'argument est simple et vrai : un PDF est composé pour le papier, un téléphone n'est pas du papier, donc le texte est recomposé en une seule colonne qui tient dans l'écran. Sur un article de revue en deux colonnes, la différence est spectaculaire. Sans reflow, vous pincez et faites défiler une page conçue pour du A4 ; avec, vous lisez comme vous lisez n'importe quoi d'autre.

Le coût n'est presque jamais mentionné, et il n'est pas visuel.

## Ce qu'est réellement un numéro de page

Dans un PDF, une page est un objet physique. La page 214 est un rectangle de dimensions fixes, et tout ce dont une citation a besoin — « voir p. 214, deuxième colonne » — dépend de l'existence et de la stabilité de ce rectangle. Deux personnes avec des téléphones différents, des tailles de police différentes et des marges différentes seront toujours d'accord sur ce que contient la page 214, parce que la page 214 n'est pas calculée. Elle est stockée.

Le reflow calcule des pages. Il prend le flux de texte, le mesure sur l'écran et la police actuels et produit une nouvelle séquence de pages qui n'a rien à voir avec l'originale. Sur un téléphone de 6 pouces à une taille confortable, un article de 300 pages peut en devenir 900. L'expérience de lecture s'améliore énormément. La citation perd tout sens : « p. 214 » dans la vue reflow se situe vers la page 640, ce sera un autre numéro sur l'appareil suivant, et un autre encore si le lecteur change la taille de police.

Ce n'est pas un défaut d'une application particulière. C'est ce que le reflow *est*. La question est ce qu'un lecteur doit en faire.

## La décision

Nous conservons le modèle de page d'origine comme source de vérité, même lorsque le texte est affiché en reflow.

Concrètement : le lecteur sait de quelle page d'origine vient chaque paragraphe recomposé. L'indicateur de progression, le signet et le champ « aller à la page » parlent tous en numéros de page d'origine, pas en numéros calculés. Le compteur de pages en bas d'un document en reflow affiche donc quelque chose d'un peu étrange — il ne compte pas les pages que vous tournez — mais il affiche le numéro que vous écririez dans une note de bas de page.

L'alternative est ce que font la plupart des lecteurs : afficher le numéro calculé parce que c'est ce que le lecteur voit à l'écran. C'est plus intuitif pendant dix secondes et inutile pour tous les usages qu'a un numéro de page.

## Là où cela devient inconfortable

Les demi-mesures sont pires que l'un ou l'autre des extrêmes.

Si la citation dit page 214 et que le lecteur saute à la « page 214 » du document en reflow, il atterrit au mauvais endroit. Le saut doit donc être résolu sur la pagination d'origine puis traduit vers la position reflow, ce qui signifie qu'un saut peut tomber au milieu d'un paragraphe plutôt qu'en haut d'une page, parce que le saut de page d'origine s'est produit au milieu d'une phrase que le reflow a déplacée depuis.

Nous l'acceptons. Un saut décalé d'une ligne est rattrapable ; un saut qui atterrit quarante pages plus loin ne l'est pas.

Le second cas inconfortable, ce sont les figures. Une figure dans un article en deux colonnes est ancrée à une colonne, et le reflow déplace le texte autour. Certains lecteurs réancrent les figures au paragraphe qui les cite, ce qui est généralement juste et parfois catastrophique : une planche pleine page qui apparaissait après les références se retrouve au milieu de la section 3, et le lecteur conclut que le document est corrompu.

Notre règle est conservatrice : les figures restent près de leur position d'origine sur la page, et si cela signifie qu'une figure apparaît après le texte qui la commente, tant pis. Suivre une référence « voir Fig. 4 » vers l'arrière est une compétence de lecture normale. Reconstruire un document qu'on a silencieusement réorganisé ne l'est pas.

## Ce que le reflow fait à la césure

Le reflow sur une colonne resserre la mesure, et une mesure étroite avec du texte justifié produit des rivières d'espace blanc si la césure est désactivée. La plupart des systèmes l'activent automatiquement.

Nous ne le faisons pas, par défaut. La césure automatique ne vaut que ce que vaut le dictionnaire de langue qui la sous-tend, et un article en anglais avec un résumé en allemand césurera l'allemand de travers tant que le lecteur ne s'en apercevra pas. Un texte ferré à gauche avec quelques lignes lâches est une perte esthétique mineure ; un document où une ligne sur quatre coupe un mot au mauvais endroit est un problème de lecture.

Le réglage existe, il est simplement désactivé jusqu'à ce qu'on le demande.

## Ce que nous ne ferons pas

Nous ne renuméroterons pas le document pour appeler cela une page.

Il y a une tentation, quand le reflow est bon, de présenter la pagination recomposée comme la pagination du document — de masquer entièrement l'originale, comme un traitement de texte masque la différence entre un brouillon et une épreuve. Cela simplifie l'interface et casse silencieusement le seul contrat qu'un PDF entretient avec le monde extérieur : que la page 214 est un endroit que l'on peut désigner.

Un lecteur que l'on ne peut pas citer est une visionneuse. Nous essayons de construire l'autre chose.

## Une note sur les deux moteurs

OmniShelf embarque deux moteurs PDF, et le choix n'est pas cosmétique. L'un est l'implémentation de référence utilisée par la plupart des lecteurs open source ; l'autre est plus rapide sur les graphiques vectoriels complexes, mais diffère dans sa gestion de la substitution de polices et dans ce qu'il expose du positionnement du texte.

Le reflow a besoin du second type d'information — des positions de caractères, pas seulement des glyphes —, si bien que le chemin reflow et le chemin de rendu simple ne s'accordent pas toujours sur l'endroit où finit une ligne. Quand ils ne s'accordent pas, le modèle de page d'origine l'emporte, parce que c'est de lui que dépend la citation. C'est un petit invariant, appliqué à un seul endroit, et c'est la raison pour laquelle on peut croire le numéro de page dans le coin.

La note suivante porte sur l'étagère elle-même : pourquoi un roman et un article numérisé partagent une grille, et ce que cela coûte.
