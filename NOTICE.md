# NOTICE

VeliRead is a modified version of **Librera Reader**.

| | |
|---|---|
| Upstream project | [LibreraReader](https://github.com/foobnix/LibreraReader) |
| Upstream author | Ivan Ivanenko (foobnix) and contributors |
| Upstream license | GNU General Public License v3.0 or later |
| Base revision | master snapshot, 2026-11-07 (`f043c00`) |
| First modified | 2026-11-07 |

**VeliRead is not the official Librera app.** It is not affiliated with, endorsed by,
sponsored by, or approved by Librera's author. "Librera" is the trademark of its
respective owner; this project does not use that name, icon, or visual identity.

---

## Statement of changes (GPLv3 §5(a))

The following substantive modifications have been made to the upstream work.
Each release appends to this list — see [CHANGES.md](CHANGES.md) for the dated log.

| # | Change | Scope |
|---|---|---|
| 1 | Renamed the application to VeliRead; new launcher icon and adaptive icon | `res/values*/`, `res/mipmap-*`, `res/drawable/` |
| 2 | Changed `applicationId` to `cc.omnishelf.reader`; new URL scheme `omnishelf` | `app/build.gradle`, `AndroidManifest.xml` |
| 3 | Removed the google-services Gradle plugin (no Firebase or Google OAuth in this build) | `app/build.gradle` |
| 4 | Replaced the undefined `pro_appGdriveKey` placeholder with an empty value | `app/build.gradle` |
| 5 | Removed advertising meta-data from the manifest | `AndroidManifest.xml` |
| 6 | Removed the Google Drive entry from the library panel (cloud sync is not offered) | `PrefFragment2.java` |
| 7 | Replaced the notification icon and removed `LibreraX` cross-promotion links | `res/drawable/`, `res/values*/` |
| 8 | Replaced all upstream website, store, and contact links with own equivalents | `res/values*/`, `res/layout*/`, `*.java` |
| 9 | Replaced the privacy policy, README, and project documentation | repository root |

This list is a summary of the **first** release. Later releases add rows.

---

## Third-party components

VeliRead includes third-party software, most notably:

- **MuPDF** — Copyright © Artifex Software, Inc. Dual-licensed under the
  [GNU AGPLv3](https://www.gnu.org/licenses/agpl-3.0.html) or a commercial license.
  This project uses the AGPLv3 option. MuPDF is compiled from source at build time;
  see `Builder/link_to_mupdf_1.28.5.sh`.
- **PDFium** (`io.legere:pdfiumandroid`) — BSD-style license.
- **DjVuLibre**, **libmobi**, **antiword**, **libarchive**, **libwebp**, **LAME** —
  see the individual `Builder/jni/*/Android.mk` for versions and licenses.

Because MuPDF is used under the AGPLv3, **the entire application is distributed under
the AGPLv3**, and the complete corresponding source is published with every release.

---

## Source code

Complete corresponding source for every published build:

**https://github.com/indie-bill/veliread.app**

Under GPLv3 §6(d), anyone who receives a binary of this application is entitled to
obtain the corresponding source from the same place, at no further charge.

---

## License

- Full AGPLv3 text: [LICENSE](LICENSE)
- Full GPLv3 text: [LICENSE-GPL-3.0.txt](LICENSE-GPL-3.0.txt)
- Original upstream notice, preserved verbatim: [LICENSE-LIBRERA-NOTICE.txt](LICENSE-LIBRERA-NOTICE.txt)

## No warranty

```
This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.
```

## VeliRead 2.3.1 Open-Source Module Disclosures

- **Offline Neural TTS & On-Demand Voice Catalog (`com.foobnix.veliread.tts`)**: On-device neural speech via `k2-fsa/sherpa-onnx` (Apache-2.0), with optional voices downloaded on demand from the official `k2-fsa/sherpa-onnx` GitHub Releases — `vits-piper-zh_CN-xiao_ya-medium` (MIT) and `kokoro-int8-multi-lang-v1_1` (Apache-2.0), plus optional Piper voices under CC0 / CC-BY-4.0. A zero-background-noise system TTS mastering path is included. **No model weights are bundled in the APK/AAB.**
- **Circadian Colorimetry & Optical PDF Enhancement (`com.foobnix.veliread.visual`)**: Clean-room implementation using standard Android `ColorMatrix` and `Spannable` APIs, including scanned-PDF de-greying and two-column sequential reading order.
- **Knowledge Export & SM-2 Review (`com.foobnix.veliread.knowledge`)**: Clean-room Obsidian-compatible Markdown (YAML frontmatter), Anki UTF-8 TSV/`.apkg` archive export, and SuperMemo-2 scheduling algorithm.
- **Full-Library FTS5 Search (`com.foobnix.veliread.search`)**: Uses Android built-in SQLite FTS5 (`unicode61`) with clean-room CJK bigram tokenization and `WorkManager` charging-only scheduling.
- **Quote Cards & Video Export (`com.foobnix.veliread.share`)**: Ten typography-grade quote card templates and clean-room on-device 1080×1920 H.264 MP4 audio-quote video rendering via Android native `Canvas`, `MediaCodec`, `MediaMuxer` and `AudioTrack`.
