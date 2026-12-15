---
title: "What a reader should say when the file will not open"
summary: "An inherited error dialog offered to hand the book to a different app — one sold by the upstream author. It looked helpful. It was a sales funnel wearing an error message."
date: "2026-10-21"
order: 9
readingMinutes: 7
language: "fr"
---

Chaque lecteur a une boîte de dialogue pour le fichier qu'il ne peut pas ouvrir. C'est l'écran le moins conçu de l'application et celui que les gens voient au pire moment : ils viennent d'essayer de lire quelque chose et ils ont échoué.

Le nôtre en a hérité d'une mauvaise, et il nous a fallu du temps pour comprendre pourquoi elle était mauvaise.

## Ce que faisait la boîte de dialogue

Quand un document ne s'ouvrait pas — un téléchargement corrompu, un format que le moteur ne pouvait pas analyser, un fichier qui avait déjà fait planter l'application à la tentative précédente —, l'application affichait un message et proposait deux options.

La première était de réessayer. Raisonnable.

La seconde proposait d'ouvrir le fichier dans une autre application, décrite comme un lecteur plus récent du même auteur. Si cette application n'était pas installée, la seconde option devenait un lien vers sa fiche de boutique.

Relisez : le chemin d'erreur pour un fichier que l'application ne pouvait pas ouvrir était aussi une publicité pour un produit payant du même développeur.

Personne ne l'a écrit comme une décision cynique. Cela a été ajouté, plausiblement, comme une issue de secours utile — ce fichier ne marchait pas ici, peut-être qu'il marche là. Mais l'effet est ce qui compte : un moment d'échec est devenu un moment de monétisation, dans une application dont toute la proposition est de ne pas faire cela.

## Pourquoi cela a survécu au changement de marque

Parce que ce n'était ni une bannière ni un bouton d'achat. C'était une boîte de dialogue sur l'échec, enterrée dans une classe portant le nom de cette autre application, et elle n'apparaissait que quand quelque chose n'allait pas — ce qui, pendant les tests avec des fichiers bien formés, n'arrivait jamais.

C'est la forme générale des problèmes hérités : le code qui vous gêne est le code qui s'exécute sur le chemin malheureux, parce que le chemin heureux est celui que tout le monde teste.

## Ce qu'elle fait maintenant

La boîte de dialogue signale l'échec, propose une nouvelle tentative et s'arrête.

Aucune offre tierce, aucun lien vers la boutique, aucune suggestion que le problème du lecteur serait résolu en installant autre chose. Si le fichier a fait planter l'application la dernière fois, le message le dit explicitement, parce que « ça a échoué » et « ça nous a tués la dernière fois » sont deux faits différents, et le second change ce qu'un lecteur sensé fait ensuite.

Trois détails rendent la nouvelle boîte plus utile que l'ancienne :

**Elle distingue les modes d'échec.** Un fichier qui a levé une exception pendant l'analyse, un fichier qui a produit zéro page et un fichier qui a fait tomber le processus sont trois problèmes différents avec trois causes probables différentes. Le message nomme lequel s'est produit.

**Elle garde la nouvelle tentative.** Certains échecs sont passagers — un fichier encore en cours d'écriture par une autre application, un volume de stockage momentanément indisponible.

**Elle ne prétend pas savoir pourquoi.** La boîte ne devine pas que le fichier est corrompu, parce qu'elle ne le sait généralement pas. Elle dit que le document n'a pas pu être ouvert, ce qui est la seule affirmation que le code peut soutenir.

## La boucle de plantage

Il existe une version pire du même chemin : un fichier qui ne se contente pas d'échouer à l'ouverture, mais qui fait tomber le processus pendant qu'il l'ouvre. Les analyseurs natifs en font une catégorie réelle, pas théorique.

Si l'application réessaie automatiquement au lancement suivant — parce que le livre était le dernier ouvert —, le résultat est un plantage à chaque démarrage, sans moyen d'entrer dans l'application pour désactiver la fonction. C'est ainsi qu'un seul fichier malformé devient une désinstallation.

La protection est un petit enregistrement écrit avant l'analyse du fichier et effacé après une ouverture réussie. Si l'enregistrement est encore là au lancement suivant, le fichier a fait planter l'application la dernière fois : le lecteur est prévenu, la réouverture automatique est sautée et le livre est marqué dans la bibliothèque pour qu'on ne le touche plus par accident.

Deux lignes d'état persistant, écrites au seul endroit où l'application ne peut pas se permettre d'être astucieuse. C'est le code le moins élégant du lecteur et la raison pour laquelle un seul fichier défectueux ne coûte pas à l'utilisateur sa bibliothèque.

## Ce que le message refuse de dire

Il ne dit pas que le fichier est corrompu, parce que l'application ne le sait pas. Un fichier qui échoue à l'analyse peut être tronqué, chiffré, protégé par mot de passe ou parfaitement valide d'une manière que l'analyseur n'implémente pas.

Il ne suggère pas qu'une autre application pourrait l'ouvrir, parce que c'est une publicité déguisée en conseil et parce que la réponse honnête est que le lecteur a déjà l'application censée s'en charger.

Il ne s'excuse pas. Un message d'erreur qui consacre sa première phrase aux sentiments consacre son unique phrase à autre chose qu'à l'échec.

## La règle derrière

Le chemin malheureux est là où les valeurs d'un produit sont visibles, parce que personne ne le regarde dans une démonstration.

Une application qui promet aucune publicité doit signifier aucune publicité dans la boîte d'erreur, aucune publicité dans l'invite de mise à jour qui n'existe pas et aucune publicité dans l'état vide qui suggère quoi lire ensuite. Chacun de ces endroits est un lieu où un modèle économique fuirait normalement, et chacun doit être vérifié délibérément plutôt que supposé.

Nous avons trouvé le nôtre en lisant les chaînes, pas en utilisant l'application. C'est la leçon inconfortable : le chemin heureux est bien testé, et les valeurs vivent partout ailleurs.
