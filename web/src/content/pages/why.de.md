---
title: "Why OmniShelf — ein Reader, gebaut um ein einziges Regal"
description: "Der Design-Disput hinter OmniShelf: warum Format eine Eigenschaft einer Datei ist und kein Leseleben, warum wir Werbung und Konten entfernt haben, und was jede dieser Entscheidungen gekostet hat."
eyebrow: "Why OmniShelf"
---

# Der Disput handelt davon, wo das Lesen beginnt

Die meisten Reader-Apps beginnen bei der Datei. Sie wählen ein Format, dann eine Datei, dann einen Lesemodus. OmniShelf beginnt beim Leser: Sie nehmen das Buch auf, in dem Sie schon waren. Alles andere in der App folgt aus dieser einen Umkehrung, auch die Teile, die unbequem sind.

## Format ist eine Eigenschaft einer Datei, nicht eines Leselebens

Ein Regal, das PDF von EPUB trennt, ist ein Regal, das von den Leuten organisiert wurde, die es gebaut haben, nicht von der Person, die es benutzt. Echtes Lesen ist gemischt. Eine Woche kann einen gescannten Paper enthalten, einen gekauften Roman, einen gemeinfreien Text aus einem Katalog und einen Comic, den Ihnen jemand geschickt hat. Das sind nicht vier Tätigkeiten. Das ist ein Abend.

Sie zusammenzulegen ist leicht zu zeichnen und schwer zu bauen. Eine PDF hat feste Seiten: Die Seite ist die Einheit, und Seite 214 bedeutet auf jedem Gerät dasselbe Rechteck Papier. Ein EPUB hat überhaupt keine Seiten, bis das Lesesystem eine Bildschirmgröße, eine Schriftgröße und einen Rand festlegt — und sie dann herstellt. Ein Regal, das beides hält, muss zwei verschiedene Auffassungen von „wo ich aufgehört habe“ speichern und als einen Fortschrittsanzeiger darstellen, der nicht lügt.

Wir haben uns entschieden, beide Modelle darunter zu behalten und nur das zu vereinheitlichen, was der Leser sieht: das Cover, den Titel, die Position, den Weg zurück hinein. Der Preis ist, dass manche Operationen bewusst formatspezifisch sind — Text-Reflow existiert für PDFs und ist für EPUBs bedeutungslos —, und die Oberfläche muss das zugeben, statt etwas anderes vorzugeben.

## Was wir entfernt haben, ist das Argument

OmniShelf hat keine Werbung, keine In-App-Käufe, kein Abo, kein Konto und keine Analyse. Üblicherweise wird das als Tugend dargestellt. Besser versteht man es als eine Beschränkung, die wir zu akzeptieren bereit waren.

Werbung ist kein Rechteck am unteren Rand eines Bildschirms. Sie ist eine dauerhafte Verkleinerung der Lesefläche, bezahlt auf jeder Seite jedes Buchs, und sie führt einen Anreiz ein, der gegen den Leser läuft: Je länger Sie auf einem Bildschirm bleiben, desto mehr Werbeplätze werden verkauft, und der zuverlässigste Weg, jemanden auf einem Bildschirm zu halten, ist, das Kapitel nicht zu beenden. Ein Kaufaufruf ist auf andere Weise schlimmer — er macht aus einer fehlenden Funktion einen Verkaufsmoment.

Sie zu entfernen entfernte auch eine Klasse von Fehlern, die von außen schwer zu sehen ist: Codepfade, die nur existieren, um zu entscheiden, ob eine Werbung gezeigt wird, und die Zustandsautomaten, die sie mitbringen. Was übrig bleibt, ist kleiner, und es ist prüfbar. Sie können den Quelltext der gesamten Anwendung lesen und bestätigen, dass nichts irgendwohin gesendet wird.

## Offline ist der Standard, kein Modus

Ein Reader, der eine Verbindung verlangt, um eine Datei zu öffnen, die Sie bereits besitzen, ist kein Reader. OmniShelf liest aus dem lokalen Speicher, indexiert lokale Ordner und rendert ohne Netz. Online-Kataloge (OPDS) existieren, aber sie sind ein Weg, Bücher zu finden, nicht ein Weg, sie zu lesen: Ist eine Datei einmal heruntergeladen, verhält sie sich genau wie eine Datei, die immer schon da war.

Deshalb fragt die App um breiten Dateizugriff, und das ist die einzige ehrliche Rechtfertigung dafür. Eine Bibliothek muss dort gefunden werden, wo sie bereits lebt — in Downloads, auf Wechselmedien, in einem Verzeichnis, das ein Desktop-Rechner synchronisiert —, ohne dass der Reader bei jedem Start jeden Ordner über einen Systemdialog neu autorisieren müsste. Kann eine künftige Version Bücher mit engeren Rechten finden, sollte die Berechtigung entfernt werden, statt verteidigt zu werden.

## Typografie ist keine Dekoration

Lesegeschwindigkeit und Verständnis ändern sich mit Zeilenlänge, Zeilenabstand und Silbentrennung. Ein Reader, der eine Schrift und einen Rand mitliefert, verlangt von jedem Leser, sich den Vorgaben dessen anzupassen, wer die App schrieb. OmniShelf legt Ränder, Zeilenabstand, Ausrichtung, Silbentrennung und Schriftenwahl offen, und es liefert eine Serifenfamilie als Standard, denn das ist, worin Fließtext fast überall sonst gesetzt wird.

Die Vorgaben zählen mehr als die Regler. Die meisten Menschen öffnen das Einstellungs-Panel nie, also muss die erste Seite so lesbar sein, wie sie ausgeliefert wird: eine Zeilenbreite, die nicht die volle Telefonbreite nutzt, genug Zeilenabstand, damit sich Zeilen nicht berühren, und Silbentrennung standardmäßig aus, denn automatische Silbentrennung in einer Sprache, die das System nicht versteht, erzeugt schlechteren Text als ein flatternder rechter Rand.

## Was die App nicht tun wird

Sie wird Sie nicht bitten, ein Konto anzulegen. Sie wird Ihre Bibliothek nicht auf einen von uns betriebenen Server synchronisieren, denn wir betreiben keinen. Sie wird Ihnen keinen Empfehlungs-Feed zeigen, denn ein Empfehlungs-Feed ist ein Werbeprodukt mit angeschraubter Leseoberfläche.

Sie wird auch nicht so tun, als seien alle Formate gleich gut. Ein als fließendes Dokument gerendertes Comic ist ein schlechteres Comic; eine in eine einzelne Spalte gezwungene gescannte PDF ist ein schlechteres Paper. Hat ein Format eine eigene Art gelesen zu werden, ist die die Vorgabe, und die Alternativen werden angeboten, nicht aufgezwungen.

## Für wen das ist

Jemand mit einem Ordner voller Bücher, die er nicht in einem einzigen Store gekauft hat. Jemand, der morgens einen Paper liest und nachts einen Roman und sich nicht damit beschäftigen will, welche Anwendung er öffnen muss. Jemand, der bemerkt hat, dass das Leseerlebnis jedes Jahr ein wenig verkommt, je wichtiger das Geschäftsmodell hinter der App wird als das Lesen.

Wenn das Sie sind: Die App ist gratis und der Quelltext öffentlich. Wenn nicht, gibt es ausgezeichnete Reader, die Ihnen ein Abo verkaufen und Bücher empfehlen; sie lösen nur ein anderes Problem.
