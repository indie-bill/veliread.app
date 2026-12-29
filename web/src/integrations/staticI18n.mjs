import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

/**
 * Overseas static SEO locales (excluding Chinese per overseas-only strategy):
 * - FULL_LOCALES: full site (landing pages, comparisons, formats, use-cases, prose, notes, columns, and ~293 overseas books)
 * - LANDING_LOCALES: high-intent commercial landing pages, comparisons, formats, use-cases, download/FAQ/APK, plus translated prose pages
 */
const FULL_LOCALES = ['es', 'pt', 'fr', 'id', 'ja'];
const LANDING_LOCALES = ['de', 'ru', 'ar', 'ko', 'nl', 'pl', 'tr', 'it', 'vi', 'th', 'hi', 'uk'];
const ALL_STATIC_LOCALES = [...FULL_LOCALES, ...LANDING_LOCALES];
const RTL_LOCALES = new Set(['ar', 'fa', 'he', 'iw', 'ur']);

const SKIP_ROUTES = new Set(['/404/', '/go/play/', '/beta/', '/search/']);
const VOID_TAGS = new Set(['area', 'base', 'br', 'col', 'embed', 'hr', 'img', 'input', 'link', 'meta', 'param', 'source', 'track', 'wbr']);

function decodeHtmlEntities(str) {
  return String(str)
    .replace(/&quot;/g, '"')
    .replace(/&#34;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&apos;/g, "'")
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&');
}

function escapeHtmlText(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
}

function escapeHtmlAttr(str) {
  return escapeHtmlText(str).replace(/"/g, '&quot;');
}

function stripTags(html) {
  return decodeHtmlEntities(String(html).replace(/<[^>]+>/g, ' '))
    .replace(/\s+/g, ' ')
    .trim();
}

/** Find matching closing tag `</tagName>` starting from `afterOpenIdx`, accounting for nesting. */
function findMatchingClose(html, tagName, afterOpenIdx) {
  const re = new RegExp(`<(/?)${tagName}\\b[^>]*>`, 'gi');
  re.lastIndex = afterOpenIdx;
  let depth = 1;
  let match;
  while ((match = re.exec(html)) !== null) {
    const fullTag = match[0];
    const isClose = match[1] === '/';
    const isSelfClosing = !isClose && /\/\s*>$/.test(fullTag);
    if (isClose) {
      depth -= 1;
      if (depth === 0) {
        return { closeStart: match.index, closeEnd: re.lastIndex };
      }
    } else if (!isSelfClosing && !VOID_TAGS.has(tagName.toLowerCase())) {
      depth += 1;
    }
  }
  return null;
}

/** Extract `<template data-page-i18n="loc" hidden>...</template>` blocks and return cleaned HTML. */
function extractAndStripPageTemplates(html) {
  const templates = new Map();
  const openRe = /<template\b[^>]*\bdata-page-i18n=(?:"([^"]+)"|'([^']+)')[^>]*>/gi;
  let out = '';
  let cursor = 0;
  let match;
  while ((match = openRe.exec(html)) !== null) {
    const loc = match[1] || match[2];
    const openStart = match.index;
    const afterOpen = openRe.lastIndex;
    const close = findMatchingClose(html, 'template', afterOpen);
    if (!close) break;
    out += html.slice(cursor, openStart);
    templates.set(loc, html.slice(afterOpen, close.closeStart));
    cursor = close.closeEnd;
    openRe.lastIndex = cursor;
  }
  out += html.slice(cursor);
  return { cleanHtml: out, templates };
}

/** Replace the inner HTML of `<div data-page-content>...</div>`. */
function replacePageContentDiv(html, replacementInner) {
  const openRe = /<div\b[^>]*\bdata-page-content\b[^>]*>/i;
  const match = openRe.exec(html);
  if (!match) return html;
  const afterOpen = match.index + match[0].length;
  const close = findMatchingClose(html, 'div', afterOpen);
  if (!close) return html;
  return html.slice(0, afterOpen) + replacementInner + html.slice(close.closeStart);
}

function parseAttr(openTag, attrName) {
  const re = new RegExp(`\\b${attrName}=(?:(?:"([^"]*)")|(?:'([^']*)'))`, 'i');
  const m = re.exec(openTag);
  if (!m) return null;
  return m[1] !== undefined ? m[1] : m[2];
}

function hasBoolAttr(openTag, attrName) {
  const re = new RegExp(`\\b${attrName}(?:=|\\s|>|/)`, 'i');
  return re.test(openTag);
}

function interpolate(template, baseVars, extraJson) {
  let vars = baseVars;
  if (extraJson) {
    try {
      const parsed = JSON.parse(decodeHtmlEntities(extraJson));
      vars = { ...baseVars, ...parsed };
    } catch {}
  }
  return String(template).replace(/\{(\w+)\}/g, (whole, key) =>
    Object.prototype.hasOwnProperty.call(vars, key) ? String(vars[key]) : whole,
  );
}

/** Server-side equivalent of Base.astro's `paint(table)`: applies `data-i18n` translations into static HTML. */
function applyDataI18n(html, table, baseVars) {
  const openRe = /<([a-zA-Z][a-zA-Z0-9-]*)\b[^>]*\bdata-i18n=(?:"([^"]+)"|'([^']+)')[^>]*>/g;
  let out = '';
  let cursor = 0;
  let match;
  while ((match = openRe.exec(html)) !== null) {
    const openTag = match[0];
    const tagName = match[1];
    const key = match[2] || match[3];
    const openStart = match.index;
    const afterOpen = openRe.lastIndex;

    if (!key || key.includes('{') || typeof table[key] !== 'string') {
      continue;
    }

    const extraVars = parseAttr(openTag, 'data-i18n-vars');
    const filled = interpolate(table[key], baseVars, extraVars);

    if (tagName.toLowerCase() === 'input' || VOID_TAGS.has(tagName.toLowerCase()) || /\/\s*>$/.test(openTag)) {
      let updatedTag = openTag;
      if (/\bplaceholder=/i.test(openTag)) {
        updatedTag = openTag.replace(
          /\bplaceholder=(?:"[^"]*"|'[^']*')/i,
          `placeholder="${escapeHtmlAttr(filled)}"`,
        );
      }
      out += html.slice(cursor, openStart) + updatedTag;
      cursor = afterOpen;
      openRe.lastIndex = cursor;
      continue;
    }

    const close = findMatchingClose(html, tagName, afterOpen);
    if (!close) continue;

    const isHtml = hasBoolAttr(openTag, 'data-i18n-html');
    const inner = isHtml ? filled : escapeHtmlText(filled);
    out += html.slice(cursor, afterOpen) + inner;
    cursor = close.closeStart;
    openRe.lastIndex = close.closeEnd;
  }
  out += html.slice(cursor);
  return out;
}

/** Read frontmatter `title` and `description` from `src/content/pages/<slug>.<loc>.md` when available. */
function loadTranslatedPageFrontmatter(webRoot) {
  const pagesDir = path.join(webRoot, 'src', 'content', 'pages');
  const map = new Map();
  if (!fs.existsSync(pagesDir)) return map;
  for (const fn of fs.readdirSync(pagesDir)) {
    const m = /^(.+)\.([a-zA-Z-]+)\.md$/.exec(fn);
    if (!m) continue;
    const [, slug, loc] = m;
    const raw = fs.readFileSync(path.join(pagesDir, fn), 'utf8');
    const fmMatch = /^---\r?\n([\s\S]*?)\r?\n---/.exec(raw);
    if (!fmMatch) continue;
    const fm = fmMatch[1];
    const titleM = /^title:\s*"(.*)"\s*$/m.exec(fm);
    const descM = /^description:\s*"(.*)"\s*$/m.exec(fm);
    const route = slug === 'home' ? '/' : `/${slug}/`;
    map.set(`${loc}:${route}`, {
      title: titleM ? titleM[1].replace(/\\"/g, '"') : '',
      description: descM ? descM[1].replace(/\\"/g, '"') : '',
    });
  }
  return map;
}

function extractFirstText(html, regex) {
  const m = regex.exec(html);
  if (!m) return '';
  return stripTags(m[1]);
}

function deriveLocalizedMeta(locHtml, routePath, loc, table, pageFmMap) {
  const fm = pageFmMap.get(`${loc}:${routePath}`);
  if (fm && fm.title && fm.description) {
    return { title: fm.title, description: fm.description };
  }

  const h1 = extractFirstText(locHtml, /<h1\b[^>]*>([\s\S]*?)<\/h1>/i);
  let title = '';
  if (routePath.startsWith('/books/') && routePath !== '/books/' && routePath !== '/books/free/' && routePath !== '/books/paid/') {
    const author = extractFirstText(locHtml, /<p\b[^>]*class="[^"]*book-page__author[^"]*"[^>]*>([\s\S]*?)<\/p>/i);
    const badge = table.badge_free_pd || 'EPUB';
    if (h1) {
      title = author ? `${h1} — ${author} (${badge}) | OmniShelf` : `${h1} (${badge}) | OmniShelf`;
    }
  } else if (h1) {
    title = /omnishelf/i.test(h1) ? h1 : `${h1} — OmniShelf`;
  }

  let desc =
    extractFirstText(locHtml, /<p\b[^>]*class="[^"]*(?:hero__lead|page-head__lead|book-page__summary)[^"]*"[^>]*>([\s\S]*?)<\/p>/i) ||
    '';

  if (!desc) {
    const pcMatch = /<div\b[^>]*\bdata-page-content\b[^>]*>([\s\S]*?)<\/div>/i.exec(locHtml);
    if (pcMatch) {
      desc = extractFirstText(pcMatch[1], /<p\b[^>]*>([\s\S]*?)<\/p>/i);
    }
  }

  if (desc.length > 175) {
    desc = desc.slice(0, 172).replace(/\s+\S*$/, '') + '…';
  }

  return { title, description: desc };
}

function rewriteInternalLinks(html, loc, localizedSetForLoc) {
  return html.replace(/\bhref=(?:"([^"]*)"|'([^']*)')/g, (whole, dHref, sHref) => {
    const rawHref = dHref !== undefined ? dHref : sHref;
    const quote = dHref !== undefined ? '"' : "'";
    if (!rawHref.startsWith('/') || rawHref.startsWith('//')) return whole;

    // Append `&lang=<loc>` to `/go/play/?...` links for Play Install Referrer language tracking
    if (rawHref.startsWith('/go/play/?')) {
      if (/[?&]lang=|(?:&amp;|&#38;|&#x26;)lang=/i.test(rawHref)) return whole;
      const sep = rawHref.includes('&#x26;')
        ? '&#x26;'
        : rawHref.includes('&#38;')
          ? '&#38;'
          : rawHref.includes('&amp;')
            ? '&amp;'
            : '&';
      return `href=${quote}${rawHref}${sep}lang=${loc}${quote}`;
    }

    // Separate path, query, and hash
    const hashIdx = rawHref.indexOf('#');
    const hash = hashIdx >= 0 ? rawHref.slice(hashIdx) : '';
    const beforeHash = hashIdx >= 0 ? rawHref.slice(0, hashIdx) : rawHref;
    const qIdx = beforeHash.indexOf('?');
    const query = qIdx >= 0 ? beforeHash.slice(qIdx) : '';
    const pathname = qIdx >= 0 ? beforeHash.slice(0, qIdx) : beforeHash;

    // Skip static assets / feeds
    if (/\.[a-zA-Z0-9]{2,5}$/.test(pathname) || pathname.startsWith('/_astro/')) {
      return whole;
    }

    const norm = pathname === '/' ? '/' : pathname.endsWith('/') ? pathname : `${pathname}/`;
    if (localizedSetForLoc.has(norm)) {
      const targetPath = norm === '/' ? `/${loc}/` : `/${loc}${norm}`;
      return `href=${quote}${targetPath}${query}${hash}${quote}`;
    }
    return whole;
  });
}

function buildHreflangBlock(origin, routePath, availableLocales) {
  const enUrl = `${origin}${routePath}`;
  const lines = [
    `<link rel="alternate" hreflang="x-default" href="${enUrl}">`,
    `<link rel="alternate" hreflang="en" href="${enUrl}">`,
  ];
  for (const loc of availableLocales) {
    const locUrl = routePath === '/' ? `${origin}/${loc}/` : `${origin}/${loc}${routePath}`;
    lines.push(`<link rel="alternate" hreflang="${loc}" href="${locUrl}">`);
  }
  return lines.join('');
}

export function staticI18nIntegration() {
  return {
    name: 'omnishelf-static-i18n',
    hooks: {
      'astro:build:done': async ({ dir, logger }) => {
        const distDir = fileURLToPath(dir);
        const webRoot = path.resolve(distDir, '..');
        const origin = 'https://omnishelf.cc';

        const indexHtmlPath = path.join(distDir, 'index.html');
        if (!fs.existsSync(indexHtmlPath)) {
          logger.warn('dist/index.html not found; skipping static i18n generation.');
          return;
        }

        // 1. Load inline UI dictionary emitted by Base.astro + per-locale public/i18n/*.json
        const indexRaw = fs.readFileSync(indexHtmlPath, 'utf8');
        const uiMatch = /<script type="application\/json" id="i18n-strings">([\s\S]*?)<\/script>/.exec(indexRaw);
        const uiDict = uiMatch ? JSON.parse(uiMatch[1]) : { en: {} };

        const jsonDicts = {};
        for (const loc of ALL_STATIC_LOCALES) {
          const p = path.join(webRoot, 'public', 'i18n', `${loc}.json`);
          jsonDicts[loc] = fs.existsSync(p) ? JSON.parse(fs.readFileSync(p, 'utf8')) : {};
        }

        const baseVars = {
          min: '7.0',
          formats: '34',
          languages: '55',
          version: '1.3.3',
          year: String(new Date().getFullYear()),
        };

        const pageFmMap = loadTranslatedPageFrontmatter(webRoot);

        // 2. Discover all English built index.html routes
        const enRoutes = [];
        function walk(currentDir) {
          for (const entry of fs.readdirSync(currentDir, { withFileTypes: true })) {
            const full = path.join(currentDir, entry.name);
            if (entry.isDirectory()) {
              if (ALL_STATIC_LOCALES.includes(entry.name) || entry.name === '_astro') continue;
              walk(full);
            } else if (entry.isFile() && entry.name === 'index.html') {
              const rel = path.relative(distDir, currentDir).replace(/\\/g, '/');
              const routePath = rel === '' ? '/' : `/${rel}/`;
              enRoutes.push({ routePath, filePath: full });
            }
          }
        }
        walk(distDir);
        enRoutes.sort((a, b) => a.routePath.localeCompare(b.routePath));

        // 3. First pass: extract templates, strip hidden bloat from English HTML, and determine available locales per route
        const routeData = new Map();
        const localizedSets = new Map(ALL_STATIC_LOCALES.map((l) => [l, new Set()]));

        for (const { routePath, filePath } of enRoutes) {
          const rawHtml = fs.readFileSync(filePath, 'utf8');
          const { cleanHtml, templates } = extractAndStripPageTemplates(rawHtml);
          const isNoIndex = /<meta\b[^>]*name=["']robots["'][^>]*content=["'][^"']*noindex/i.test(cleanHtml);
          const hasPageContent = /<div\b[^>]*\bdata-page-content\b[^>]*>/i.test(cleanHtml);
          const isZhBook = routePath.startsWith('/books/zh-');

          const availableLocales = [];
          if (!SKIP_ROUTES.has(routePath) && !isNoIndex && !isZhBook) {
            for (const loc of ALL_STATIC_LOCALES) {
              const isFullLocale = FULL_LOCALES.includes(loc);
              if (!hasPageContent) {
                // UI-driven landing / format / compare / use-case / books-index page
                // Only keep /books/* index pages in full locales + top landing locales
                availableLocales.push(loc);
                localizedSets.get(loc).add(routePath);
              } else if (templates.has(loc)) {
                // Prose / article / note / book page with an actual full-text translation
                if (isFullLocale || (!routePath.startsWith('/books/') && !routePath.startsWith('/notes/'))) {
                  availableLocales.push(loc);
                  localizedSets.get(loc).add(routePath);
                }
              }
            }
          }

          routeData.set(routePath, { filePath, cleanHtml, templates, availableLocales, isNoIndex });
        }

        // 4. Second pass: write optimized English HTML (with full hreflang) + generate localized static HTML files
        let generatedCount = 0;
        for (const [routePath, info] of routeData.entries()) {
          const { filePath, cleanHtml, templates, availableLocales } = info;
          const hreflangHtml = availableLocales.length > 0
            ? buildHreflangBlock(origin, routePath, availableLocales)
            : `<link rel="alternate" hreflang="en" href="${origin}${routePath}">`;

          const updatedEnHtml = cleanHtml.replace(
            /<link\s+rel="alternate"\s+hreflang="en"\s+href="[^"]*"\s*\/?>/i,
            hreflangHtml,
          );
          fs.writeFileSync(filePath, updatedEnHtml, 'utf8');

          for (const loc of availableLocales) {
            const table = { ...(uiDict.en || {}), ...(uiDict[loc] || {}), ...(jsonDicts[loc] || {}) };
            let locHtml = cleanHtml;

            // Replace <html lang="en">
            const dirAttr = RTL_LOCALES.has(loc) ? 'rtl' : 'ltr';
            locHtml = locHtml.replace(
              /<html\s+lang="en">/i,
              `<html lang="${loc}" dir="${dirAttr}" data-static-locale="${loc}">`,
            );

            // Inject pre-rendered Markdown translation into <div data-page-content> if present
            if (templates.has(loc)) {
              locHtml = replacePageContentDiv(locHtml, templates.get(loc));
            }

            // Apply all data-i18n translations into static markup
            locHtml = applyDataI18n(locHtml, table, baseVars);

            // Mark selected option in language picker
            locHtml = locHtml.replace(
              new RegExp(`(<option\\s+value="${loc}"[^>]*)(>)`, 'i'),
              '$1 selected$2',
            );

            // Rewrite internal navigation and /go/play/ attribution links
            locHtml = rewriteInternalLinks(locHtml, loc, localizedSets.get(loc));

            // Derive localized <title>, <meta description>, canonical, OpenGraph, and hreflang
            const locUrl = routePath === '/' ? `${origin}/${loc}/` : `${origin}/${loc}${routePath}`;
            const { title: locTitle, description: locDesc } = deriveLocalizedMeta(
              locHtml,
              routePath,
              loc,
              table,
              pageFmMap,
            );

            if (locTitle) {
              const safeTitle = escapeHtmlText(locTitle);
              const safeTitleAttr = escapeHtmlAttr(locTitle);
              locHtml = locHtml.replace(/<title>[\s\S]*?<\/title>/i, `<title>${safeTitle}</title>`);
              locHtml = locHtml.replace(
                /<meta\s+property="og:title"\s+content="[^"]*"\s*\/?>/i,
                `<meta property="og:title" content="${safeTitleAttr}">`,
              );
            }
            if (locDesc) {
              const safeDescAttr = escapeHtmlAttr(locDesc);
              locHtml = locHtml.replace(
                /<meta\s+name="description"\s+content="[^"]*"\s*\/?>/i,
                `<meta name="description" content="${safeDescAttr}">`,
              );
              locHtml = locHtml.replace(
                /<meta\s+property="og:description"\s+content="[^"]*"\s*\/?>/i,
                `<meta property="og:description" content="${safeDescAttr}">`,
              );
            }

            locHtml = locHtml.replace(
              /<link\s+rel="canonical"\s+href="[^"]*"\s*\/?>/i,
              `<link rel="canonical" href="${locUrl}">`,
            );
            locHtml = locHtml.replace(
              /<meta\s+property="og:url"\s+content="[^"]*"\s*\/?>/i,
              `<meta property="og:url" content="${locUrl}">`,
            );
            locHtml = locHtml.replace(
              /<link\s+rel="alternate"\s+hreflang="en"\s+href="[^"]*"\s*\/?>/i,
              hreflangHtml,
            );

            const outRelDir = routePath === '/' ? loc : path.join(loc, routePath.slice(1, -1));
            const outDir = path.join(distDir, outRelDir);
            fs.mkdirSync(outDir, { recursive: true });
            fs.writeFileSync(path.join(outDir, 'index.html'), locHtml, 'utf8');
            generatedCount += 1;
          }
        }

        // 5. Upgrade dist/sitemap.xml to include all canonical English + localized URLs with lastmod
        const sitemapPath = path.join(distDir, 'sitemap.xml');
        const lastmodByRoute = new Map();
        if (fs.existsSync(sitemapPath)) {
          const smRaw = fs.readFileSync(sitemapPath, 'utf8');
          const urlRe = /<url>\s*<loc>([^<]+)<\/loc>\s*<lastmod>([^<]+)<\/lastmod>\s*<\/url>/g;
          let m;
          while ((m = urlRe.exec(smRaw)) !== null) {
            const locPath = m[1].replace(origin, '') || '/';
            lastmodByRoute.set(locPath, m[2]);
          }
        }

        const sitemapEntries = [];
        for (const [routePath, info] of routeData.entries()) {
          if (SKIP_ROUTES.has(routePath) || info.isNoIndex) continue;
          const lastmod = lastmodByRoute.get(routePath) || '2026-12-09';
          sitemapEntries.push({ loc: `${origin}${routePath}`, lastmod });
          for (const loc of info.availableLocales) {
            const locUrl = routePath === '/' ? `${origin}/${loc}/` : `${origin}/${loc}${routePath}`;
            sitemapEntries.push({ loc: locUrl, lastmod });
          }
        }

        const sitemapXml = `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
${sitemapEntries
  .map(
    (entry) => `  <url>
    <loc>${entry.loc}</loc>
    <lastmod>${entry.lastmod}</lastmod>
  </url>`,
  )
  .join('\n')}
</urlset>
`;
        fs.writeFileSync(sitemapPath, sitemapXml, 'utf8');

        logger.info(
          `Generated ${generatedCount} static localized overseas pages across ${ALL_STATIC_LOCALES.length} languages; sitemap.xml now indexes ${sitemapEntries.length} canonical URLs.`,
        );
      },
    },
  };
}
