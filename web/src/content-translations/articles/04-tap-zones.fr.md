---
title: "The left-edge tap zone that a one-handed reader cannot reach"
summary: "Page-turn zones are designed on a tablet and used on a phone. At 360dp wide, a 20% edge strip is eleven millimetres of glass under the base of your thumb — which is why the default changed."
date: "2026-10-13"
order: 4
readingMinutes: 7
language: "fr"
---

Les zones tactiles semblent la fonction la plus simple d'un lecteur : la bande de gauche recule, celle de droite avance, le milieu ouvre le menu. Puis vous l'utilisez sur un téléphone, d'une main, dans un bus, et vous découvrez que la géométrie a été conçue pour un appareil que personne ne tient comme ça.

## L'arithmétique

Un téléphone typique annonce une largeur d'environ 360 à 412 pixels indépendants de la densité. Prenons 360. Une zone de bord de 20 % fait 72dp. À la densité standard, cela représente environ 11 millimètres de verre — à peu près la largeur d'un pouce, mesurée depuis le bord vers l'intérieur.

Maintenant tenez le téléphone de la main droite. La base du pouce repose près du coin inférieur droit et le pouce balaie un arc dont le centre est ce coin. Le coin supérieur gauche est le point le plus éloigné de cet arc : c'est le seul endroit de l'écran que vous ne pouvez pas atteindre sans changer de prise.

Mettez-y la zone « page précédente » et deux choses se produisent. Les lecteurs cessent de l'utiliser et glissent à la place, ou ils changent de prise à chaque retour en arrière, ce qui est exactement le geste que la zone devait épargner.

## Pourquoi les zones existent

Parce que le glissement a son propre mode d'échec. Un glissement horizontal sur une page de texte entre en concurrence avec la sélection de texte, avec le défilement horizontal d'un PDF zoomé et avec le geste de retour du système au bord de l'écran. Un appui est sans ambiguïté : soit il a touché une zone, soit non.

Les zones méritent donc d'être conservées. La question est de savoir où elles vont et quelle largeur elles font.

## Ce que nous avons changé

La largeur de bord par défaut est désormais plus étroite qu'avant, et les zones sont en miroir vertical plutôt que sur toute la hauteur.

Le raisonnement : sur un téléphone, la bande atteignable est celle des deux tiers inférieurs. Une zone sur toute la hauteur place la plus grande partie de sa surface là où le pouce n'est pas et — pire — en place une partie sous la paume quand le téléphone est tenu mollement. Une zone qui n'occupe que la bande basse est plus petite, plus facile à toucher exprès et bien plus difficile à toucher par accident.

La bande verticale règle aussi une vieille plainte sur la bande du haut : sur un téléphone à encoche ou à caméra poinçonnée, le bord supérieur est une zone de geste système sur certains appareils, et l'appui n'atteint jamais l'application.

## Un changement de page accidentel est pire qu'un changement manqué

Un changement manqué coûte un glissement. Un changement accidentel coûte au lecteur sa place dans le paragraphe et — s'il ne le remarque pas tout de suite — une minute de relecture confuse.

Les zones sont donc biaisées vers le manque plutôt que vers le déclenchement : un appui doit tomber à l'intérieur de la bande, pas près de son bord, et un appui qui arrive quelques centaines de millisecondes après un défilement est écarté au lieu d'être interprété. Cette dernière règle existe parce qu'un geste de défilement qui se termine par un doigt levé est, géométriquement, un appui à l'endroit où le doigt s'est arrêté.

## Pourquoi c'est configurable

Parce que la bonne réponse dépend de la main, de l'appareil et de la coque. Un téléphone de 6 pouces dans une coque fine et une tablette de 10 pouces dans un étui ne sont pas le même instrument, et le même pourcentage produit une bande de 11 mm sur l'un et de 40 mm sur l'autre.

La valeur par défaut est une estimation juste pour la plupart des téléphones. Le réglage existe pour les lecteurs pour qui l'estimation est fausse, et les largeurs sont exprimées en pourcentage plutôt qu'en millimètres parce que l'application ne peut pas connaître la largeur physique de l'écran.

## La règle qui en découle

Toute interaction qu'un lecteur effectue plus de cent fois par livre doit être évaluée sur la géométrie de la main, pas sur celle de la mise en page. Le changement de page, la luminosité et le geste de menu sont tous concernés. Le reste — les réglages qu'on touche une fois — peut être conçu sur un moniteur de bureau sans que personne ne le remarque.

## Et l'autre main

Un lecteur gaucher tient le téléphone de la main gauche et atteint facilement le bord gauche. Tout défaut qui suppose une main droite est faux pour environ un lecteur sur dix, et il est faux d'une manière invisible si vous ne testez qu'avec votre propre main.

Les zones sont donc symétriques : la même bande sur les deux bords, en miroir vertical. La seule asymétrie est celle qui avance, et elle suit le sens de lecture plutôt que la main — un livre de gauche à droite avance sur le bord droit, que le lecteur soit droitier ou gaucher.

Pour les écritures de droite à gauche, la correspondance s'inverse, ce qui est le comportement correct et une source d'erreurs étonnamment fréquente dans les lecteurs qui codent en dur que « droite veut dire suivant ».

## Le piège du double appui

Un mode d'échec de plus qui mérite d'être noté : le double appui.

Dans une vue à deux pages ou zoomée, un double appui signifie « zoomer ». Dans une vue à une page il ne signifie rien, donc il retombe sur ce que fait le gestionnaire d'appui simple, c'est-à-dire tourner la page. Le résultat : un lecteur qui appuie deux fois rapidement, comme on le fait quand une interface paraît lente, tourne deux pages et perd sa place.

Le correctif consiste à retenir l'action de l'appui simple pendant la fenêtre du double appui avant de l'exécuter. Cela ajoute environ 250 millisecondes de latence à chaque changement de page, ce qui semble inacceptable et ne l'est pas : le changement est de toute façon animé, et le délai perçu est inférieur à la gêne de l'alternative.

La note suivante porte sur le texte lui-même : pourquoi la césure automatique est désactivée tant qu'on ne la demande pas.
