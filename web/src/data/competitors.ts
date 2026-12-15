/**
 * Comparison content. Every competitor fact here was read from the vendor's own site or
 * store listing in December 2026. Where a competitor is ahead, the row says so — a
 * comparison page that only flatters us is worth nothing to a reader deciding what to
 * install.
 */

export interface Row {
  label: string;
  omni: string;
  other: string;
  edge?: 'omni' | 'other' | 'tie';
}

export interface Competitor {
  slug: string;
  name: string;
  url: string;
  /** One line for the hub card. */
  summary: string;
  h1: string;
  title: string;
  description: string;
  lead: string;
  rows: Row[];
  /** Honest list: what the other app does better. */
  theirEdge: string[];
  /** What we do better. */
  ourEdge: string[];
  sections: { h: string; p: string[] }[];
  faqs: { q: string; a: string }[];
  /** Order on the hub page. */
  weight: number;
}

const OMNI = {
  price: 'Free. No paid tier, no subscription, no in-app purchase',
  ads: 'None',
  iap: 'None — there is nothing to buy inside the app',
  account: 'Not required, ever',
  offline: 'Yes — reading, search, highlights and speech all work with the radio off',
  formats: '34 extensions (PDF, EPUB, MOBI, AZW3, FB2, DJVU, CBZ, CBR, DOCX…)',
  platforms: 'Android 7.0 and newer',
  sync: 'Not offered — books and progress stay on the device',
  tts: 'Built in, offline, 55 languages, keeps reading with the screen off',
  share: 'Quote cards with five layouts, plus save/share images',
  source: 'AGPL-3.0, full source on GitHub',
  tracking: 'None in the app; the site runs no analytics script',
  install: 'Google Play, or the signed APK from GitHub Releases',
};

export const competitors: Competitor[] = [
  {
    slug: 'readera',
    name: 'ReadEra',
    url: 'https://readera.org/',
    weight: 1,
    summary: 'The closest match on price and privacy. The difference is what happens to your library.',
    h1: 'OmniShelf vs ReadEra: two free readers, two different bets',
    title: 'OmniShelf vs ReadEra — free, no ads, open source | OmniShelf',
    description:
      'ReadEra is free with no ads and no account. OmniShelf is free with no ads, no account, no in-app purchases and open source. A factual comparison of formats, speech, sync and privacy.',
    lead:
      'ReadEra and OmniShelf agree on the important things: no ads, no account, no subscription. They disagree on one question — how much of the reader you are allowed to own.',
    rows: [
      { label: 'Price', omni: OMNI.price, other: 'Free; Premium is a one-off purchase', edge: 'omni' },
      { label: 'Ads', omni: OMNI.ads, other: 'None', edge: 'tie' },
      { label: 'In-app purchases', omni: OMNI.iap, other: 'Premium unlock', edge: 'omni' },
      { label: 'Account', omni: OMNI.account, other: 'Not required', edge: 'tie' },
      { label: 'Formats', omni: OMNI.formats, other: 'EPUB, PDF, MOBI, AZW3, FB2, DJVU, DOCX, ODT, CBZ, CBR, TXT', edge: 'tie' },
      { label: 'Office documents', omni: 'DOC, DOCX, ODT, RTF on Android 8+', other: 'DOC, DOCX, ODT, RTF', edge: 'tie' },
      { label: 'Offline', omni: OMNI.offline, other: 'Yes', edge: 'tie' },
      { label: 'Text-to-speech', omni: OMNI.tts, other: 'Device voice; background playback in Premium', edge: 'omni' },
      { label: 'Cross-device sync', omni: OMNI.sync, other: 'Not in the free app; Premium adds Drive backup', edge: 'tie' },
      { label: 'Quote cards', omni: OMNI.share, other: 'Copy and share text', edge: 'omni' },
      { label: 'Source code', omni: OMNI.source, other: 'Closed source', edge: 'omni' },
      { label: 'Tracking', omni: OMNI.tracking, other: 'Not documented on its site', edge: 'omni' },
      { label: 'Platforms', omni: OMNI.platforms, other: 'Android and iOS', edge: 'other' },
    ],
    theirEdge: [
      'An iOS version, which we do not have.',
      'A kids mode with parental control and a simplified library.',
      'A library the vendor says was tested against 500,000 documents — a real stress-test claim.',
      'DOCX, DOC and ODT rendering that has had more years of real-world files through it.',
    ],
    ourEdge: [
      'No in-app purchase at all. There is no Premium tier to be nudged toward.',
      'Text-to-speech is in the free app, works offline, and keeps reading with the screen off.',
      'Quote cards: five layouts, exported as an image with the passage, the date and a small credit.',
      'The whole reader is AGPL-3.0 source on GitHub. You can read what it does, or build it yourself.',
      'No account and nothing to sign into, so there is no server that could ever hold your reading history.',
    ],
    sections: [
      {
        h: 'Both are free. Only one can stay free forever.',
        p: [
          'ReadEra keeps the lights on with a one-off Premium unlock. That is a fair model, and a rare one — most readers in this category either show ads or sell a subscription. But it means the free build is a product tier, with features deliberately held back: background playback, custom fonts, Drive backup.',
          'OmniShelf has no tier above it. There is no purchase flow in the app, no licence check, no "upgrade" button, and no plan for one. The build on Google Play is the whole product. That is not generosity — it is a smaller business model, and it is the reason the app will never need to interrupt your reading.',
        ],
      },
      {
        h: 'What happens to your library',
        p: [
          'Both apps read files from your device. The difference appears when you upgrade your phone or open a second device: ReadEra keeps progress locally unless you buy Premium and enable Drive backup; OmniShelf keeps it locally, full stop, and says so on the tin.',
          'We treat that as a feature rather than a gap. A reader that never has an account cannot leak one, and a book that never leaves the phone cannot be scanned, profiled or served an ad against. If you want your library on four devices, a sync-first reader is the right tool — and we will tell you so.',
        ],
      },
      {
        h: 'Formats: the same list, different weak spots',
        p: [
          'Both open PDF, EPUB, MOBI, AZW3, FB2, DJVU, DOCX and comic archives. ReadEra is stronger on Word documents; OmniShelf carries the Kindle family wider — AZW, AZW3, AZW4, PDB and PRC through one parser — and adds XPS and CBT.',
          'Neither app opens DRM-protected books. Adobe DRM and Kindle DRM are absent from both, and any page that claims otherwise is selling you something.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Is OmniShelf really free with no in-app purchases?',
        a: 'Yes. There is no paid tier, no subscription and no purchase flow inside the app. The Play listing is the complete product.',
      },
      {
        q: 'Does OmniShelf sync between devices?',
        a: 'No. Books and reading progress stay on the device. There is no account, so there is no server to sync through. If cross-device sync is a requirement, ReadEra Premium or Koodo Reader are better fits.',
      },
      {
        q: 'Can OmniShelf open the same files as ReadEra?',
        a: 'For EPUB, PDF, MOBI, AZW3, FB2, DJVU, DOCX and comic archives, yes. OmniShelf also opens XPS, CBT, AZW4, PDB and PRC; ReadEra is the stronger choice for complex Word documents.',
      },
    ],
  },
  {
    slug: 'moon-reader',
    name: 'Moon+ Reader',
    url: 'https://www.moondownload.com/',
    weight: 2,
    summary: 'Fifteen years of settings. If you want to tune every margin, it still wins — and it shows ads to pay for that.',
    h1: 'OmniShelf vs Moon+ Reader: fewer switches, no ads',
    title: 'OmniShelf vs Moon+ Reader — no ads, no Pro unlock | OmniShelf',
    description:
      'Moon+ Reader is the most configurable Android reader, with ads in the free build and an $11.99 Pro unlock. OmniShelf is free, ad-free, with no in-app purchase and open source. An honest comparison.',
    lead:
      'Moon+ Reader has been tuned by fifteen years of readers who wanted one more switch. OmniShelf is the opposite bet: fewer switches, nothing to buy, and no advertising in the reading view.',
    rows: [
      { label: 'Price', omni: OMNI.price, other: 'Free with ads; Pro is a one-off purchase', edge: 'omni' },
      { label: 'Ads', omni: OMNI.ads, other: 'Yes, in the free build', edge: 'omni' },
      { label: 'In-app purchases', omni: OMNI.iap, other: 'Pro unlock', edge: 'omni' },
      { label: 'Account', omni: OMNI.account, other: 'Optional, for cloud sync', edge: 'omni' },
      { label: 'Formats', omni: OMNI.formats, other: '20+ formats', edge: 'omni' },
      { label: 'Offline', omni: OMNI.offline, other: 'Yes', edge: 'tie' },
      { label: 'Text-to-speech', omni: OMNI.tts, other: 'Pro only', edge: 'omni' },
      { label: 'Cross-device sync', omni: OMNI.sync, other: 'Cloud, Dropbox and WebDAV', edge: 'other' },
      { label: 'OPDS catalogues', omni: 'Yes', other: 'Yes', edge: 'tie' },
      { label: 'Customisation', omni: 'Themes, margins, hyphenation, tap zones, page animation', other: 'The deepest set of options in the category', edge: 'other' },
      { label: 'Source code', omni: OMNI.source, other: 'Closed source', edge: 'omni' },
      { label: 'Tracking', omni: OMNI.tracking, other: 'Ad SDK in the free build', edge: 'omni' },
    ],
    theirEdge: [
      'Customisation depth that nothing else on Android matches: auto-scroll, reading ruler, per-book overrides, gesture mapping.',
      'Cloud, Dropbox and WebDAV sync, so a library follows you across devices.',
      'Reading statistics and a long-standing OPDS implementation.',
    ],
    ourEdge: [
      'No advertising, in the reading view or anywhere else. The free app is the whole app.',
      'Text-to-speech included, offline, 55 languages, screen off.',
      'No account and no purchase flow, so nothing to sign into and nothing to unlock.',
      'Open source under AGPL-3.0 — the reading engine can be audited or rebuilt.',
      'Quote cards, which turn a passage into a shareable image in five layouts.',
    ],
    sections: [
      {
        h: 'The free version is the product here',
        p: [
          'Moon+ Reader funds itself the traditional way: ads in the free build, and a Pro purchase that removes them and adds read-aloud, statistics and themes. It is a fair trade, and it has kept the app alive for fifteen years.',
          'OmniShelf does not have that trade because it does not have that business. There are no ad slots, no SDKs, no Pro unlock. When we say the app has no in-app purchases, we mean the manifest has no billing permission — not that the button is hidden.',
        ],
      },
      {
        h: 'Fewer settings, on purpose',
        p: [
          'Moon+ Reader can be tuned until the page is exactly yours; that is genuinely valuable if tuning is part of why you read. OmniShelf ships a smaller set — themes, margins, hyphenation, tap zones, page animation, per-book memory — and spends the effort instead on things that break: a malformed EPUB, a scanned PDF, a TTS service that dies when the screen turns off.',
          'If you want the deepest control panel on Android, install Moon+ Reader. If you want to open a file and read it without configuring anything or seeing an ad, that is what we optimised for.',
        ],
      },
      {
        h: 'Sync is the trade we made',
        p: [
          'Moon+ Reader syncs through a cloud account. OmniShelf does not sync at all, because syncing requires an identity and a server, and we decided against both. That is a real limitation, stated on the download page rather than buried.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does OmniShelf show ads like the free Moon+ Reader?',
        a: 'No. There is no advertising code in OmniShelf at all, and no ad SDK, so there is nothing to remove with a purchase.',
      },
      {
        q: 'Is read-aloud free in OmniShelf?',
        a: 'Yes. Text-to-speech is part of the free app, works offline with the device voice, and keeps reading when the screen is off. Moon+ Reader reserves read-aloud for Pro.',
      },
      {
        q: 'Which is better for a very large library?',
        a: 'Both handle large libraries. Moon+ Reader adds cloud sync and statistics; OmniShelf keeps everything on the device and indexes folders you point it at, including OPDS catalogues.',
      },
    ],
  },
  {
    slug: 'librera',
    name: 'Librera',
    url: 'https://librera.mobi/',
    weight: 3,
    summary: 'The other open-source Android reader. Free build carries ads; ours carries none.',
    h1: 'OmniShelf vs Librera: two open-source readers, one without ads',
    title: 'OmniShelf vs Librera — open source, no ads | OmniShelf',
    description:
      'Librera is free and open source with ads in the free build and a paid PRO version. OmniShelf is free, ad-free, without in-app purchases, and AGPL-3.0. Formats, speech, sync and privacy compared.',
    lead:
      'Both are open source, both read almost anything, both live outside the usual store economics. The difference is the build you get for nothing.',
    rows: [
      { label: 'Price', omni: OMNI.price, other: 'Free; PRO is a one-off purchase', edge: 'omni' },
      { label: 'Ads', omni: OMNI.ads, other: 'Yes, in the free build', edge: 'omni' },
      { label: 'In-app purchases', omni: OMNI.iap, other: 'PRO unlock', edge: 'omni' },
      { label: 'Source code', omni: OMNI.source, other: 'Open source', edge: 'tie' },
      { label: 'Distribution', omni: 'Google Play and GitHub Releases', other: 'Google Play and F-Droid', edge: 'other' },
      { label: 'Formats', omni: OMNI.formats, other: 'EPUB, PDF, MOBI, DJVU, FB2, DOC, DOCX, ODT, RTF, CBZ, CBR', edge: 'tie' },
      { label: 'Text-to-speech', omni: OMNI.tts, other: 'Any installed TTS engine, in the free build', edge: 'tie' },
      { label: 'Cross-device sync', omni: OMNI.sync, other: 'PRO adds sync', edge: 'tie' },
      { label: 'Account', omni: OMNI.account, other: 'Not required', edge: 'tie' },
      { label: 'Quote cards', omni: OMNI.share, other: 'Copy and share text', edge: 'omni' },
      { label: 'Tracking', omni: OMNI.tracking, other: 'Ad SDK in the free build', edge: 'omni' },
    ],
    theirEdge: [
      'F-Droid distribution, which matters if you avoid Google services entirely.',
      'Any installed TTS engine in the free build, including engines we do not bundle against.',
      'A wider set of document formats out of the box, including older Office files.',
    ],
    ourEdge: [
      'No ads and no ad SDK in the build you download for free.',
      'No in-app purchase, so no PRO tier to compare against.',
      'Quote cards with five layouts and image export.',
      'Built against a current Android target with the 16 KB page-size change handled, so it keeps working on new devices.',
    ],
    sections: [
      {
        h: 'The free build is the whole argument',
        p: [
          'Librera is a serious reader with a long history, and its free build is genuinely capable — but it carries advertising, and the PRO unlock exists to remove it. That is a normal arrangement. It is also the arrangement we deliberately avoided: there is no ad slot in OmniShelf to sell, so there is nothing a purchase could improve.',
          'Both projects publish their source. Ours is AGPL-3.0; if a future maintainer adds telemetry, anyone can see it in the diff and build without it.',
        ],
      },
      {
        h: 'Where Librera is the better install',
        p: [
          'If you run a de-Googled phone and install from F-Droid only, Librera is available there today. If you depend on an unusual TTS engine or on opening old .doc files, it is the safer pick. We would rather say that than have you install ours, find the gap and leave.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Is OmniShelf open source like Librera?',
        a: 'Yes, under AGPL-3.0. The full source, including the native PDF and DJVU libraries it links against, is on GitHub.',
      },
      {
        q: 'Does OmniShelf work without Google Play?',
        a: 'Yes. Signed APKs are published on GitHub Releases, so the app can be installed on a device with no Play Store and no Google account.',
      },
    ],
  },
  {
    slug: 'koreader',
    name: 'KOReader',
    url: 'https://koreader.com/',
    weight: 4,
    summary: 'The best typesetting engine in the field. Also the hardest to install, and not on Google Play.',
    h1: 'OmniShelf vs KOReader: typesetting versus a normal install',
    title: 'OmniShelf vs KOReader — Android reader comparison | OmniShelf',
    description:
      'KOReader is free, open source and built for e-ink, with the deepest typesetting engine available — but it is not on Google Play. OmniShelf is free, ad-free, open source and installs from Play or a signed APK.',
    lead:
      'KOReader is what happens when engineers who care about typography build a reader for themselves. OmniShelf is what happens when the same care goes into a reader your parents can install.',
    rows: [
      { label: 'Price', omni: OMNI.price, other: 'Free, open source', edge: 'tie' },
      { label: 'Ads', omni: OMNI.ads, other: 'None', edge: 'tie' },
      { label: 'Source code', omni: OMNI.source, other: 'Open source', edge: 'tie' },
      { label: 'Install', omni: OMNI.install, other: 'F-Droid or GitHub; not on Google Play', edge: 'omni' },
      { label: 'Platforms', omni: OMNI.platforms, other: 'Android, Linux, Kindle, Kobo, PocketBook', edge: 'other' },
      { label: 'Typesetting', omni: 'Hyphenation, margins, themes, per-book memory', other: 'The most complete engine in the category, including per-book style tweaks', edge: 'other' },
      { label: 'PDF handling', omni: 'Page and scroll modes, crop, zoom, text selection', other: 'Reflow of scanned PDFs, column mode, contrast adjustment', edge: 'other' },
      { label: 'Text-to-speech', omni: OMNI.tts, other: 'Not its focus', edge: 'omni' },
      { label: 'Quote cards', omni: OMNI.share, other: 'Highlight export to Markdown and Readwise', edge: 'tie' },
      { label: 'Sync', omni: OMNI.sync, other: 'Self-hosted progress sync server', edge: 'other' },
      { label: 'Interface', omni: 'Touch-first, five tabs', other: 'Tool-like, built for e-ink buttons', edge: 'omni' },
    ],
    theirEdge: [
      'Typesetting that respects a book’s own CSS and lets you override it per book — nothing else on Android comes close.',
      'Scanned-PDF reflow, margin cropping and column mode, which turn unreadable scans into readable text.',
      'Runs on Kindle, Kobo and PocketBook, not just Android.',
      'Highlight export to Markdown and Readwise for people who live in their notes.',
    ],
    ourEdge: [
      'Installs in two taps from Google Play, or from a signed APK, with no jailbreak and no file copying.',
      'Text-to-speech that is a first-class feature rather than an afterthought.',
      'Quote cards: a passage becomes a shareable image in five layouts.',
      'A touch interface built for a phone, not a device with a five-way button.',
    ],
    sections: [
      {
        h: 'Two different readers, honestly',
        p: [
          'KOReader is the reference implementation for reflowable text on e-ink. If you own a Boox or a Kobo and you care how a page is set, it is the right answer and we are not going to pretend otherwise.',
          'OmniShelf targets the phone in your pocket: a normal Play install, a touch interface, offline speech, and no configuration before the first page. It is a narrower product, deliberately.',
        ],
      },
      {
        h: 'Where we overlap, and where we do not',
        p: [
          'Both are free, both are open source, both open PDF, EPUB, DJVU, FB2 and comic archives without an account. KOReader wins on typesetting depth and PDF reflow; OmniShelf wins on installation, speech and sharing. Neither syncs without a server you own — KOReader lets you run one, we simply do not sync.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Is OmniShelf as customisable as KOReader?',
        a: 'No. KOReader exposes per-book style overrides and a reflow engine for scanned PDFs that OmniShelf does not have. If typography is your reason for choosing a reader, KOReader is the stronger tool.',
      },
      {
        q: 'Can I install OmniShelf without Google Play?',
        a: 'Yes — signed APKs are on GitHub Releases, and the app has no Play Services dependency for reading, speech or the library.',
      },
    ],
  },
  {
    slug: 'koodo-reader',
    name: 'Koodo Reader',
    url: 'https://koodoreader.com/',
    weight: 5,
    summary: 'Best cross-platform open-source option. It syncs through your cloud; we do not sync at all.',
    h1: 'OmniShelf vs Koodo Reader: cross-platform sync versus a phone-only reader',
    title: 'OmniShelf vs Koodo Reader — Android reader comparison | OmniShelf',
    description:
      'Koodo Reader is free, open source and cross-platform, with sync through OneDrive, Google Drive, Dropbox and WebDAV. OmniShelf is Android-only, with no account and no sync. Compare formats, speech and privacy.',
    lead:
      'Koodo Reader is the open-source reader for people who read on four devices. OmniShelf is the one for people who want one phone, no account, and nothing leaving it.',
    rows: [
      { label: 'Price', omni: OMNI.price, other: 'Free, open source', edge: 'tie' },
      { label: 'Ads', omni: OMNI.ads, other: 'None', edge: 'tie' },
      { label: 'Source code', omni: OMNI.source, other: 'AGPL-3.0', edge: 'tie' },
      { label: 'Platforms', omni: OMNI.platforms, other: 'Windows, macOS, Linux, Android, iOS, web', edge: 'other' },
      { label: 'Sync', omni: OMNI.sync, other: 'OneDrive, Google Drive, Dropbox, WebDAV, S3 and more', edge: 'other' },
      { label: 'Account', omni: OMNI.account, other: 'Needed for cloud sync', edge: 'omni' },
      { label: 'Formats', omni: OMNI.formats, other: '30+ formats', edge: 'tie' },
      { label: 'Text-to-speech', omni: OMNI.tts, other: 'Yes', edge: 'tie' },
      { label: 'Quote cards', omni: OMNI.share, other: 'Notes and highlights; no image cards', edge: 'omni' },
      { label: 'Footprint', omni: 'About 20 MB, phone only', other: 'Desktop-class app; the web build needs a browser tab', edge: 'omni' },
      { label: 'Tracking', omni: OMNI.tracking, other: 'None documented in the app', edge: 'tie' },
    ],
    theirEdge: [
      'Real cross-platform coverage including desktop and web.',
      'Sync through whichever cloud you already pay for, including self-hosted WebDAV.',
      'Library management built for people with thousands of files.',
    ],
    ourEdge: [
      'No account, therefore no credentials to store and no server holding your library.',
      'A phone-first interface rather than a desktop app squeezed onto a screen.',
      'Offline speech with the screen off, in 55 languages, in the free build.',
      'Quote cards: five layouts, exported as images with a small credit.',
    ],
    sections: [
      {
        h: 'Sync is the whole difference',
        p: [
          'Koodo Reader’s pitch is continuity: start on a laptop, continue on a phone, keep highlights in one place. It does that well, and it does it without a subscription.',
          'OmniShelf gives that up. There is no account, no cloud connector, no OAuth screen. The trade is blunt: you lose continuity between devices and you gain a reader with no identity attached to it. For one phone and one library, nothing is missing; for two devices, Koodo is the better answer.',
        ],
      },
      {
        h: 'Both are AGPL — read the diff',
        p: [
          'Both projects publish source under AGPL-3.0. That is the strongest guarantee either of us can give: if a future build starts collecting something, the change is visible in a commit, and anyone can build the previous version.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does OmniShelf have a desktop or web version?',
        a: 'No. It is an Android app only. Koodo Reader covers Windows, macOS, Linux and the web.',
      },
      {
        q: 'Which is better for syncing highlights between phone and laptop?',
        a: 'Koodo Reader, without question. OmniShelf keeps highlights on the device and exports them as quote cards or text.',
      },
    ],
  },
  {
    slug: 'readest',
    name: 'Readest',
    url: 'https://readest.com/',
    weight: 6,
    summary: 'The best-looking open-source reader. Built for deep reading on many devices; ours is built for one phone.',
    h1: 'OmniShelf vs Readest: two open-source readers, two ideas of depth',
    title: 'OmniShelf vs Readest — open-source Android reader comparison | OmniShelf',
    description:
      'Readest is a free, open-source, cross-platform reader with parallel reading, DeepL translation and cloud sync. OmniShelf is Android-only, ad-free, without an account. Formats, speech and privacy compared.',
    lead:
      'Readest is the most thoughtfully designed open-source reader of the last two years. OmniShelf is older-fashioned about one thing: it thinks a reader should be a local file viewer with good typography and nothing behind it.',
    rows: [
      { label: 'Price', omni: OMNI.price, other: 'Free, open source', edge: 'tie' },
      { label: 'Ads', omni: OMNI.ads, other: 'None', edge: 'tie' },
      { label: 'Source code', omni: OMNI.source, other: 'Open source', edge: 'tie' },
      { label: 'Platforms', omni: OMNI.platforms, other: 'macOS, Windows, Linux, Android, iOS, web', edge: 'other' },
      { label: 'Signature feature', omni: 'Quote cards, offline speech, format breadth', other: 'Parallel read, DeepL translation, X-Ray lookup', edge: 'other' },
      { label: 'Sync', omni: OMNI.sync, other: 'Cloud sync of progress, highlights and notes', edge: 'other' },
      { label: 'Account', omni: OMNI.account, other: 'Optional, needed for sync', edge: 'omni' },
      { label: 'Formats', omni: OMNI.formats, other: 'EPUB and PDF as first-class; other formats narrower', edge: 'omni' },
      { label: 'Text-to-speech', omni: OMNI.tts, other: 'Yes, AI voices', edge: 'tie' },
      { label: 'Install size', omni: 'About 20 MB', other: 'Larger, with a web runtime', edge: 'omni' },
    ],
    theirEdge: [
      'Parallel read: two books side by side, scrolled in step — genuinely useful for translation or research.',
      'Built-in DeepL translation and Wikipedia lookup without leaving the page.',
      'Sync across desktop, mobile and web.',
      'A design sensibility that makes reading feel considered.',
    ],
    ourEdge: [
      'Format breadth: 34 extensions including DJVU, FB2, CBZ, CBR, XPS and the Kindle family.',
      'No account, and nothing to sign into for the app to work.',
      'Offline speech in the free build, with the screen off.',
      'About 20 MB, on Android 7 and newer — it runs on phones Readest’s runtime will not.',
      'Quote cards, exported as images rather than plain text.',
    ],
    sections: [
      {
        h: 'Different readers for different reading',
        p: [
          'Readest assumes you read across devices, translate as you go, and want two texts in front of you. That is a real workflow, and it is built better there than anywhere else in open source.',
          'OmniShelf assumes one phone, a folder of files, and a reader that opens a 1998 FB2 as readily as a 2026 EPUB. If your library is old, mixed and local, that assumption is worth more than a translation panel.',
        ],
      },
      {
        h: 'The privacy claim, stated precisely',
        p: [
          'Both apps are open source and neither requires an account to read a local file. The difference is what happens when you do sign in: Readest syncs your library through its service; OmniShelf has no service to sign into. We are not claiming to be more private by design — only that there is less to protect.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does OmniShelf have parallel reading or built-in translation?',
        a: 'No. It has dictionary lookup through installed apps and offline text-to-speech, but not a split-screen two-book mode or a DeepL panel. Readest is the better choice for that workflow.',
      },
      {
        q: 'Which app opens more formats?',
        a: 'OmniShelf lists 34 extensions including DJVU, FB2, CBZ, CBR, XPS and AZW/AZW3/AZW4/PDB/PRC. Readest focuses on EPUB and PDF.',
      },
    ],
  },
];

export const byWeight = [...competitors].sort((a, b) => a.weight - b.weight);
