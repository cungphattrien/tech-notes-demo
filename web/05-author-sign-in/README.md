# Episode 5 — Author sign-in and permissions

The fourth migration lets a signed-in user with `app_metadata.role = 'author'` read every post and insert, edit and delete posts.
`policy-tests/` holds two wrong policy sets for comparison: "any signed-in user may write" and "check `user_metadata`".

```bash
npm install                  # installs only PGlite: a real Postgres running inside Node, no Docker needed
node scripts/try-permissions.mjs   # three policy sets x four people: who sees what, who can edit and insert posts
```

`scripts/fake-supabase.mjs` creates the two roles `anon`, `authenticated` and the two functions `auth.jwt()`, `auth.uid()`
(Supabase has them built in, PGlite does not). It does not verify the JWT signature: the script writes the JWT content itself.

What is left: the post page calls the database on every view. Next episode: ISR.
