# Episode 9 — Technical SEO for a Next.js blog

Continues episode 8. The images are light, but Google does not know the blog exists. This episode builds three things that help search engines understand and find the posts: metadata (title, description, canonical, hreflang), a sitemap, and JSON-LD structured data.

This is a minimal version that runs without Next.js, with the same ideas as `src/lib/metadata.ts`, `src/lib/structured-data.ts` and `src/lib/sitemap-xml.ts` of the Tech Notes blog (the real version lives in Next.js and uses `generateMetadata` and a Route Handler).

- `src/ld.ts`: `blogPostingLd`, `breadcrumbLd`, `serializeJsonLd` (replaces `<` with `<`).
- `src/sitemap-xml.ts`: `escapeXml` and `buildSitemapXml` (with hreflang and lastmod).
- `src/head.ts`: `renderHead` builds the `<head>` part from the information of one page.
- `src/check-seo.ts`: grades the `<head>` part: title, description, canonical, hreflang, JSON-LD, noindex.
- `try.ts`: grades one incomplete page and one complete page; prints the sitemap; tries the JSON-LD when the title contains malicious code.
- `src/seo.test.ts`: 8 test.

```bash
node try.ts
node --test src/seo.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install). The address `blog.example.com` and the sample posts are illustrations.
