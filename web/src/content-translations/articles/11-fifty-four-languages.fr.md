---
title: "Fifty-four languages and the line count that rules them"
summary: "Adding a language to this app is not adding a directory. It is translating 724 lines and landing every one of them at the same line number as the English, because the build refuses any file that disagrees. The rule looks bureaucratic. It caught things a reviewer would have missed."
date: "2026-10-23"
order: 11
readingMinutes: 6
language: "fr"
---

Tout flux de localisation a un moment où quelqu'un demande si l'application pourrait « simplement retomber sur l'anglais » pour les langues qu'elle ne connaît pas. La nôtre ne peut pas, et la raison est un nombre de lignes.

Le script de build parcourt chaque `values-*/strings.xml` et compare sa longueur avec le maître anglais. Un fichier à 723 lignes contre 724 fait échouer le build avec une seule phrase : *values-zh-rTW/strings.xml a 723 lignes, values/strings.xml (en) en a 724.* Aucun diff, aucune indication sur la ligne. Juste le compte.

## Ce que la règle ne dit pas

La règle ne dit rien sur la qualité. Un fichier peut passer avec toutes les chaînes non traduites, de l'anglais collé, tant que les lignes correspondent. C'est précisément pourquoi le projet porte une seconde règle, non écrite : ne jamais coller de l'anglais dans un fichier de traduction. La machine peut vérifier le compte ; seul un humain peut vérifier que le télougou pour *taille de police* n'est pas silencieusement l'anglais pour *taille de police*.

Ajouter une langue signifie donc produire une traduction réelle et complète de 724 lignes — chaque nom de réglage, chaque message d'erreur, chaque description d'accessibilité — et faire tomber chaque ligne exactement à la position de sa jumelle anglaise, parce que le prochain développeur qui compare les fichiers les lit côte à côte, et une ligne qui a glissé est une ligne que personne ne maintiendra jamais.

## Le retour en arrière

Nous nous attendions à ce que la partie difficile de livrer douze langues de plus soit le mécanisme : enregistrer les codes, brancher le sélecteur, tester le changement. Cela a pris un après-midi et a fonctionné du premier coup, vérifié en mettant un appareil en bengali et en regardant les onglets changer. La partie difficile a été la traduction elle-même : douze fichiers, 8 688 lignes, dont chacune devait être une traduction et non un espace réservé.

Douze traducteurs en parallèle pourraient y arriver — un fichier chacun, vérifié contre les mêmes règles —, et l'échec intéressant n'a pas été une mauvaise traduction. Ce sont les espaces réservés de format. Une chaîne comme *« Page %1$s sur %2$s »* traduite avec les arguments inversés, ou avec l'un d'eux perdu, produit du charabia ou casse une chaîne formatée. Nous avons validé les séquences `%` de chaque ligne contre l'anglais avant tout commit. Tous les fichiers sont revenus propres, ce qui est soit le signe que les instructions étaient bonnes, soit celui que la validation était trop faible. Le build est le juge final, et le build est passé.

## Ce que cela ne résout pas

La règle du nombre de lignes ne peut pas juger le ton. L'allemand utilise le *Sie* formel ; le portugais d'ici est brésilien, *tela* et non *ecrã* ; un service de traduction automatique produira les deux allègrement et appellera cela une couverture. La règle garantit la structure, pas la voix. Quiconque ajoute une langue à ce code hérite des deux obligations : le compte, que le build vérifie, et la voix, que rien ne vérifie sinon un lecteur de la langue.

## La décision produit

Une application de lecture parle une langue ou ne la parle pas. Un repli honnête sur l'anglais est une décision produit ; une page de réglages à moitié traduite est un défaut. La règle du nombre de lignes existe pour rendre la différence visible — un fichier qui ne correspond pas est un fichier qui n'est pas terminé, et le build le dit au nom de chaque utilisateur qui aurait rencontré la moitié inachevée.
