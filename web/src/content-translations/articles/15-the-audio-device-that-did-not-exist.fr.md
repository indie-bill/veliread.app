---
title: "The audio device that did not exist"
summary: "For weeks every text-to-speech test failed with the same error, and every reading of the error blamed a missing Bluetooth route. The real problem was one boot flag: the emulator had been started with audio disabled, and a device that was never there cannot disconnect."
date: "2026-10-30"
order: 15
readingMinutes: 5
language: "fr"
---

L'erreur disait *Audio Bluetooth déconnecté*, dans la langue de la locale sur laquelle l'appareil se trouvait par hasard. Elle apparaissait à chaque fois que la synthèse vocale du lecteur essayait de jouer, et elle était fausse d'une manière précise et instructive : rien ne s'était déconnecté, parce que rien ne s'était jamais connecté. L'émulateur sur lequel tournaient les tests avait été démarré avec le sous-système audio désactivé, et le message d'erreur était ce que l'application pouvait dire de plus proche sur un périphérique audio qui n'existait pas.

## Le long détour

Le panneau était vérifié — choix de la voix, vitesse, hauteur, volume, bouton de lecture. Le moteur était vérifié — il choisissait la bonne voix pour la langue du système. La seule chose qui continuait d'échouer était la lecture elle-même, et l'échec pointait vers le Bluetooth, donc beaucoup de temps est passé dans le chemin Bluetooth : le récepteur qui cesse de lire quand un casque se déconnecte, l'état de la session multimédia, le focus audio. Rien de tout cela n'était le problème.

Le problème était un drapeau sur la ligne de commande de l'émulateur. Le démarrer avec l'interrupteur audio a fait exister un haut-parleur — visible dans le vidage audio comme une seule ligne —, et le même appui qui avait toujours échoué a atteint un état de lecture : vitesse un, aucune erreur, et la petite barre lecture/pause que l'application dessine sur la page est apparue pour la première fois.

## Le retour en arrière

On s'attendait à ce qu'une erreur persistante signifie un défaut persistant. La réalité est qu'un message d'erreur est un rapport sur le monde tel que le programme l'a vu, et un programme qui tourne sur une machine sans périphérique audio voit un monde où l'audio est impossible. Le message était vrai sur ce monde-là et inutile sur le vrai. Chaque session de débogage passée dans le monde du message a été passée dans le mauvais monde.

## Ce que cela ne résout pas

L'état de lecture a été observé, mais le son n'a pas été entendu — il n'y a pas d'oreille dans cet environnement de test, et une machine à états qui atteint *en lecture* n'est pas la même chose qu'une phrase qui arrive à une personne. La seule affirmation restante — que ça sonne bien — appartient à un test sur appareil. Tout ce que la machine pouvait confirmer, elle le possède maintenant.

## La décision produit

Quand un environnement de test signale la même panne pendant des semaines, auditez l'environnement avant d'auditer le code. Le drapeau de démarrage a coûté plus cher que n'importe lequel des chemins de code qu'il semblait incriminer, et le correctif n'était pas dans le code.
