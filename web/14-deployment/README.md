# Episode 14 — Deploy the blog to Vercel: environment variables, preview, rollback

Continues episode 13. The code passed CI, but it has not reached readers yet. This episode does not deploy anything new: it writes two scripts that check before and after a deploy, then runs them on the real Tech Notes blog (the `tech-notes` repo, already deployed to Vercel).

**Important note:**
- `check-env.ts` runs on the blog repo for a real result (no variable is missing). The tests use fake data to prove the script catches mistakes.
- `check-after-deploy.ts` was run on (1) the `next build && next start` build on my machine (`VERCEL_ENV` not set, so it behaves like a preview), and (2) the real production site with a few GET requests. I did **not** try a rollback and I have no real Vercel preview address.

- `check-env.ts` (+ test): compares the environment variables the code uses with `.env.example`. It only sees `process.env.NAME` and `env.NAME`.
- `check-after-deploy.ts` (+ test): a few main pages return 200 and have a `<title>`; production is not noindex and does not point back to localhost; preview is noindex.
- 16 tests in total.

```bash
node check-env.ts ../../../tech-notes                    # the path to your own blog repo
node check-after-deploy.ts http://localhost:3400 preview   # sau: npm run build && npx next start -p 3400 trong repo blog
node check-after-deploy.ts https://www.technotes.asia production
node --test check-env.test.ts check-after-deploy.test.ts
```

Needs Node.js 22.18+. No `npm install` needed.
