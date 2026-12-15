---
title: "Pourquoi OmniShelf — un lecteur construit autour d’une seule étagère"
description: "Le désaccord de conception derrière OmniShelf : pourquoi le format est une propriété de fichier et non une vie de lecteur, pourquoi nous avons retiré la publicité et les comptes, et ce que chacune de ces décisions a coûté."
eyebrow: "Pourquoi OmniShelf"
---

# Le désaccord porte sur l’endroit où commence la lecture

La plupart des applications de lecture partent du fichier. On choisit un format, puis un fichier, puis un mode de lecture. OmniShelf part du lecteur : vous reprenez le livre dans lequel vous étiez déjà. Tout le reste de l’application découle de cette inversion, y compris les parties qui sont peu pratiques.

## Le format est une propriété d’un fichier, pas d’une vie de lecture

Une étagère qui sépare le PDF de l’EPUB est une étagère organisée par ceux qui l’ont construite, pas par la personne qui l’utilise. La vraie lecture est mixte. Une semaine peut contenir un article scanné, un roman acheté, un texte du domaine public tiré d’un catalogue et une bande dessinée qu’on vous a envoyée. Ce ne sont pas quatre activités. C’est une soirée.

Réunir tout cela est facile à dessiner et difficile à construire. Un PDF a des pages fixes : la page est l’unité, et la page 214 désigne le même rectangle de papier sur chaque appareil. Un EPUB n’a pas de pages du tout tant que le système de lecture n’a pas décidé d’une taille d’écran, d’une taille de police et d’une marge, et n’en a pas fabriqué. Une étagère qui porte les deux doit stocker deux notions différentes de « là où je me suis arrêté » et les présenter comme un seul indicateur de progression qui ne mente pas.

Nous avons choisi de garder les deux modèles en dessous et de n’unifier que ce que le lecteur voit : la couverture, le titre, la position, le chemin de retour. Le coût, c’est que certaines opérations sont délibérément propres à un format — le reflow du texte existe pour les PDF et n’a aucun sens pour les EPUB — et que l’interface doit l’admettre plutôt que de faire semblant.

## Ce que nous avons retiré est l’argument

OmniShelf n’a ni publicité, ni achats intégrés, ni abonnement, ni compte, ni analytique. On présente habituellement cela comme une vertu. C’est mieux compris comme une contrainte que nous avons acceptée.

La publicité n’est pas un rectangle en bas de l’écran. C’est une réduction permanente de la surface de lecture, payée à chaque page de chaque livre, et elle introduit un intérêt qui va contre le lecteur : plus vous restez sur un écran, plus l’inventaire se vend, et le moyen le plus fiable de retenir quelqu’un sur un écran n’est pas de finir le chapitre. Une invitation à acheter est pire autrement — elle transforme une fonctionnalité manquante en argument de vente.

Les retirer a aussi supprimé une classe de bogues difficiles à voir de l’extérieur : les chemins de code qui n’existent que pour décider s’il faut afficher une publicité, et les machines à états qu’ils entraînent. Ce qui reste est plus petit, et il est auditable. Vous pouvez lire tout le code source de l’application et vérifier que rien n’est envoyé nulle part.

## Hors ligne est le défaut, pas un mode

Un lecteur qui exige une connexion pour ouvrir un fichier que vous possédez déjà n’est pas un lecteur. OmniShelf lit depuis le stockage local, indexe les dossiers locaux et affiche sans réseau. Les catalogues en ligne (OPDS) existent, mais ils servent à trouver des livres, pas à les lire : une fois un fichier téléchargé, il se comporte exactement comme un fichier qui a toujours été là.

C’est pourquoi l’application demande un accès large aux fichiers, et c’est la seule justification honnête de cette demande. Une bibliothèque doit être trouvée là où elle vit déjà — dans Téléchargements, sur un support amovible, dans un dossier synchronisé par un ordinateur — sans demander au lecteur de réautoriser chaque dossier via un sélecteur système à chaque lancement. Si une version future peut trouver les livres avec un accès plus étroit, la permission devra être retirée plutôt que défendue.

## La typographie n’est pas de la décoration

La vitesse de lecture et la compréhension changent avec la longueur de ligne, l’interlignage et la césure. Un lecteur qui livre une police et une marge demande à chaque lecteur de s’adapter aux choix par défaut de celui qui a écrit l’application. OmniShelf expose les marges, l’interlignage, l’alignement, la césure et le choix de police, et livre une famille sérif par défaut parce que c’est ainsi que le texte long est composé presque partout ailleurs.

Les réglages par défaut comptent plus que les contrôles. La plupart des gens n’ouvrent jamais le panneau de réglages, donc la première page doit être lisible telle qu’elle est livrée : une justification qui n’occupe pas toute la largeur d’un téléphone, assez d’interlignage pour que les lignes ne se heurtent pas, et la césure désactivée par défaut parce qu’une césure automatique dans une langue qu’elle ne comprend pas produit un texte pire qu’un fer à droite.

## Ce que l’application ne fera pas

Elle ne vous demandera pas de créer un compte. Elle ne synchronisera pas votre bibliothèque vers un serveur que nous exploitons, parce que nous n’en exploitons aucun. Elle ne vous montrera pas de fil de recommandations, parce qu’un fil de recommandations est un produit publicitaire avec une interface de lecture attachée.

Elle ne prétendra pas non plus que tous les formats se valent. Une bande dessinée rendue comme un document reflowable est une moins bonne bande dessinée ; un PDF scanné forcé sur une seule colonne est un moins bon article. Là où un format a une manière native d’être lu, c’est le défaut, et les alternatives sont proposées plutôt qu’imposées.

## À qui cela s’adresse

À quelqu’un qui a un dossier de livres qu’il n’a pas achetés dans un seul magasin. À quelqu’un qui lit un article le matin et un roman le soir et ne veut pas réfléchir à quelle application ouvrir. À quelqu’un qui a remarqué que l’expérience de lecture se dégrade un peu chaque année à mesure que le modèle économique derrière l’application devient plus important que la lecture.

Si c’est vous, l’application est gratuite et le code source est public. Sinon, il existe d’excellents lecteurs qui vous vendront un abonnement et vous recommanderont des livres ; ils résolvent simplement un autre problème.
