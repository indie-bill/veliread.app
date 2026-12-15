---
title: "Standard Ebooks versus the Gutenberg EPUB: where the difference is visible"
description: "Two editions of the same public-domain novel, one transcribed and one re-edited. The typographic gap is real, but it only shows up on certain screens and in certain reading modes — and the metadata difference matters more than the fonts."
category: "Where to Read"
pubDate: "2026-11-09"
authorNote: "Read the same chapter in both editions on three devices, which is how this comparison started."
readingMinutes: 9
related: ["gutenberg-three-books"]
---

Les deux sont gratuits, les deux sont légaux, les deux sont du domaine public, et pour un titre comme *Middlemarch* ils vous donneront un fichier avec les mêmes mots dans le même ordre. La différence est dans ce qui entoure les mots, et c'est le genre de différence qui est soit invisible, soit immédiatement évidente selon l'endroit où vous lisez.

Nous avons lu le même chapitre du même roman dans les deux éditions sur trois appareils et noté ce qui changeait.

## Ce que Standard Ebooks fait réellement

Le projet prend des textes du domaine public — souvent de Gutenberg lui-même, parfois de scans d'Internet Archive — et les réédite : orthographe cohérente selon la période de l'édition, erreurs de transcription corrigées, balisage sémantique moderne, une page de titre dessinée et une feuille de style cohérente dans tout le catalogue.

Ce dernier point est celui que les gens sous-estiment. Les EPUB de Gutenberg ont été produits sur des décennies par des bénévoles différents avec des outils différents ; le balisage interne va de soigné à presque inexistant. Les fichiers de Standard Ebooks sont structurellement identiques entre eux, ce qui signifie qu'un lecteur peut faire des hypothèses à leur sujet — sur l'emplacement des sauts de chapitre, sur le marquage de l'emphase, sur l'existence d'une page de titre intérieure.

## Où la différence est invisible

Sur un téléphone de 6 pouces à la taille de texte par défaut, avec la feuille de style de l'éditeur écrasée, les deux fichiers sont presque indiscernables.

Cela nous a surpris. Nous nous attendions à ce que l'édition dessinée se sente différente. Elle ne l'est pas, parce qu'à cette taille et à cette largeur de colonne, les réglages typographiques du lecteur dominent : vous avez déjà choisi une police, une taille, une marge et une interligne, et ces choix effacent la majeure partie de ce que l'éditeur a fixé.

Si vous lisez sur un téléphone avec vos propres réglages — ce que fait presque tout le monde —, l'argument typographique en faveur de Standard Ebooks s'évapore en grande partie.

## Où cela devient évident

Trois conditions changent la réponse.

**Un grand écran avec le format de l'éditeur activé.** Sur une tablette de 10 pouces ou un lecteur de bureau, l'édition dessinée apparaît immédiatement : une vraie page de titre, des épigraphes correctement en retrait, des vers composés comme des vers, des séparations de scène comme une marque centrée plutôt que trois lignes blanches. Le fichier de Gutenberg à la même taille ressemble à un document, parce qu'il en est un.

**Poésie et théâtre.** C'est là que les éditions de simple transcription se cassent. Les retours à la ligne en poésie et les didascalies au théâtre sont structurels, et un fichier qui les encode comme des paragraphes avec `<br>` se recomposera en quelque chose qui n'est plus un poème. Standard Ebooks les marque sémantiquement, donc ils survivent à un changement de police.

**Tout texte avec des notes.** Des notes de bas de page qui sont de vrais liens en fin de chapitre, contre des notes rendues comme des numéros entre crochets avec le texte dans un bloc en fin de fichier.

## La partie qui compte plus que la typographie

La cohérence des métadonnées. Chaque sortie de Standard Ebooks a une couverture, un titre propre, un nom d'auteur cohérent, une date de publication de l'édition originale et une liste de sujets.

Les métadonnées de Gutenberg sont une notice bibliographique écrite par un catalogueur, et elles sont exactes d'une manière qui n'aide pas une interface de bibliothèque. Les noms d'auteur apparaissent sous des formes variantes ; le champ « titre » inclut parfois le sous-titre et parfois non ; les dates de publication se réfèrent à l'ebook, pas au livre.

Pour un lecteur avec quarante livres, c'est cosmétique. Pour un lecteur avec quatre cents, cela décide si l'étagère est utilisable : trier par auteur éclate un romancier en trois graphies, et chercher un titre échoue parce que la notice contient d'abord le sous-titre.

## Ce que nous recommanderions vraiment

Utilisez Standard Ebooks quand le titre existe là-bas et que vous comptez le lire comme un livre — l'édition est meilleure, la structure est fiable, et sur une tablette ou avec les styles de l'éditeur activés, il ressemble à un livre publié.

Utilisez Gutenberg quand le titre n'est pas dans le catalogue de Standard Ebooks (qui est bien plus petit, environ mille titres contre soixante-quinze mille), quand vous voulez une transcription précise d'une édition précise, ou quand vous avez besoin de texte brut pour un traitement.

Ne supposez pas que la version Standard Ebooks est un meilleur *texte*. C'est une meilleure *édition* d'un texte que les deux projets ont pris à la même source du domaine public. Si vous citez, vérifiez à quelle édition la citation se réfère ; aucun des deux fichiers ne le dit à lui seul.

## La question de la couverture, qui n'est pas cosmétique

Une part surprenante de la différence entre les deux éditions tient à la couverture.

Les EPUB de Gutenberg n'ont généralement aucune image de couverture, ou en ont une générée avec le titre dans une police par défaut. Standard Ebooks commande un design cohérent pour tout son catalogue : la même mise en page, le même traitement typographique, une couleur différente par genre.

Dans une grille de bibliothèque, cela décide si une étagère ressemble à une collection ou à un dossier de fichiers. La couverture est comment un lecteur reconnaît un livre d'un coup d'œil, et une couverture générée n'est reconnaissable que par son texte de titre — ce qui signifie que vous lisez l'étagère au lieu de la parcourir.

Nous ne nous attendions pas à ce que cela compte autant que cela a compté. Quand nous avons mis quarante titres du domaine public sur une étagère, ceux qui avaient des couvertures dessinées étaient ceux que nous ouvrions, et l'effet n'était pas esthétique — il était de navigation.

Il y a une limite à cet argument. Une couverture ne rend pas un texte meilleur, et payer pour du design ne remplace pas l'édition. Standard Ebooks fait les deux, et c'est pourquoi la comparaison revient toujours à la même conclusion : la différence est du travail éditorial, et les parties visibles sont celles qui sont faciles à photographier.

## Les détails qui décident si un fichier se comporte

Au-delà de la typographie, trois différences structurelles apparaissent à l'usage quotidien.

**Les liens internes.** Les notes de bas de page de Standard Ebooks sont des liens qui sautent vers une note et reviennent. Celles de Gutenberg sont souvent des numéros entre crochets avec le texte en fin de fichier, donc en suivre une signifie perdre sa place. Sur un téléphone, c'est la différence entre utiliser les notes et les ignorer.

**Les métadonnées de langue.** Chaque fichier de Standard Ebooks déclare sa langue, ce qui permet à un système de lecture de choisir un dictionnaire de césure et un correcteur orthographique. Les fichiers de Gutenberg l'omettent fréquemment, et une langue omise est pourquoi la césure automatique se comporte bizarrement sur certains titres du domaine public.

**Le balisage sémantique.** Les titres de chapitre sont marqués comme des en-têtes plutôt que des paragraphes stylés. Cela ressemble à du rangement, mais c'est ce qui fait fonctionner le plan du lecteur, son « aller au chapitre » et sa table des matières. Un fichier avec des paragraphes stylés a un plan à une seule entrée.

## Où cela s'arrête

Cette comparaison porte sur la prose, la poésie et le théâtre en langue anglaise du canon occidental. Elle ne dit rien des PDF numérisés, des livres illustrés, ou des nombreux titres de Gutenberg dans d'autres langues, où la situation éditoriale est encore différente.

Elle ne tranche pas non plus la question de savoir lequel garder. Nous gardons les deux pour une poignée de titres — l'édition Standard Ebooks pour lire, le texte brut de Gutenberg pour chercher —, et cette redondance est elle-même un petit aveu qu'aucun des deux n'est complet.

La fonction que cela a produite dans OmniShelf n'a rien de glamour : la bibliothèque préfère les métadonnées embarquées dans l'EPUB au nom du fichier, et quand deux fichiers revendiquent le même titre et le même auteur, elle garde les deux et marque le doublon plutôt que d'en choisir un en silence.
