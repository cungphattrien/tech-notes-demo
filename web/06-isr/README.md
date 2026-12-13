# Episode 6 — ISR: a static page that still updates

A minimal Next.js 16.4.4 app (JavaScript) with one page `/posts/[slug]`. `lib/posts.js` stands in for the Supabase
query: it reads `data/posts.json`, waits 150 ms to feel like a network trip, and prints one `[db]` line every time it is called.

`versions/` holds three versions of the page. Copy one into `app/posts/[slug]/page.js` and build:

1. only `generateStaticParams`: the page is built at build time and never changes
2. `export const dynamic = "force-dynamic"`: rebuilt on every request (calls the database on every view)
3. `export const revalidate = 10`: ISR

```bash
npm install
bash try-version.sh 2        # or 3: 5 requests, edit the data, wait 11 seconds, see when the page changes
bash try-revalidate-now.sh       # /api/revalidate: the page changes right after the edit (version 3 is in place)
bash measure-speed.sh 2            # or 3: measure 10 consecutive requests
```

The scripts run on Git Bash (Windows) or macOS/Linux, port 3100. They need Node.js 22.18+.
The server is `next start` running on this machine, not Vercel, so the numbers only compare the versions with each other.
