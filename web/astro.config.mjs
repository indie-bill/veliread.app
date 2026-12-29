// @ts-check
import { defineConfig } from 'astro/config';
import { staticI18nIntegration } from './src/integrations/staticI18n.mjs';

// Static output: every page (English + overseas localized editions) is pre-rendered,
// so search engine crawlers receive complete localized HTML, titles, and hreflang links.
export default defineConfig({
  site: 'https://omnishelf.cc',
  output: 'static',
  trailingSlash: 'ignore',
  integrations: [staticI18nIntegration()],
  build: {
    format: 'directory',
  },
  markdown: {
    shikiConfig: { theme: 'css-variables' },
  },
});
