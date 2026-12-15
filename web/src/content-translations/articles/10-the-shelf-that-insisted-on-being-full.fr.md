---
title: "The shelf that insisted on being full"
summary: "A fresh install, an empty Downloads folder, and the library still showed one book. The empty state everyone designs for is unreachable when the app quietly plants a sample on the shelf — and the fix was not a better empty screen, it was removing the book nobody asked for."
date: "2026-10-22"
order: 10
readingMinutes: 6
language: "fr"
---

Une application de lecture devrait avoir une réponse pour le jour où elle rencontre une personne qui ne possède aucun livre. Tout le monde conçoit cette réponse : une illustration, une phrase, un bouton. La nôtre a existé dans le code pendant des semaines avant que nous puissions la voir. L'étagère ne restait jamais vide assez longtemps pour l'afficher.

## L'étagère à un seul livre

Le test était simple. Prenons une installation neuve sur un émulateur propre, donnons-lui un dossier Téléchargements vide, ouvrons la bibliothèque et confirmons que l'état vide apparaît. Il n'apparaissait jamais. Le badge de comptage disait 1. La grille affichait une carte. Le titre était *Les Aventures d'Alice au pays des merveilles*.

Nous avons supprimé le fichier. Toujours 1. Nous avons effacé les données de l'application. Toujours 1. Nous avons supprimé le répertoire de profil que l'application garde sur le stockage partagé, parce que cette application persiste ses réglages hors de son propre bac à sable et survit ainsi à une désinstallation. Toujours 1, et maintenant le fichier avait réapparu sur le disque, octet pour octet, avec un horodatage neuf.

Le livre renaissait à chaque lancement.

## Ce qui se passait réellement

Le travailleur de scan avait un plan B pour un scan qui ne renvoie rien : il décompressait un échantillon embarqué dans les propres ressources de l'application, le copiait dans le dossier temporaire et l'indexait. Logique d'origine, héritée en bloc. Pour le fork, cela avait un effet visible et un effet invisible.

L'effet visible, c'est que chaque nouvel utilisateur recevait un livre qu'il n'avait jamais téléchargé. Inoffensif, dira-t-on, sauf qu'une bibliothèque est un endroit qu'une personne organise, et qu'un livre qui apparaît de nulle part se lit comme un bug même quand il est intentionnel.

L'effet invisible comptait davantage. Notre état vide était branché sur « la liste est vide », et la liste ne pouvait jamais être vide. Chaque test de l'écran vide était un test de la graine à la place. Nous vérifiions un écran qui n'existait pas en production.

## Le retour en arrière

Nous nous attendions à ce que l'état vide soit à une ligne de code d'être terminé. Il était à deux semaines et à une chasse à la cause racine, et le travail qui a réellement compté a été une suppression : retirer entièrement le bloc d'amorçage. L'étagère reste maintenant vide quand elle est vide, l'état vide s'affiche, et il porte une seule action — *Ajouter un dossier* —, qui est la seule chose dont une personne sans livres a réellement besoin ensuite.

Il y a une habitude ici qui mérite d'être nommée. Quand un état conçu est inatteignable, la première question ne devrait pas être « pourquoi le design est-il faux » mais « qu'est-ce qui maintient l'état ouvert ». Nous avons corrigé l'écran vide deux fois avant de trouver l'amorceur. Aucune des corrections n'était observable.

## Ce que cela ne résout pas

Une étagère vide n'est pas le seul état dans lequel un lecteur peut rester bloqué. La même classe de bug — un plan B qui remplit un état que le concepteur voulait vide — peut vivre dans l'onglet des signets, dans les résultats de recherche, dans la liste des récents. Nous avons trouvé et corrigé la variante de la recherche dans la même passe : une recherche sans résultat affichait le message « aucun livre », disant à une personne dont la bibliothèque est pleine que ses livres avaient disparu. Le principe est le même. Les états ne sont différents que jusqu'à ce qu'on regarde.

## La décision produit

Une application de lecture n'a pas besoin de planter des livres pour être sympathique. Une étagère qui dit ce dont elle a besoin — un dossier, un appui — est plus sympathique qu'une qui invente du contenu. Tout plan B « utile » qui ajoute des données que la personne n'a pas demandées mérite le même audit : quel état maintient-il ouvert, et qui a demandé les données.
