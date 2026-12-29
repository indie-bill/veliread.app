# VeliRead — Open-Source Offline EPUB, PDF, DJVU & CBZ Reader for Android

[![License: AGPL v3](https://img.shields.io/badge/License-AGPLv3-8E2B21.svg)](https://www.gnu.org/licenses/agpl-3.0)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-2E4A3E.svg)](https://play.google.com/store/apps/details?id=cc.omnishelf.reader)
[![Formats: 34](https://img.shields.io/badge/Formats-34-1B2A4A.svg)](https://veliread.com)
[![Zero Tracking](https://img.shields.io/badge/Ads%20%7C%20IAP%20%7C%20Trackers-0-success.svg)](https://veliread.com)

**VeliRead** (2.3.1, versionCode 16) is a free, offline-first ebook and document reader for Android phones, tablets, and E-Ink devices. It opens **34 file formats** in one unified library — with offline reading aloud in **92 languages**, high-definition offline neural voices, scanned-PDF de-greying, two-column sequential reading order, three-tier paper-tone eye care, and print-inspired quote cards.

There are **0 ads**, **0 in-app purchases**, **0 accounts**, and **0 analytics or tracking SDKs**. We run no servers: your library and reading progress never leave your device.

- **Website**: [veliread.com](https://veliread.com)
- **Google Play**: [Install VeliRead on Google Play](https://play.google.com/store/apps/details?id=cc.omnishelf.reader&referrer=utm_source%3Dgithub%26utm_medium%3Dreadme%26utm_campaign%3Drepo)
- **Source code & Releases**: [github.com/indie-bill/veliread.app](https://github.com/indie-bill/veliread.app) · [GitHub Releases](https://github.com/indie-bill/veliread.app/releases) · [SHA-256 Checksums](https://veliread.com/apk/)

---

## Why VeliRead Exists

1. **Unified Shelf Across 34 Formats**
   - **Reflowable ebooks**: `EPUB`, `MOBI`, `AZW3`, `AZW4`, `FB2`, `PDB`, `PRC`
   - **Fixed-layout & academic papers**: `PDF`, `DJVU`, `XPS` (scanned-PDF de-greying, two-column sequential reading order, canonical citation page numbers)
   - **Comics & manga**: `CBZ`, `CBR`, `CBT`
   - **Office & plain text**: `DOCX` (Android 8+), `DOC`, `ODT`, `RTF`, `Markdown`, `TXT`, `HTML`, `XHTML`, `MHT`, `ZIP`
2. **Three-Tier Paper-Tone Eye Care**
   - Warm paper/sepia and circadian-calibrated eye-care tones, true-black OLED night theme, and greyscale-calibrated highlights so they never turn muddy or vanish on E-Ink displays. Volume-key page turns and ergonomic one-handed tap zones.
3. **Offline Reading Aloud in 92 Languages + High-Definition Offline Voices**
   - Uses your device's built-in TTS engine with zero-background-noise audio mastering in **92 languages**, completely offline and with the screen off or via Bluetooth media controls.
   - Optional broadcast-grade offline neural voices (`vits-piper-zh_CN-xiao_ya-medium`, MIT; `kokoro-int8-multi-lang-v1_1`, Apache-2.0) are downloaded on demand from official `k2-fsa/sherpa-onnx` releases — **no model weights are bundled** in the APK/AAB.
4. **Ten Collector-Grade Quote Cards & Audio Quote Videos (100% On-Device)**
   - Long-press any passage and export a `1080×1440` typography-grade quote card across **10 layouts**, or render a **1080×1920 H.264 audio quote video** with narration — nothing is uploaded to any server.
5. **Full-Library Offline Search & Knowledge Workflow**
   - SQLite FTS5 full-text search across the entire library with CJK bigram tokenization; **SM-2 spaced repetition** with Obsidian-compatible **Markdown** and **Anki TSV** export; **70-day reading heatmap** for your reading history.
6. **Self-Hosted OPDS & Local Folders**
   - First-class OPDS client for **Calibre-Web**, **Kavita**, **Komga**, **Nextcloud**, **Standard Ebooks**, and **Project Gutenberg**, alongside direct local folder & SD card scanning.

---

## Verifiable Privacy ("Five Zeros")

| Promise | How to Verify |
| :--- | :--- |
| **0 Ads** | No AdMob or ad-network SDKs; no `com.google.android.gms.permission.AD_ID` in `AndroidManifest.xml`. |
| **0 In-App Purchases** | No `com.android.vending.BILLING` permission; nothing locked behind a Pro tier. |
| **0 Accounts** | No sign-in screen, no user database, no cloud lock-in. |
| **0 Trackers** | Zero analytics, telemetry, or crash-reporting SDKs. Pure-FOSS `fdroid` flavor (`VeliRead-*-foss-arm64.apk`) compiles against `src/noGms/java` with zero proprietary libraries. |
| **0 Cost** | Licensed under **GNU AGPL-3.0** — free for personal, academic, library, and commercial use. |

---

## Tracking Updates with Obtainium (De-Googled Android)

Add `https://github.com/indie-bill/veliread.app` in [Obtainium](https://github.com/ImranR98/Obtainium) with APK filter regex `VeliRead-.*-foss-arm64\.apk$` to receive pure-FOSS signed updates directly from GitHub Releases.

---

## Building from Source

```bash
# Pure-FOSS build (zero GMS / Play libraries):
./gradlew :app:assembleFdroidRelease

# Google Play store bundle:
./gradlew :app:bundleProRelease
```

The build uses JDK 21 and MuPDF 1.28.5 (16 KB page-aligned native libraries). See [docs/CI-BUILD.md](docs/CI-BUILD.md) and [NOTICE.md](NOTICE.md) for native build details and third-party disclosures.

---

## Attribution & License

VeliRead is an independent fork of the open-source [Librera Reader](https://github.com/foobnix/LibreraReader) project by **Ivan Ivanenko (foobnix) and contributors**, originally licensed under the GNU General Public License v3.0 or later. VeliRead is not affiliated with, endorsed by, sponsored by, or approved by the upstream author. The original upstream notice is preserved verbatim in [`LICENSE-LIBRERA-NOTICE.txt`](LICENSE-LIBRERA-NOTICE.txt).

VeliRead is published under the **GNU Affero General Public License v3.0 (AGPL-3.0)**. Because MuPDF is used under the AGPLv3, the complete corresponding source of every published build is available at [github.com/indie-bill/veliread.app](https://github.com/indie-bill/veliread.app), in accordance with GPLv3 §6(d). See [`LICENSE`](LICENSE), [`LICENSE-GPL-3.0.txt`](LICENSE-GPL-3.0.txt), [`NOTICE.md`](NOTICE.md) and [`CHANGES.md`](CHANGES.md) for full license texts, modification statements and warranty disclaimer.
