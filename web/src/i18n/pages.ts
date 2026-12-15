/**
 * Translated copies of a `pages` entry live next to it as `about.zh.md`, `about.es.md` …
 * Astro's glob loader strips dots from ids (`about.zh.md` becomes `aboutzh`), so the
 * match is done by concatenation rather than by splitting on the locale. Both forms are
 * accepted so the helper keeps working if id generation changes.
 */
import { getCollection, render } from 'astro:content';

export const PAGE_LOCALES = ['zh', 'es', 'fr', 'de', 'pt', 'ru', 'ja', 'ko', 'ar'] as const;

export interface PageVariant {
  locale: string;
  eyebrow: string;
  Content: any;
}

export async function getPageVariants(entry: { id: string }): Promise<PageVariant[]> {
  const all = await getCollection('pages');
  const variants: PageVariant[] = [];
  for (const locale of PAGE_LOCALES) {
    const match =
      all.find((candidate) => candidate.id === `${entry.id}${locale}`) ??
      all.find((candidate) => candidate.id === `${entry.id}.${locale}`);
    if (!match) continue;
    const { Content } = await render(match);
    variants.push({ locale, eyebrow: match.data.eyebrow ?? '', Content });
  }
  return variants;
}
