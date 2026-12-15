---
title: "Étagère — ce qu’elle contient, et ce qui a changé"
description: "L’état du lecteur OmniShelf : test fermé sur Google Play, ce qui est terminé, ce qui ne l’est pas, et un court journal des décisions qui l’ont modifié."
eyebrow: "Étagère"
---

# Ce qu’il y a sur l’étagère

Une application, en test fermé. Cette page en donne l’état honnête — ce qui fonctionne, ce qui
ne fonctionne pas encore, et ce qui a changé récemment. Ce n’est pas une liste de fonctionnalités ;
la fiche du store s’en charge.

## L’application

OmniShelf pour Android, version 1.0.0, est en test fermé sur Google Play. À la fin de la période
de test, elle sera publiée publiquement, gratuite, sans publicité et sans achats. Si vous faites
partie des testeurs, installez-la via le lien d’invitation que vous avez reçu plutôt qu’en la
cherchant dans le store — une piste fermée reste invisible à la recherche tant qu’elle n’est pas
ouverte.

Le code source est public et la licence est l’AGPLv3 :
[github.com/tt7247129-sys/omnishelf](https://github.com/tt7247129-sys/omnishelf).

## Ce qui fonctionne aujourd’hui

Ouvrir et lire EPUB, PDF, MOBI, AZW3, FB2, DJVU, CBZ/CBR, DOCX, ODT, RTF, Markdown, HTML et
texte brut. Une bibliothèque unique qui les mélange. Une progression de lecture qui survit à un
redémarrage. Surlignages, notes, signets, synthèse vocale avec la voix de l’appareil, et
navigation dans les catalogues OPDS. Mode nuit, marges, interlignage et alignement réglables.

## Ce qui n’est pas terminé

La synchronisation cloud n’est pas proposée, volontairement : elle exigerait un compte, et un
compte signifierait que l’application détient quelque chose sur vous. Le comportement des widgets
sur des lanceurs inhabituels n’est pas testé. Certaines mises en page de droite à gauche cassent
encore en mode deux pages. Tout cela est consigné ici plutôt que découvert par un relecteur.

## Changements

### Novembre 2026 — début du test fermé

La version 1.0.0 est en test fermé sur Google Play. Le lecteur est assez complet pour lire :
EPUB, PDF, MOBI, CBZ, TTS, surlignages, signets et un navigateur de catalogues OPDS. Il ne
l’est pas assez pour être dit terminé, et c’est pour cela que la piste de test existe.

### Novembre 2026 — l’entrée de l’application payante a été supprimée

Une entrée de menu héritée ouvrait un autre lecteur, payant, écrit par l’auteur amont, sous notre
propre nom. Elle a disparu, avec la ligne de réglages et la méthode derrière. Aucun chemin dans
l’application ne mène plus à un achat.

### Novembre 2026 — les dossiers ne s’appellent plus Librera

Le changement de nom avait manqué les chemins construits par concaténation : le dossier de
synchronisation, le dossier temporaire de la synthèse vocale et le nom de la feuille de style
portaient encore l’ancien nom jusque dans le système de fichiers visible. Ils s’appellent
désormais OmniShelf.
