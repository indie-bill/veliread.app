---
title: "How to set up an OPDS library on your own server"
description: "OPDS is a catalogue format, not a store: a plain feed of books that any compatible reader can browse. Here is a working setup with Calibre-Web, what the reader sees, and the security details that matter."
category: "Where to Read"
pubDate: "2026-12-04"
authorNote: "Runs one on a home server and reads from it on the commute."
readingMinutes: 9
related: ["epub-mobi-azw3-which-to-keep", "choosing-an-android-ebook-reader"]
---

OPDS signifie Open Publication Distribution System : un flux Atom qui liste des livres et les liens pour les télécharger. C'est la partie « librairie » dépouillée des paiements, des comptes et des recommandations — juste un catalogue que votre lecteur peut parcourir.

Pourquoi se donner cette peine ? Parce que cela transforme un dossier de fichiers en une bibliothèque joignable de partout, avec couvertures, auteurs et séries, sans rien envoyer à une entreprise.

## Ce dont vous avez besoin

- Une machine qui reste allumée : un serveur maison, un NAS ou un petit VPS
- Vos livres dans un seul répertoire
- Une application serveur qui parle OPDS
- Un lecteur capable d'ajouter un catalogue OPDS (OmniShelf, KOReader, Moon+ et plusieurs autres)

## L'installation en cinq minutes avec Calibre-Web

Calibre-Web est le choix le plus courant : il sert une bibliothèque Calibre en HTTP et expose OPDS sur un chemin stable.

```
# 1. un endroit pour la bibliothèque
mkdir -p ~/books

# 2. lancez-le (Docker montré ; une installation Python fonctionne pareil)
docker run -d --name calibre-web \
  -p 8083:8083 \
  -e PUID=1000 -e PGID=1000 \
  -v ~/calibre-library:/config \
  -v ~/books:/books \
  --restart unless-stopped \
  technosoft2000/calibre-web
```

Ouvrez `http://votre-serveur:8083`, terminez l'assistant, pointez la bibliothèque vers `/books`. Le catalogue OPDS se trouve à :

```
http://votre-serveur:8083/opds
```

Si vous voulez le catalogue sans l'interface web, COPS est une alternative plus légère : il sert un dossier Calibre en OPDS et rien d'autre, ce qui est exactement ce que certaines personnes veulent.

## L'ajouter à un lecteur

Dans le lecteur, choisissez « Ajouter un catalogue » (ou « OPDS ») et saisissez l'URL ci-dessus. Si le serveur est derrière un mot de passe, saisissez le même identifiant et mot de passe dans l'entrée du catalogue. Le lecteur affichera une liste navigable : par auteur, par série, par plus récent.

Récupérer un livre le télécharge dans le stockage du lecteur, où il reste disponible hors ligne — ce qui est le but d'un catalogue sur un téléphone.

## Les détails de sécurité qui comptent vraiment

**Ne l'exposez pas à l'internet ouvert sans TLS.** Placez-le derrière un proxy inverse avec certificat (Caddy et Traefik le font en quelques lignes) et exigez un mot de passe. Un point d'accès de bibliothèque qui répond sans authentification est un serveur de fichiers ouvert.

**Activez l'authentification dans l'application elle-même.** Calibre-Web a des utilisateurs et un mode invité ; gardez l'invité désactivé.

**Préférez un VPN ou Tailscale pour un usage personnel.** Si le serveur n'est que pour vous, un réseau superposé privé signifie qu'il n'y a rien à exposer et aucun certificat à renouveler.

**Sauvegardez le répertoire de la bibliothèque, pas le conteneur.** Le conteneur est jetable ; les livres et la base de données ne le sont pas.

## Problèmes fréquents

**Le lecteur affiche un catalogue vide.** C'est presque toujours une question de barre oblique finale : certains serveurs exposent `/opds/` et redirigent `/opds`, et certains lecteurs ne suivent pas cette redirection. Ajoutez la barre.

**Les couvertures manquent.** Calibre génère les couvertures à partir des métadonnées. Si vos fichiers ont été ajoutés à la main, lancez une fois le téléchargement des métadonnées sur le serveur.

**Les téléchargements échouent sur les gros fichiers.** Certains proxys ont une taille maximale. Augmentez la limite dans le proxy, pas dans le lecteur.

## Pourquoi cela compte pour les lecteurs

Un catalogue OPDS privé est l'opposé d'une boutique : pas de recommandations, pas de verrou, pas de compte sur la machine de quelqu'un d'autre. C'est aussi la seule façon de lire entre appareils sans confier la bibliothèque à un service cloud. Les lecteurs qui le prennent en charge — et il y en a plusieurs bons — rendent une bibliothèque maison réellement portable.
