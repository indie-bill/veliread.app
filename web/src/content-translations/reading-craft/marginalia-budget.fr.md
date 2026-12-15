---
title: "The margin note has a budget, and a highlight does not"
description: "A printed margin holds four words, and that limit is what makes marginalia useful. An electronic highlight has no limit at all, which is why a marked-up book often ends up less useful than an unmarked one."
category: "Reading Craft"
pubDate: "2026-11-10"
authorNote: "Compared a year of marginalia on paper and on screen before choosing the four highlight colours the reader now ships."
readingMinutes: 9
related: ["inspection-reading-without-a-table-of-contents"]
---

Il y a une raison pour laquelle les marginalia des lecteurs sérieux ont l'air de ce qu'elles sont : quelques mots, une flèche, un point d'interrogation, un renvoi de page. Non parce que ces lecteurs étaient laconiques, mais parce que la marge fait environ dix-huit millimètres de large et que le crayon a la largeur d'un mot. Le support imposait un budget, et le budget forçait un jugement — si vous ne pouviez pas le dire en quatre mots, vous n'aviez pas encore décidé ce que vous pensiez.

L'annotation électronique a supprimé le budget et ne l'a pas remplacé.

## Ce qu'un surlignage enregistre réellement

Surligner une phrase donne l'impression de capturer une idée. Cela capture un endroit. La phrase est déjà dans le livre ; la marque dit « celle-ci a compté », et c'est tout ce qu'elle dit. Qu'elle ait compté parce qu'elle était la thèse, parce qu'elle contredisait le chapitre précédent ou parce qu'elle était magnifiquement écrite, rien de tout cela n'est dans le surlignage.

Sur papier, la marge absorbe cette information. Un trait vertical à côté d'un paragraphe veut dire « tout le passage » ; un mot veut dire « cette affirmation précise » ; un point d'interrogation veut dire « je n'y crois pas » ; un renvoi croisé veut dire « à comparer avec le chapitre 4 ». La notation est une minuscule langue privée, et elle existe parce que l'espace vous a forcé à l'inventer.

Un surligneur à quatre couleurs est l'approximation électronique, et il échoue exactement là où cela compte : la quatrième couleur n'a pas de signification convenue, donc après cent pages vous ne vous souvenez plus si l'orange voulait dire « important » ou « pas d'accord ».

## L'expérience que nous avons menée sur nous-mêmes

Nous avons pris un long livre argumentatif — un broché de 380 pages, lu une fois sur papier et une fois en EPUB — et comparé les notes un mois plus tard.

Sur papier : quarante et une marques, dont trente et une étaient un trait en marge et un mot. Relues en cinq minutes, l'argument se reconstituait.

Sur écran : cent douze surlignages en quatre couleurs, plus neuf notes tapées. Relus en vingt-cinq minutes, et la reconstitution était pire — les surlignages ne distinguaient pas les affirmations de l'auteur des passages cités pour être réfutés, parce que le système de couleurs n'avait aucun moyen d'exprimer cette distinction.

Le nombre de marques a augmenté d'un facteur deux et demi et la quantité de compréhension a baissé. C'est le mode d'échec du retrait d'un budget : le coût de marquer est tombé à zéro, donc marquer a cessé d'être une décision.

## Ce que nous avons changé, et ce que nous avons refusé de changer

Le premier changement a été de donner aux quatre couleurs un sens fixe et de dire ce qu'elles signifient dans l'interface, pour que le lecteur n'invente pas un code privé qu'il oubliera. Les nôtres sont : affirmation, désaccord, citation et « y revenir ».

Le second changement a été de faire du champ de note l'objet principal et du surlignage l'ancre. Un surlignage sans note est un signet ; un surlignage avec quatre mots à côté est une note marginale, et les quatre mots sont ceux qui survivent un mois.

La troisième chose que nous avons essayée et retirée était une invite qui demandait une note à chaque surlignage. Elle était juste dans l'esprit et elle interrompait la lecture, qui est la seule chose qu'un outil d'annotation ne doit pas faire. Le compromis est que le champ de note est ouvert et focalisé quand le surlignage est créé, de sorte que taper est à un geste plutôt qu'à deux, et l'ignorer ne coûte rien.

## Ce qui arrive aux marques ensuite

Un système d'annotation vaut ce que vaut la seconde lecture, et la seconde lecture est là où les marginalia électroniques sont les plus faibles.

Un livre papier annoté se suffit à lui-même : vous l'ouvrez et les notes sont là, de votre écriture, à la position qu'elles occupaient quand vous les avez faites. L'enregistrement et le contexte sont le même objet.

Une annotation électronique est un enregistrement dans une base de données, lié à un intervalle de texte. Trois choses peuvent lui arriver qui ne peuvent pas arriver à une marque de crayon :

Le livre peut être remplacé. Une nouvelle édition, un nouveau téléchargement, une conversion entre formats — et les intervalles ne se résolvent plus. L'annotation survit comme un texte sans endroit où pointer, ce qui est pire que la perdre, parce qu'elle apparaît dans la liste et ne fait rien quand on la touche.

Le système de lecture peut changer. Un surlignage positionné par un décalage de caractère survit à un changement de police ; un surlignage positionné par des rectangles, non. C'est invisible jusqu'à ce que quelqu'un tourne un téléphone.

L'export peut l'aplatir. Tout format d'annotation qui quitte l'application est soit du texte brut, soit un fichier balisé dont la taxonomie a été retirée, parce que « affirmation » et « désaccord » sont des significations assignées par ce lecteur et aucun format d'échange ne les connaît.

La réponse de conception est de stocker l'annotation comme un intervalle de texte plus une géométrie en cache, et de traiter la géométrie comme une indication qui peut être écartée. Cela coûte une remesure à chaque changement de mise en page, et c'est la seule façon pour les marques de survivre à la seconde lecture — qui est la seule lecture pour laquelle elles existent.

## La liste est l'index

Une conséquence de la taxonomie ci-dessus est que la liste d'annotations cesse d'être une liste de citations et devient un index de votre propre argument avec le livre.

Triée par position, elle se lit comme une table des matières que vous avez écrite. Triée par couleur, elle regroupe par fonction : tous les endroits où vous n'étiez pas d'accord, tous ceux où vous vouliez revenir. Aucune vue n'est meilleure ; elles répondent à des questions différentes, et un lecteur qui n'en a qu'une a une liste plate de texte sans forme.

La règle que nous avons retenue est que la liste affiche la note quand il y en a une et le texte marqué quand il n'y en a pas — jamais les deux, parce que les deux font un mur de texte sur un téléphone. La note est ce que vous avez écrit, et elle est plus courte.

## Le contre-argument, qui a en partie raison

Il y a un vrai argument en faveur du surlignage sans friction : certains lecteurs marquent d'abord et synthétisent ensuite, et pour eux une marque peu coûteuse est une première passe utile. La recherche sur la prise de notes soutient en général l'idée que l'acte de décider quoi consigner compte plus que la consignation elle-même, ce qui plaide pour la friction, mais elle soutient aussi l'idée qu'une seconde passe sur des marques bon marché peut remplacer une première passe de marques coûteuses.

Nous n'avons pas de preuves assez solides pour trancher. Ce que nous avons, c'est une observation nette de notre propre lecture : quand marquer est gratuit, nous marquons tout, et un livre où tout est marqué est un livre sans marques.

## Ce que cela ne résout pas

Cela ne rend pas les annotations portables. Exporter des surlignages vers une autre application perd la sémantique des couleurs, parce que « affirmation » est une signification que ce lecteur assigne, pas une propriété du format de fichier. Le texte et la note survivent à l'export ; la taxonomie, non.

Cela ne fonctionne pas bien non plus pour les livres qu'on lit une fois et qu'on ne reprend jamais, où tout l'appareil est une charge. Les marginalia sont pour les textes avec lesquels vous comptez discuter.

La fonction que cela a produite dans OmniShelf est délibérément petite : quatre couleurs de surlignage nommées, un champ de note qui s'ouvre avec le surlignage, et une liste d'annotations triée par position plutôt que par date. Ce dernier choix est celui que les gens remarquent — la question est « qu'ai-je marqué dans ce chapitre », pas « qu'ai-je marqué mardi dernier ».
