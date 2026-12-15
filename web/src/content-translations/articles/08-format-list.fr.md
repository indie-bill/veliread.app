---
title: "Thirty-four formats is not a feature, it is a promise about failure"
summary: "A format list is usually read as a score. It is better read as a statement about which parsers will run on your file, which of them are native code, and how the app behaves when the file is malformed."
date: "2026-10-20"
order: 8
readingMinutes: 8
language: "fr"
---

Chaque application de lecture publie une liste de formats pris en charge, et chaque liste se lit de la même façon : plus longue, c'est mieux. Le nombre est traité comme un score de capacité, comme si ouvrir quarante formats était sensiblement différent d'en ouvrir trente.

Ce n'est pas un score. C'est une affirmation sur les analyseurs qui vont tourner sur votre fichier, et chacun de ces analyseurs a son propre mode d'échec.

## Ce que le nombre compte réellement

Comptez les extensions et un lecteur en annoncera trente-quatre. Comptez les moteurs derrière elles et le nombre tombe à dix-huit environ, parce que plusieurs formats partagent un analyseur : le même moteur lit MOBI, AZW, AZW3, AZW4, PDB et PRC ; un autre lit CBZ et CBR parce que les deux sont des archives pleines d'images.

Les extensions ne coûtent rien. Un seul analyseur qui gère six variantes Kindle produit six entrées dans la liste pour une seule pièce d'ingénierie. Ce n'est pas malhonnête — ce sont six formats réels qu'un lecteur peut posséder — mais cela explique pourquoi le nombre grandit plus vite que la capacité.

## Les quatre sortes de document

Derrière la liste, il y a quatre problèmes réellement différents, et ils ne se comportent pas du tout de la même façon :

**Documents à mise en page fixe.** PDF, XPS, DJVU, archives de bande dessinée. La page est l'unité. Le zoom, le recadrage et la qualité de rendu comptent ; le reflow est une transformation facultative qui doit être réversible, parce que la mise en page d'origine est l'identité du document.

**Documents recomposables.** EPUB, FB2, MOBI. Il n'y a pas de page tant que le lecteur n'en fabrique pas une. La typographie, la césure et le suivi de progression font toute l'expérience, et le CSS du fichier peut entrer en conflit avec les réglages de l'application.

**Documents bureautiques.** DOCX, DOC, ODT, RTF. Convertis en quelque chose de lisible, pas rendus fidèlement. Un DOCX avec des tableaux complexes ne ressemblera pas à ce qu'il était dans Word, et prétendre le contraire est une charge de support.

**Conteneurs et texte brut.** ZIP, TXT, HTML, Markdown. Faciles à analyser et faciles à se tromper subtilement — encodage, fins de ligne et le fait qu'un ZIP peut contenir un livre ou quelque chose de complètement différent.

## Pourquoi certains formats sont conditionnels

La prise en charge de DOCX dépend d'un niveau d'API Android, parce que la bibliothèque de conversion en a besoin. Sur les appareils anciens, le format est simplement absent de la liste de l'application — ni cassé, ni en échec silencieux, simplement non proposé.

C'est le comportement correct et il est impopulaire. Un utilisateur sur un téléphone ancien lit « DOCX » sur la fiche de la boutique, installe, et découvre que le format manque. L'alternative — le proposer et échouer à l'ouverture — est pire, mais à peine.

Le correctif honnête est de le dire là où la liste apparaît : DOCX nécessite Android 8 ou plus récent. C'est une phrase dans la description de la boutique et une ligne dans cette note, et c'est le seul endroit où la contrainte est visible.

## Le code natif change le risque

Plusieurs analyseurs sont des bibliothèques natives : du code C compilé par architecture, lisant un format de fichier avec un long historique d'échantillons malformés. Un bug d'analyseur en Java lève une exception. Un bug d'analyseur en C peut faire tomber tout le processus.

C'est pourquoi le lecteur ouvre les documents de façon défensive : une ouverture ratée produit une boîte de dialogue et une nouvelle tentative, pas un plantage qui renvoie l'utilisateur à l'écran d'accueil sans explication. C'est aussi pourquoi l'application enregistre qu'un fichier l'a fait planter la dernière fois et prévient avant de réessayer.

La liste de formats, lue ainsi, est une liste d'analyseurs qui peuvent planter. Trente-quatre n'est pas une fanfaronnade ; ce sont trente-quatre occasions pour un fichier malformé de trouver un bug.

## À quoi la liste ne doit pas servir

Elle ne doit pas être la première chose sur une fiche de boutique, et elle ne doit pas être la raison de choisir un lecteur plutôt qu'un autre, parce que les formats que la plupart des gens lisent vraiment — EPUB, PDF et une archive de bande dessinée — sont pris en charge par tout lecteur sérieux.

La liste compte sur les bords : la bibliothèque FB2 héritée de quelqu'un, le scan DJVU d'un livre qui n'a jamais été correctement numérisé, l'AZW3 acheté en 2012. Ce sont ces fichiers qui décident si un lecteur est utile à une personne donnée, et c'est pour eux que la liste est longue.

## Les formats qui ne fonctionnent que si une bibliothèque native est présente

DJVU et MOBI en sont les exemples les plus clairs. Les deux sont analysés par des bibliothèques C compilées pour chaque architecture de processeur, et les deux sont la raison pour laquelle la taille de téléchargement de l'application varie selon l'architecture au lieu d'être un fichier universel unique.

Une compilation qui omet ces bibliothèques n'échoue pas avec grâce au moment de l'usage. Elle échoue au moment de l'installation, ou elle livre une interface qui propose un format qu'elle ne peut pas ouvrir. La réponse du projet est de livrer tous les moteurs dans toutes les compilations et d'accepter la taille, parce qu'un lecteur qui ouvre « la plupart » des formats est un lecteur dont la liste de formats est une estimation.

Cette décision a un coût facile à énoncer : le paquet universel fait environ cent trente mégaoctets, dont environ soixante-dix sont des bibliothèques natives pour quatre architectures. La livraison par appareil via la boutique le réduit à l'architecture que l'appareil possède réellement, et c'est la seule raison pour laquelle la taille est acceptable.

## Ce qui se passe quand un format est retiré

Chaque format porté coûte de la maintenance : un analyseur à maintenir compilable, un jeu d'échantillons malformés pour tester, et un chemin de rendu à vérifier à chaque publication.

Quand un format est retiré — parce que la bibliothèque n'est plus maintenue, ou parce qu'il plante sur assez de fichiers pour que le livrer soit pire que ne pas le livrer —, le geste honnête est de le dire dans les notes de version plutôt que de laisser l'extension dans la liste et de la laisser échouer à l'ouverture.

Ce n'est pas encore arrivé dans ce projet. Cela arrivera. La liste est un passif autant qu'un actif, et la traiter comme un tableau de scores fait percevoir le retrait final comme une régression au lieu d'une maintenance.

La note suivante porte sur l'autre bout de ce risque : ce que fait l'application quand un fichier ne s'ouvre pas du tout.
