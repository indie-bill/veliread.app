---
title: "Shelf — was darauf liegt, und was sich geändert hat"
description: "Der Zustand des OmniShelf-Readers: geschlossener Test auf Google Play, was fertig ist, was nicht, und ein kurzes Changelog der Entscheidungen, die ihn verändert haben."
eyebrow: "Shelf"
---

# Was auf dem Regal liegt

Eine App, im geschlossenen Test. Diese Seite ist ihr ehrlicher Zustand — was funktioniert, was noch nicht, und was sich zuletzt geändert hat. Sie ist keine Feature-Liste; die hat der Store-Eintrag.

## Die App

OmniShelf für Android, Version 1.0.0, ist im geschlossenen Test auf Google Play. Endet die Testphase, wird sie öffentlich veröffentlicht — gratis, ohne Werbung und ohne Käufe. Gehören Sie zu den Testern, installieren Sie über den Einladungslink, den Sie erhalten haben, statt den Store zu durchsuchen — ein geschlossener Track ist für die Suche unsichtbar, bis er sich öffnet.

Der Quelltext ist öffentlich, und die Lizenz ist die AGPLv3:
[github.com/tt7247129-sys/omnishelf](https://github.com/tt7247129-sys/omnishelf).

## Was heute funktioniert

Öffnen und Lesen von EPUB, PDF, MOBI, AZW3, FB2, DJVU, CBZ/CBR, DOCX, ODT, RTF, Markdown,
HTML und reinem Text. Eine einzige Bibliothek, die sie mischt. Lesefortschritt, der einen Neustart übersteht. Markierungen, Notizen, Lesezeichen, Text-to-Speech mit der Geräte-Stimme und das Durchstöbern von OPDS-Katalogen. Nachtmodus, einstellbare Ränder, Abstände und Ausrichtung.

## Was noch nicht fertig ist

Cloud-Sync wird bewusst nicht angeboten: Er würde ein Konto verlangen, und ein Konto hieße, die App hält etwas über Sie. Das Widget-Verhalten auf ungewöhnlichen Launchern ist ungeprüft. Einige Rechts-nach-links-Sätze brechen im Doppelseitenmodus noch. Das steht hier, statt von einer Testberatung entdeckt zu werden.

## Änderungen

### November 2026 — der geschlossene Test beginnt

Version 1.0.0 ist im geschlossenen Test auf Google Play. Der Reader ist vollständig genug, um damit zu lesen: EPUB, PDF, MOBI, CBZ, TTS, Markierungen, Lesezeichen und ein OPDS-Katalog-Browser. Er ist nicht vollständig genug, um fertig zu heißen — dafür existiert der Test-Track.

### November 2026 — der Eintrag für die kostenpflichtige App wurde entfernt

Ein geerbter Menüeintrag öffnete einen anderen, kostenpflichtigen Reader des ursprünglichen Autors, mit unserem eigenen Namen beschriftet. Er ist weg, zusammen mit der Einstellungszeile und der Methode dahinter. Kein Weg in der App führt mehr zu einem Kauf.

### November 2026 — Ordner heißen nicht mehr Librera

Das Rebranding verpasste Pfade, die per String-Verkettung gebaut wurden: der Sync-Ordner, der TTS-Arbeitsordner und der Name des Stylesheets trugen den alten Namen weiter in das sichtbare Dateisystem. Sie lauten jetzt OmniShelf.
