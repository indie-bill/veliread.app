---
title: "Why automatic hyphenation is off until you ask for it"
summary: "Justified text in a narrow column needs hyphenation to avoid rivers. Automatic hyphenation needs a language it can trust, and a document does not always have one. The default is ragged right, and here is the reasoning."
date: "2026-10-14"
order: 5
readingMinutes: 7
language: "fr"
---

Ouvrez un article PDF recomposé sur une colonne et regardez le bord droit. Si le texte est justifié et que la césure est désactivée, vous verrez le symptôme classique : plusieurs lignes d'affilée avec des trous énormes entre les mots, formant des rivières diagonales pâles dans le paragraphe. Cela ressemble à une erreur parce que c'en est une.

Le correctif est la césure. L'activer par défaut serait le geste évident, et nous ne l'avons pas fait. Voici pourquoi.

## Ce dont la césure a besoin pour fonctionner

Un moteur de césure a besoin de trois choses : une langue, un jeu de motifs ou un dictionnaire pour cette langue, et un moyen de décider dans quelle langue se trouve un passage de texte.

La troisième est la difficile. Un fichier porte une étiquette de langue dans ses métadonnées, et l'étiquette se trompe souvent : les convertisseurs émettent `en` pour tout, les œuvres traduites gardent la langue d'origine, et les PDF universitaires contiennent couramment trois langues dans un même document — un corps en anglais, un résumé en allemand, une épigraphe en français. Le flux de texte recomposé ne porte pas d'information de langue par paragraphe, parce que le PDF d'origine en porte rarement aussi.

Césurez du texte anglais avec des motifs allemands et vous n'obtiendrez pas un faible taux d'erreur. Vous obtiendrez des mots coupés là où il n'y a pas de frontière syllabique, plusieurs fois par page, d'une manière immédiatement visible pour tout locuteur de la langue et impossible à corriger sans ouvrir l'original.

## Ce que coûte une erreur

Un texte ferré à gauche avec quelques lignes lâches est une imperfection esthétique. Un document où une ligne sur quatre coupe un mot de travers est un défaut de lecture : il interrompt l'œil au moment précis où l'œil va le plus vite.

Il y a un second coût qui n'apparaît qu'ensuite : les traits d'union conditionnels voyagent. Copiez un passage avec césure depuis un document recomposé et vous pouvez emporter des caractères invisibles de coupure dans une autre application, où ils s'affichent en carrés ou cassent silencieusement la recherche. C'est une classe de bug connue et fastidieuse, et elle est entièrement évitable en n'insérant pas de traits d'union sauf si le lecteur les a demandés.

## Le compromis

La césure est un réglage par document, exposé dans les réglages de texte, désactivé par défaut.

Quand elle est active, la langue vient des métadonnées du document si elles existent, et de la locale du système sinon. Il n'y a pas d'heuristique de détection — deviner la langue d'un paragraphe par fréquence de caractères tombe juste la plupart du temps et se trompe spectaculairement sur les textes courts, qui sont précisément là où un trait d'union mal placé se voit le plus.

Quand elle est inactive, la justification fonctionne toujours ; on autorise simplement des trous plus grands. Sur une mesure étroite c'est un vrai échange, et il revient au lecteur.

## Le point plus large

C'est la même décision que les zones tactiles et les surlignages, appliquée au texte : le défaut doit être l'état qui échoue avec grâce. La césure désactivée produit des lignes un peu lâches. La césure activée avec le mauvais dictionnaire produit des mots visiblement cassés que le lecteur ne peut ni diagnostiquer ni désactiver par paragraphe.

Un lecteur doit partir du mode d'échec qu'une personne peut comprendre. Tout le reste est un réglage.

## Et les écritures qui ne césurent pas

Le chinois, le japonais et le coréen ne coupent pas les mots aux traits d'union ; ils coupent les lignes entre caractères, avec des règles sur les caractères qui ne peuvent ni commencer ni finir une ligne. Appliquer un dictionnaire de césure latin à du texte CJK ne produit rien d'utile et produit un certain nombre de dégâts.

Le réglage est donc sensible à la langue plutôt que global : il s'applique aux langues pour lesquelles le moteur a des motifs et il est ignoré pour les autres. Cela paraît évident et il est facile de se tromper, parce que la langue d'un document et la langue d'un paragraphe à l'intérieur sont deux questions différentes, et seule la première a une réponse.

## Le seul cas où nous écrasons le défaut

Il y a exactement une situation où la césure est activée sans qu'on la demande : un PDF recomposé sur une mesure très étroite, sur un appareil qui annonce un petit écran, avec du texte justifié.

Dans ce cas les rivières ne sont pas une question esthétique ; l'interligne s'effondre en canaux verticaux reconnaissables et le paragraphe devient difficile à parcourir. L'écrasement ne s'applique qu'à la vue recomposée — jamais à un EPUB, où la typographie du fichier est respectée — et il est visible dans les réglages, pour qu'un lecteur qui ne l'aime pas puisse voir qu'il est actif et le désactiver.

## Pourquoi ne pas détecter la langue

Parce que la détection est justement la partie qui échoue en silence.

Une légende de trois lignes en français dans un article en anglais est trop courte pour qu'un modèle de fréquence de caractères la classe, et une classification erronée la césure mal. La langue des métadonnées, quand elle existe, est au moins une affirmation de celui qui a produit le fichier ; une langue devinée est une affirmation de notre part, et quand elle est fausse personne ne peut dire pourquoi le texte semble cassé.

La note suivante porte sur l'écoute : pourquoi la synthèse vocale est un problème d'autorisations avant d'être un problème de voix.
