# Episode 7 — A safe Markdown editor

The same post with malicious code (`src/malicious-post.ts`: a script tag, a `javascript:` link, an image with `onerror`) goes through three ways of handling it:

```bash
npm install
npx tsx src/01-naive.ts        # marked, HTML put straight into the page: the malicious code stays intact
npx tsx src/02-filter-html.ts        # marked + sanitize-html (an allow list)
npx tsx src/03-safe-blocks.tsx   # Markdown -> typed blocks -> React elements, no HTML string anywhere
npx tsx src/04-editor.tsx       # the editor box (textarea + preview) rendered once with renderToString
```

`src/editor.tsx` is a Client Component that works in Next.js (`"use client"`). Here it is only rendered on the server
with `renderToString` to see the result; it does not run in a browser or in Next.js while you write.
`safe-markdown.ts` is a trimmed-down version of `src/lib/markdown.ts` and `src/lib/inline.ts` in the Tech Notes blog repo.
Needs Node.js 18+ (runs with `tsx`).
