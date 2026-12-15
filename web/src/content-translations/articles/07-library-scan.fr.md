---
title: "What 'find my books' actually requires from Android"
summary: "A reader has to index files it did not create, in folders it did not choose, across storage it does not own. The storage APIs were designed for the opposite case, and the gap between them is where the broad-file-access permission lives."
date: "2026-10-19"
order: 7
readingMinutes: 9
language: "fr"
---

Le premier écran d'un lecteur est un mensonge tant qu'il n'est pas peuplé. Avant que la bibliothèque contienne quoi que ce soit, l'application est une coquille avec un menu. Tout ce que le lecteur est venu chercher dépend d'une opération — trouver les livres déjà présents sur l'appareil — et cette opération est la chose la plus difficile à faire correctement dans l'application.

## La forme du problème

Les livres arrivent sur un téléphone par des chemins que l'application ne contrôle pas. Un fichier téléchargé depuis un navigateur atterrit dans Téléchargements. Un livre envoyé par une messagerie atterrit dans le dossier de cette application. Une carte SD transporte une bibliothèque copiée d'un ordinateur portable il y a deux ans. Un dossier synchronisé reflète ce qu'une machine de bureau a décidé d'y mettre.

Le lecteur doit énumérer tout cela, identifier quels fichiers sont des livres, extraire les couvertures et les métadonnées et garder le résultat stable d'un lancement à l'autre. Il doit le faire sans demander au lecteur de désigner chaque dossier, parce qu'un lecteur avec six cents livres dans neuf dossiers ne le fera pas.

## Ce que les API modernes offrent, et pourquoi cela ne suffit pas

Le Storage Access Framework est la réponse sanctionnée. Le lecteur demande à l'utilisateur de choisir un répertoire via un sélecteur système et reçoit une autorisation d'URI persistante pour cette arborescence.

Trois propriétés en font un mauvais choix ici :

**Les autorisations sont par arborescence, choisies une à la fois.** Neuf dossiers signifient neuf passages par un sélecteur système, et le sélecteur est un navigateur de fichiers — l'utilisateur doit naviguer jusqu'à chaque dossier à la main, ce qui est précisément le travail que la bibliothèque était censée supprimer.

**L'énumération est limitée à l'arborescence.** Une autorisation couvre un répertoire et ses descendants. Deux dossiers sans rapport n'ont pas d'ancêtre commun que l'application puisse parcourir, donc il n'y a pas de passe unique qui produise la bibliothèque. Il y a N passes, une par autorisation.

**Il n'y a pas de chemin stable.** L'application reçoit une URI de document, pas un chemin. Le code qui ouvre des fichiers par chemin — et un moteur de rendu écrit en C est ce code — ne peut pas l'utiliser sans d'abord copier le fichier dans le stockage de l'application. Copier un PDF numérisé de 300 Mo pour le lire n'est pas un contournement ; c'est un autre produit.

MediaStore est l'autre réponse sanctionnée, et elle est encore plus étroite : elle indexe des médias. Contenu audiovisuel, images et — dans les versions récentes — documents de types reconnus. Les formats qui intéressent vraiment un lecteur sont en grande partie absents. EPUB, FB2, MOBI, CBZ, DJVU et DOCX ne sont pas des types de médias au sens de la plateforme, donc une bibliothèque bâtie sur MediaStore ne trouve rien.

## Ce que l'accès large aux fichiers achète

Des chemins directs. La capacité d'énumérer, d'ouvrir et d'indexer des fichiers là où ils sont déjà, sans les copier et sans sélecteur par dossier.

C'est toute la justification, et elle mérite d'être énoncée clairement parce que l'autorisation est sérieuse : elle donne accès à tous les fichiers que l'utilisateur peut lire. La façon honnête de la détenir est d'en utiliser le moins possible et de le dire dans la déclaration :

- Le scan filtre par extension et type de contenu. Seuls les formats de livre numérique et de document sont lus.
- Les écritures vont dans le dossier de livres choisi par l'utilisateur et dans le répertoire de l'application. Rien d'autre n'est modifié.
- Aucun fichier n'est envoyé. Il n'y a pas de serveur où l'envoyer.

## Ce qui se passe sans l'autorisation

L'application fonctionne toujours, et cela compte pour la revue et pour les lecteurs qui refusent.

Les fichiers ouverts depuis une autre application — un gestionnaire de fichiers, un téléchargement de navigateur, une feuille de partage — arrivent comme autorisation d'URI et s'ouvrent normalement. La bibliothèque peut aussi être pointée vers un dossier via le sélecteur système, et ce dossier est indexé. Ce qui est perdu, c'est le scan automatique : le lecteur doit ouvrir les livres un par un, ou pointer l'application vers chaque dossier.

C'est une vraie dégradation, et c'est pourquoi l'autorisation est demandée. Ce n'est pas une dégradation qui casse l'application, et c'est la ligne qu'une autorisation doit franchir.

## La question de la maintenance

L'accès large aux fichiers est une autorisation que Google audite, et l'audit n'est pas une formalité. La déclaration doit nommer une fonction concrète, expliquer pourquoi les API plus étroites échouent et être accompagnée d'un enregistrement. Si une future version d'Android rend pratique l'énumération d'arborescences sur des répertoires sans rapport, la justification disparaît et l'autorisation doit être retirée plutôt que réargumentée.

Une autorisation défendue parce qu'elle est commode est une autorisation qui finira par être retirée, à juste titre.

La note suivante porte sur la liste de formats elle-même : pourquoi trente-quatre extensions ne sont pas une fonction.
