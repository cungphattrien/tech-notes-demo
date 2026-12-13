# Episode 4 — Row Level Security: whoever holds the key can only read published posts

The third migration grants `select` to `anon`, turns on RLS for the `posts` table and adds one policy:
readers only see `published` posts whose publish time has arrived.

```bash
npm install                            # installs only PGlite: a real Postgres running inside Node, no Docker needed
node scripts/grant-all.mjs             # the quick fix "grant all to anon": strangers read drafts, edit and delete posts
node scripts/rls-without-policy.mjs    # RLS on but no policy: no error, but no row is visible
node scripts/try-rls.mjs               # the right way: try read/update/delete/insert as anon, even after someone grants all by mistake
```

`scripts/fake-supabase.mjs` creates the two roles `anon` and `authenticated` (Supabase has them built in, PGlite does not)
and runs the SQL as `anon` with `set role`.

What is left: no role can write through the API, not even the author. Next episode: sign-in and policies for the author.
