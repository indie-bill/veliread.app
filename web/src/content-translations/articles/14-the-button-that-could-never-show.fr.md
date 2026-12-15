---
title: "The button that could never show"
summary: "A row promising to turn off ads in exchange for a video survived the fork for months, invisible because the flag that feeds it always says no. Hidden is not gone: dead monetisation is a promise waiting to contradict itself, and removing it is part of keeping the promise."
date: "2026-10-28"
order: 14
readingMinutes: 6
language: "fr"
---

Un lecteur gratuit sans publicité fait une promesse, et un code la fait des milliers de fois : chaque ligne qui pourrait afficher une publicité, chaque crochet qui pourrait compter un clic, chaque morceau de code qui a un jour attendu un réseau. La plupart sont morts au moment du fork — protégés par un drapeau qui vaut toujours faux. Le code mort n'apparaît pas dans l'interface, donc pendant longtemps personne ne l'a regardé.

## La ligne

Le pied du lecteur portait une ligne : regardez une courte vidéo, désactivez les publicités pendant trois heures. Elle existait dans deux mises en page, avec son icône, son texte, sa méthode de liaison, son gestionnaire de clic câblé à un rappel de récompense. Rien de tout cela ne pouvait jamais apparaître, parce que la décision qui la gouverne — `isShowAdsInApp` — renvoie faux inconditionnellement dans cette compilation. La ligne était une promesse que le produit avait déjà rompue, conservée dans l'ambre.

## Le retour en arrière

L'histoire attendue est que les choses cachées restent cachées. Le risque réel est plus subtil : un changement futur du drapeau, un refactor innocent de la protection, un test qui exerce la branche — n'importe lequel de ceux-ci aurait fait apparaître la ligne, et l'apparition aurait été un bug dont personne ne se souvenait qu'il était possible. Caché n'est pas parti. C'est reporté.

Le retrait a été mécanique : deux blocs de mise en page, une liaison, deux points d'appel, deux champs. La partie intéressante est ce qui est resté. La méthode de récompense elle-même demeure comme un bouchon, parce que la politique sans publicité vit dans ce drapeau, et ce bouchon est la seule source de vérité de la politique. Retirer l'interface et garder la porte, c'est le même geste que retirer les symptômes et garder le diagnostic.

## Ce que cela ne résout pas

Il y a d'autres résidus de la même forme : des cartes promotionnelles pour d'autres applications, des chaînes qui décrivent des fonctions que la compilation n'a pas, des entrées de menu qui ne mènent nulle part. Chacune a besoin du même audit — qu'est-ce qui devrait devenir vrai pour que ceci apparaisse, et qui le remarquerait. L'audit n'a rien de glamour. C'est la différence entre une promesse implémentée et une promesse affirmée.

## La décision produit

« Sans publicité » est une affirmation produit. Dans le code, c'est une propriété de l'arbre entier, pas des écrans qui se trouvent être affichés. Un lecteur qui ne peut pas montrer de publicité, même par accident, tient mieux la promesse qu'un qui choisit simplement de ne pas le faire.
