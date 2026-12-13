# Episode 12 — Newsletter sign-up without a paid service

Continues episode 11. Readers come and go, so the blog needs a way for them to leave an email. This episode compares two ways to build the subscriber table (letting the browser write directly, and opening only one `subscribe()` function, as the Tech Notes blog does today), then tries the form's robot filter.

No Supabase needed: `@electric-sql/pglite` runs a real Postgres right inside Node. `migration.sql` is the blog's real migration (`supabase/migrations/20261104113040_newsletter_subscribers.sql`), and `environment.sql` recreates the two roles `anon`, `authenticated` and the function `auth.jwt()` that Supabase has built in. Every email is fake (`example.com`).

- `src/newsletter.ts`: pure functions (email validation, robot detection, sign-up source) with the same idea as `src/lib/newsletter.ts` of the blog.
- `run.ts`: way 1 (anon writes and reads the table directly), way 1b (drop the read policy but it still leaks through the duplicate error) and way 2 (the real migration), including unsubscribing and the cap of 30 sign-ups per minute.
- `try-robot.ts`: five fake form submissions through the robot filter.
- `src/newsletter.test.ts`: 12 test.

```bash
npm install
node run.ts
node try-robot.ts
node --test src/newsletter.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly). The React form and the Server Action of the blog live in the `tech-notes` repo and do not run here.
