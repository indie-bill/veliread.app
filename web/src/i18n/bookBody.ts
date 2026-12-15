/**
 * Book-body translations. They live in a separate collection so they never
 * appear in the English library. Astro's glob loader strips dots from ids, so
 * `adventures-of-huckleberry-finn.es.md` becomes `adventures-of-huckleberry-finnes`;
 * both forms are accepted here.
 */
import { getCollection, render } from 'astro:content';

/** Locales that have complete book bodies. Add one only when the whole set is ready. */
export const BOOK_BODY_LOCALES = ['pt', 'es', 'fr', 'ja', 'id'] as const;

export interface BookBodyVariant {
  locale: string;
  Content: any;
}

export async function getBookBodyVariants(id: string): Promise<BookBodyVariant[]> {
  const all = await getCollection('bookTranslations');
  const variants: BookBodyVariant[] = [];
  for (const locale of BOOK_BODY_LOCALES) {
    const match =
      all.find((candidate) => candidate.id === `${id}${locale}`) ??
      all.find((candidate) => candidate.id === `${id}.${locale}`);
    if (!match) continue;
    const { Content } = await render(match);
    variants.push({ locale, Content });
  }
  return variants;
}
