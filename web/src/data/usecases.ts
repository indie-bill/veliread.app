/**
 * Use-case landing pages. Each one exists because a real search query does — "comic reader
 * android", "pdf reader for students", "ebook reader without account" — and because the
 * answer differs depending on what you are actually reading.
 */

export interface UseCase {
  slug: string;
  nav: string;
  h1: string;
  title: string;
  description: string;
  lead: string;
  points: string[];
  sections: { h: string; p: string[] }[];
  faqs: { q: string; a: string }[];
  related: { href: string; label: string }[];
  weight: number;
}

export const useCases: UseCase[] = [
  {
    slug: 'students',
    nav: 'Students and researchers',
    h1: 'A PDF and EPUB reader for students who work in the margins',
    title: 'PDF & EPUB reader for students — offline, no ads | OmniShelf',
    description:
      'Read course PDFs, EPUBs and scanned papers offline on Android. Highlight, annotate, jump between footnotes, and listen to a chapter on the way to class. Free, no ads, no account.',
    lead:
      'Course reading is not leisure reading. You need to mark a paragraph, find it again three weeks later, and quote it accurately — usually on a phone, usually offline.',
    points: [
      'PDF, DJVU and XPS for papers and scans; EPUB and FB2 for set texts',
      'Highlights in several colours, plus notes attached to the passage, not to a page number',
      'Footnote and endnote links that actually open, including inside academic PDFs',
      'Text-to-speech for a chapter on the walk to campus — offline, screen off',
      'Quote cards: turn a passage into an image for a seminar slide or a group chat',
      'Everything stays on the phone, which matters when the reading list is licensed to you',
    ],
    sections: [
      {
        h: 'Why offline matters more for coursework than for novels',
        p: [
          'Seminar rooms, basements, trains and campus wifi that forgets you exist. A reader that needs a network to open a file you already downloaded is a reader that fails exactly when you need it. OmniShelf never asks for the network to read, search, highlight or speak.',
          'It also never asks who you are. There is no account, so a library of licensed course material is not tied to an identity that a publisher could request.',
        ],
      },
      {
        h: 'The unglamorous parts that decide whether you keep using it',
        p: [
          'Reopening at the exact scroll position after the app was killed. A highlight list that is searchable. A table of contents that survives a badly built EPUB. These are the things that make a reader usable for study, and they are what the engineering notes on this site are mostly about.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Can I annotate a PDF for a seminar?',
        a: 'Yes: select text, highlight it, attach a note, and find it later from the bookmarks and highlights list. Annotations are stored on the device alongside the file.',
      },
      {
        q: 'Does it read scanned papers?',
        a: 'It opens scanned PDF and DJVU files with zoom, crop and page modes. It does not perform OCR or reflow a scan into text — for that, KOReader is the stronger tool.',
      },
    ],
    related: [
      { href: '/pdf-reader-android/', label: 'PDF reader for Android' },
      { href: '/offline-tts/', label: 'Offline text-to-speech' },
      { href: '/compare/koreader/', label: 'OmniShelf vs KOReader' },
    ],
    weight: 1,
  },
  {
    slug: 'comics',
    nav: 'Comics and manga',
    h1: 'A CBZ and CBR reader for Android that opens the folder you already have',
    title: 'CBZ & CBR comic reader for Android — offline, no ads | OmniShelf',
    description:
      'Read CBZ, CBR and CBT comic archives on Android with page-fit, zoom and no account. Also opens PDF comics and image folders. Free, no ads, no in-app purchases.',
    lead:
      'Comic archives are just ZIP and RAR files full of images. The reader’s job is to get out of the way: fit the page, keep the crop, remember where you stopped.',
    points: [
      'CBZ, CBR and CBT archives, opened directly — no unpacking, no conversion',
      'Page-fit and width-fit modes, with pinch zoom that stays where you left it',
      'Single-page and two-page spreads for tablets',
      'Covers pulled from the archive so the shelf looks like a shelf',
      'Also opens PDF comics and plain image folders',
      'No ads between pages, ever — the reading view has no inventory to sell',
    ],
    sections: [
      {
        h: 'Why an archive reader beats a “comic app”',
        p: [
          'Dedicated comic apps want a library, an account and often a subscription. If your comics are files you already own, you do not need any of that — you need a viewer that understands the container and gets the reading direction right.',
          'OmniShelf treats CBZ and CBR as first-class documents rather than a side feature, which is why the shelf shows real covers and the page memory works across a restart.',
        ],
      },
      {
        h: 'What it does not do',
        p: [
          'No online catalogue, no store, no reading lists shared with anyone. No DRM. If your comics come from a subscription service, this is not the app for them.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does it open CBR files?',
        a: 'Yes, CBR and CBZ both — they are RAR and ZIP archives of images, and the reader opens them without unpacking.',
      },
      {
        q: 'Can I read two pages at once on a tablet?',
        a: 'Yes, two-page mode is available in the reading settings, along with page-fit and width-fit.',
      },
    ],
    related: [
      { href: '/cbz-comic-reader/', label: 'CBZ comic reader' },
      { href: '/formats/', label: 'All supported formats' },
      { href: '/compare/librera/', label: 'OmniShelf vs Librera' },
    ],
    weight: 2,
  },
  {
    slug: 'privacy',
    nav: 'Privacy',
    h1: 'An ebook reader with no account, no tracking and no business model',
    title: 'Private ebook reader for Android — no account, no tracking | OmniShelf',
    description:
      'OmniShelf asks for no account, contains no analytics or advertising SDK, and has no paid tier to upsell. Open source under AGPL-3.0. Read offline on Android without being profiled.',
    lead:
      'Most reading apps are free because reading behaviour is valuable. OmniShelf is free because there is nothing to sell: no account, no ad SDK, no analytics, no paid tier, no company to answer to.',
    points: [
      'No account and no sign-in — the app works on a device that has never been online',
      'No advertising SDK and no analytics library in the build',
      'No in-app purchases, so there is no purchase flow and no billing permission',
      'Library scanning happens on the device; nothing is uploaded to index it',
      'AGPL-3.0 source, so the claim can be checked rather than believed',
      'The website runs no analytics script either — there is no counter on this page',
    ],
    sections: [
      {
        h: '“No tracking” is a factual claim, not a mood',
        p: [
          'It means three specific things: the APK declares no advertising or analytics dependency, the app requests network access only to fetch a catalogue or download a file you asked for, and the website ships no third-party script. If a future build changed any of that, the diff would be public — that is what AGPL buys you.',
          'It does not mean the app is anonymous against your mobile carrier or your OS. We are not going to overclaim. It means the reader itself collects nothing.',
        ],
      },
      {
        h: 'What you give up',
        p: [
          'No cloud sync, because sync needs an identity. No crash reports, because those need an endpoint. No “recommended for you”, because there is no profile to recommend from. If you want your highlights on four devices, a sync-first reader is the honest answer and our comparison pages say which ones do it well.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does OmniShelf collect any data at all?',
        a: 'The app contains no analytics or advertising SDK and requires no account. Reading, search, highlights and speech work with the network off.',
      },
      {
        q: 'How can I verify that?',
        a: 'Read the source on GitHub, or build it yourself — the licence is AGPL-3.0 and the build instructions are in the repository.',
      },
      {
        q: 'Is the website tracking me?',
        a: 'No. The site ships no analytics script and sets no cookies for advertising. Download links carry a campaign parameter so the app can tell an install came from here.',
      },
    ],
    related: [
      { href: '/why/', label: 'Why the reader has no ads' },
      { href: '/privacy/', label: 'Privacy policy' },
      { href: '/compare/koodo-reader/', label: 'OmniShelf vs Koodo Reader' },
    ],
    weight: 3,
  },
  {
    slug: 'offline',
    nav: 'Offline and travel',
    h1: 'A reader for flights, tunnels and dead wifi',
    title: 'Offline ebook reader for Android — flights, trains, no wifi | OmniShelf',
    description:
      'Open, search, highlight and listen to books with no network at all. OmniShelf needs no connection to read, and its text-to-speech runs on the device in 55 languages.',
    lead:
      'A reader that needs a connection is a reader that fails in the one place you actually wanted it: a plane, a basement, a train through a tunnel.',
    points: [
      'Opening, paging, searching and highlighting never touch the network',
      'Text-to-speech uses the voice installed on the phone, so it works in airplane mode',
      'Speech continues with the screen off, which is what makes a 6-hour flight bearable',
      'Progress is stored locally and survives a restart, a crash or a battery death',
      'Formats are read from the phone’s storage — no “download to continue”',
      'About 20 MB installed, no runtime to fetch',
    ],
    sections: [
      {
        h: 'Airplane mode is the test',
        p: [
          'Turn the radio off and use the app for an hour. If anything degrades — covers, search, speech, position — it was not really offline. OmniShelf was built against that test because the developer’s commute had no signal for twenty minutes at a time.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does text-to-speech work in airplane mode?',
        a: 'Yes, as long as the language voice is installed on the device. The app uses the system speech engine rather than a cloud service.',
      },
      {
        q: 'Can I download books inside the app?',
        a: 'You can open an OPDS catalogue or a direct file link when you have a connection. Once the file is on the device, nothing else needs the network.',
      },
    ],
    related: [
      { href: '/offline-tts/', label: 'Offline text-to-speech' },
      { href: '/epub-reader-offline/', label: 'Offline EPUB reader' },
      { href: '/apk/', label: 'Install from a signed APK' },
    ],
    weight: 4,
  },
  {
    slug: 'languages',
    nav: 'Other languages',
    h1: 'A reader that speaks 55 languages and reads right-to-left properly',
    title: 'Multilingual ebook reader for Android — 55 languages | OmniShelf',
    description:
      'Read Arabic, Hebrew, Persian, Hindi, Japanese, Chinese and 50 more on Android, with offline text-to-speech and correct right-to-left layout. Free, no ads, no account.',
    lead:
      'Multilingual support is not a list of flags. It is right-to-left layout that does not break, hyphenation that knows the language, and a voice that exists on the device.',
    points: [
      'Right-to-left layout for Arabic, Hebrew, Persian and Urdu',
      'CJK line breaking that does not strand punctuation at the start of a line',
      'Offline text-to-speech in 55 languages, using the device voice',
      'Interface translated into the same 55 languages',
      'Custom fonts, including ones you install yourself, for scripts the default font renders badly',
      'Dictionaries and translation through any app installed on the phone',
    ],
    sections: [
      {
        h: 'The parts that break silently',
        p: [
          'A reader can “support” Arabic and still get bidi ordering wrong in a mixed sentence, or render Hebrew niqqud at the wrong size. Those failures do not throw errors; they just make a page unreadable to the person who needed it. The engineering notes on this site document several of them, including the 54-language interface and what broke on the way to 55.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Which languages does the interface support?',
        a: '55 languages, listed on the download page. Text-to-speech uses whatever voices are installed on the device.',
      },
      {
        q: 'Does it handle right-to-left books?',
        a: 'Yes. Arabic, Hebrew, Persian and Urdu books are laid out right-to-left, including mixed-direction paragraphs.',
      },
    ],
    related: [
      { href: '/download/', label: 'All 55 languages' },
      { href: '/notes/11-fifty-four-languages/', label: 'Note: shipping 54 languages' },
      { href: '/compare/readera/', label: 'OmniShelf vs ReadEra' },
    ],
    weight: 5,
  },
  {
    slug: 'scanned-pdfs',
    nav: 'Scanned PDFs and DJVU',
    h1: 'Reading scanned PDFs and DJVU on a phone without wanting to throw it',
    title: 'Scanned PDF & DJVU reader for Android — crop, zoom, no ads | OmniShelf',
    description:
      'Open scanned PDFs and DJVU files on Android with margin cropping, zoom and page modes, plus highlights and offline speech. Free, no ads, no account.',
    lead:
      'A scanned book is an image of a page pretending to be a document. Reading one on a 6-inch screen is a negotiation between cropping, zoom and how much you are willing to pan.',
    points: [
      'DJVU with zoom that stays crisp, because the format is built for it',
      'Margin cropping, so the text uses the width of the phone',
      'Page mode and continuous scroll, with position memory per document',
      'Landscape reading with a locked rotation',
      'Text selection and highlights where the PDF carries a text layer',
      'Text-to-speech where a text layer exists; images alone are not spoken',
    ],
    sections: [
      {
        h: 'Honest limits',
        p: [
          'OmniShelf does not OCR a scan, and does not reflow a two-column academic page into one readable column. Both are real features in KOReader, and if scanned papers are most of your reading, that is the app to install — we say so on the comparison page rather than after you have downloaded ours.',
          'What OmniShelf does do is present the scan well: crop the margins, keep the zoom, remember the page, and let you listen where there is a text layer.',
        ],
      },
    ],
    faqs: [
      {
        q: 'Does it OCR scanned PDFs?',
        a: 'No. It reads the text layer if the file has one; it does not recognise text in images. KOReader offers PDF reflow for scans.',
      },
      {
        q: 'Does it open DJVU?',
        a: 'Yes, with native rendering, plus zoom and crop. DJVU files are usually much smaller than the equivalent scan.',
      },
    ],
    related: [
      { href: '/pdf-reader-android/', label: 'PDF reader for Android' },
      { href: '/compare/koreader/', label: 'OmniShelf vs KOReader' },
      { href: '/formats/', label: 'Formats and their caveats' },
    ],
    weight: 6,
  },
];

export const useCasesByWeight = [...useCases].sort((a, b) => a.weight - b.weight);
