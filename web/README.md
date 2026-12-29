# omnishelf.cc

The website for OmniShelf, the Android reader. Astro, static output, no runtime.

Private by design: the copy and the five-locale translation work are the asset,
and keeping them out of a public clone raises the cost of copying the site
wholesale. The Android app lives in `indie-bill/omnishelf` under GPLv3.

```
├── astro.config.mjs          site URL, static output
├── package.json
├── public/                   robots.txt, icon, apple-touch-icon
├── src/
│   ├── components/           presentation only
│   ├── content/              English source copy (Markdown)
│   ├── content-translations/ pt, es, fr, ja, id
│   ├── i18n/                 locale lookup helpers
│   ├── layouts/              page shells
│   ├── pages/                routes
│   └── styles/
└── tools/                    one-off generators
```

## Build

```bash
pnpm install --frozen-lockfile
pnpm build        # -> dist/
```

Cloudflare Pages builds this on every push to `master`:
root `.`, command `pnpm build`, output `dist`.

## Editing copy

Text lives in `src/content/` (English) and `src/content-translations/`
(`<slug>.<locale>.md`). The `.astro` files decide placement, not wording.
