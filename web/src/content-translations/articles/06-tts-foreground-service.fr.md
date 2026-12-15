---
title: "Listening with the screen off is a policy problem before it is a voice problem"
summary: "Text-to-speech on Android 14 stopped being a matter of calling a synthesiser. It became a foreground-service declaration, a required demonstration video, and a decision about what happens when the user locks the phone."
date: "2026-10-15"
order: 6
readingMinutes: 8
language: "fr"
---

La synthèse vocale ressemble à une petite fonction : on passe une chaîne à la voix du système, on attend la fin, on passe la suivante. Le problème intéressant n'est pas la voix. C'est ce qui se passe quatre-vingt-dix secondes plus tard, quand le lecteur met le téléphone dans sa poche.

## Le moment où l'écran s'éteint

Android ne maintient pas indéfiniment le processus d'une application en arrière-plan. Un service de lecture qui synthétise paragraphe après paragraphe est, du point de vue du système, une application qui n'est plus utilisée — et il sera arrêté, généralement au milieu d'un chapitre, sans erreur visible pour le lecteur.

Le correctif est un service de premier plan : un composant qui dit au système « ce travail est visible par l'utilisateur et doit continuer », au prix d'une notification permanente. Pour un lecteur, c'est exactement le bon échange. Une notification avec un bouton lecture et le titre du livre est utile, pas intrusive, et c'est le prix pour continuer à lire à voix haute écran éteint.

## Ce qui a changé avec Android 14

Depuis Android 14, un service de premier plan doit déclarer *quel type* de travail il effectue, et le type doit être justifié. « Lecture multimédia » est l'un des types, et lire un livre à voix haute est de la lecture multimédia au sens de la plateforme : contenu audible, contrôlé par l'utilisateur, censé continuer quand l'application n'est pas à l'écran.

La déclaration n'est pas une case à cocher dans le manifeste. C'est un formulaire dans la console de la boutique qui demande à quelle tâche sert l'autorisation et — pour ce type — exige une courte vidéo montrant la fonction en usage. Le raisonnement est solide : l'autorisation est détournable, et un enregistrement du comportement réel est plus difficile à falsifier qu'un paragraphe de prose.

La conséquence pratique est que la fonction a désormais un coût de maintenance au-delà du code. Chaque fois que la déclaration change, la vidéo doit être retournée. Ce coût se paie une fois par cycle de publication, ce qui est acceptable ; il ne le serait pas si la fonction était marginale.

## Pourquoi nous l'avons gardée

Parce que l'alternative n'est pas « la synthèse vocale sans notification ». C'est la synthèse vocale qui s'arrête quand vous verrouillez le téléphone. Écouter un livre est, pour la plupart des gens, une activité qui se fait écran éteint — au lit, en marchant, au volant. Une implémentation qui ne fonctionne qu'écran allumé est une démonstration de fonction, pas la fonction.

Il y a un coût de batterie, et il est réel : la synthèse plus la sortie audio maintiennent le processeur éveillé tant que la lecture continue. L'atténuation est la même que celle de la plateforme : la notification est masquable, le bouton d'arrêt y figure, et le service se termine quand le livre se termine ou quand le lecteur l'arrête.

## Les parties dont personne ne vous prévient

Trois détails ont coûté plus de temps que la synthèse elle-même.

Le premier est l'icône de notification. Une petite icône de notification est traitée comme un masque alpha : le système ignore sa couleur et n'utilise que sa forme. Une icône soigneusement dessinée devient une tache grise à moins d'être conçue comme une silhouette dès le départ. La nôtre est faite de quatre rectangles posés sur une barre, dessinés en blanc sur transparent, et elle se lit correctement à 24dp.

Le second est le focus audio. Une application de lecture qui continue à parler quand un appel arrive est un bug ; une application de lecture qui se met en pause pour un son de notification et ne reprend jamais est pire. Le service demande le focus, se met en pause quand il le perd et reprend quand il le récupère — sauf pendant un appel, où il reste en pause jusqu'à ce que le lecteur le demande.

Le troisième est la frontière de phrase. Nourrir un synthétiseur avec une page entière produit un seul énoncé sans moyen de sauter une phrase, de surligner la phrase courante ou de reprendre au bon endroit après une pause. Le texte est d'abord découpé en phrases, mis en file, et la position dans la file est ce que déplacent les boutons suivant et précédent de la notification. Cette file est aussi ce qui rend possible « reprendre là où j'ai arrêté d'écouter », qui est une position différente de « où j'ai arrêté de lire » — une distinction que l'application stocke séparément.

## La règle

Une fonction qui ne marche que pendant que l'utilisateur regarde l'écran n'est pas terminée. Si pour être terminée elle a besoin d'une autorisation de la plateforme, l'autorisation fait partie de la fonction — et la paperasse qui la maintient aussi.

La note suivante porte sur le scan de la bibliothèque : ce que « trouver mes livres » exige réellement d'Android.
