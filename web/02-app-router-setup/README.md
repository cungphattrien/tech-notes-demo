# Episode 2 — Setting up the Next.js App Router: folder structure and the first page

- `blog-mini/` — the smallest Next.js 16 project for a blog: home page, post list, one page per post (`[slug]`),
  a root layout. Posts live in `src/content/posts.ts`.
- `blog-mini/src/app/about/` — deliberately holds only a `.md` file and no `page.tsx`, to show that the folder does not become a page.
- `show-routes.ts` — prints a "folder → URL" table following the App Router conventions (group `(name)`, private folder `_name`, dynamic segment `[slug]`).

```bash
cd blog-mini && npm install && npm run dev   # http://localhost:3000 (Next.js 16 needs Node.js 20.9+)
node show-routes.ts blog-mini/src/app      # Node.js 22.18+ to run the .ts file directly
```

`show-routes.ts` only lists `page`, `route` and `layout`; special files such as `sitemap.ts`, `robots.ts`,
and `opengraph-image.tsx` also create URLs but are not in the table.

What is left: the posts live in code, so fixing even a typo means a commit and a redeploy. Episode 3 moves the posts into Supabase.
