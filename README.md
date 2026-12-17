# VeliRead — Free & Open-Source PDF & EPUB Reader for Android

[![License: AGPL v3](https://img.shields.io/badge/License-AGPL%20v3-8E2B21.svg)](LICENSE)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-2E4A3E.svg)](https://play.google.com/store/apps/details?id=cc.omnishelf.reader)
[![Formats: 34](https://img.shields.io/badge/Formats-34-1B2A4A.svg)](#supported-formats)
[![Languages: 92](https://img.shields.io/badge/Languages-92-8E2B21.svg)](#languages)
[![No ads · no login · no paywalls](https://img.shields.io/badge/Ads%20%C2%B7%20Login%20%C2%B7%20Paywalls-0-success.svg)](#privacy-by-design)

**VeliRead 2.1** is a fast, private, open-source PDF and ebook reader for Android phones, tablets and E-Ink devices. **No ads, no login, and no paywalls** — just your books, opened offline.

- **Google Play**: [Install VeliRead](https://play.google.com/store/apps/details?id=cc.omnishelf.reader&referrer=utm_source%3Dgithub%26utm_medium%3Dreadme%26utm_campaign%3Dveliread_repo)
- **Direct download**: [GitHub Releases](https://github.com/indie-bill/veliread.app/releases) (APK + AAB)
- **Website**: [veliread.com](https://veliread.com) · **Privacy**: [veliread.com/privacy](https://veliread.com/privacy)

## Watch the 25-second intro

[![VeliRead promo](https://img.youtube.com/vi/vrgiYOVdW0I/hqdefault.jpg)](https://youtu.be/vrgiYOVdW0I)

No ads, no login, no paywalls — 34 formats, 92 languages, offline TTS. [Get it on Google Play](https://play.google.com/store/apps/details?id=cc.omnishelf.reader&referrer=utm_source%3Dgithub%26utm_medium%3Dvideo_thumb%26utm_campaign%3Dveliread_repo).

## Highlights

- **34 formats, one lightweight app** — PDF, EPUB, MOBI, AZW3, DJVU, FB2, CBZ, CBR, TXT, RTF, DOCX, ODT, HTML, XPS and more, powered by dual rendering engines (MuPDF + PDFium).
- **92 languages** — full interface translation and a built-in 92-language quick-start guide.
- **Offline read-aloud (TTS)** — background text-to-speech with speed control and a sleep timer. Offline TTS availability depends on your device's installed speech engine and voice packs.
- **500 WPM speed-read mode** — high-contrast focal anchors guide your eyes down the page.
- **10 quote card layouts** — long-press any sentence to export a 1:1 or 9:16 editorial quote card with QR credit, ready to save or share.
- **Comfortable day & night reading** — warm paper themes, blue-light filter, night mode, custom fonts, and a local reading journal with heatmap.
- **Private by design** — no ads, no analytics, no account, no tracking; your library and reading progress stay on your device.

## Supported formats

PDF, EPUB, EPUB3, MOBI, AZW3, AZW, DJVU, FB2, FB2.ZIP, CBZ, CBR, CBT, CB7, TXT, RTF, DOC, DOCX, ODT, HTML, MHT, XPS, CHM, OPDS, and more — 34 formats in total.

## Languages

The interface and the built-in *VeliRead — User Guide & Directory* are translated into **92 languages**, and the app follows your system language. Offline TTS voices depend on the speech engine and voice packs installed on your device.

## Privacy by design

- No ads, no advertising SDK, no advertising ID permission
- No login, no account, no cloud lock-in
- No analytics, telemetry, or crash-reporting SDKs
- No servers of our own: books, notes, bookmarks and reading progress stay in local storage
- Network access is used only for actions you initiate (OPDS catalogues, dictionary lookups, downloads)

See [PRIVACY.md](PRIVACY.md).

## Building from source

Requirements: JDK 21, Android SDK (compileSdk 37, targetSdk 36, minSdk 24), Gradle 9.7.1 via the bundled wrapper.

The `arm64-v8a` native libraries (MuPDF 1.28.5 and friends, 16 KB page aligned) ship in `app/src/main/jniLibs/arm64-v8a/`. To rebuild them for all four ABIs:

```bash
bash Builder/link_to_mupdf_1.28.5.sh
```

Build the app:

```bash
./gradlew :app:assembleProDebug     # installable debug APK
./gradlew :app:bundleProRelease     # AAB for Google Play
```

Release signing reads `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` from Gradle properties (for example `~/.gradle/gradle.properties`). Never commit a keystore — `*.jks` and `*.keystore` are ignored.

Only the `pro` flavour (`cc.omnishelf.reader`) is published to Google Play. Other flavours in `app/build.gradle` are development builds under their own application IDs.

## License

VeliRead is free software under the **GNU Affero General Public License v3.0 (AGPL-3.0)**, because it links MuPDF, which Artifex licenses under AGPLv3 or a commercial licence. VeliRead is an independent fork of [Librera Reader](https://github.com/foobnix/LibreraReader) (GPLv3) and is not affiliated with or endorsed by its author.

- [LICENSE](LICENSE) — AGPLv3
- [NOTICE.md](NOTICE.md) — attribution and statement of changes
- [LICENSE-GPL-3.0.txt](LICENSE-GPL-3.0.txt) — GPLv3
