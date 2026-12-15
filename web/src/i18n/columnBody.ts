/**
 * Column-body translations. They live in separate collections so they never
 * appear in the English lists. Astro's glob loader strips dots from ids, so
 * `<id>.pt.md` becomes `<id>pt`; both forms are accepted here.
 */
import { getCollection, render } from 'astro:content';

/** Locales with complete column bodies. Add one only when every piece is ready. */
export const COLUMN_LOCALES = ['pt', 'es', 'fr', 'ja', 'id'] as const;

export interface ColumnVariant {
  locale: string;
  Content: any;
}

const SOURCES = {
  notes: 'articleTranslations',
  readingCraft: 'readingCraftTranslations',
  whereToRead: 'whereToReadTranslations',
  readingLife: 'readingLifeTranslations',
} as const;

export type ColumnSource = keyof typeof SOURCES;

export async function getColumnBodyVariants(
  source: ColumnSource,
  id: string,
): Promise<ColumnVariant[]> {
  const all = await getCollection(SOURCES[source]);
  const variants: ColumnVariant[] = [];
  for (const locale of COLUMN_LOCALES) {
    const match =
      all.find((candidate) => candidate.id === `${id}${locale}`) ??
      all.find((candidate) => candidate.id === `${id}.${locale}`);
    if (!match) continue;
    const { Content } = await render(match);
    variants.push({ locale, Content });
  }
  return variants;
}
