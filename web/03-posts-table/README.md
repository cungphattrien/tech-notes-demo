# Episode 3 — Designing the posts table on Supabase and writing the migration

Posts move from `src/content/posts.ts` into the `posts` table. The table is created by a migration (an SQL file kept in Git),
not by clicking in the Dashboard.

```bash
npm install                        # installs only PGlite: a real Postgres running inside Node, no Docker needed
node scripts/loose-table.mjs     # the first approach: an all-text table that accepts any bad data
node scripts/run-migration.mjs    # runs the two migrations + the seed, then retries the bad data
node scripts/add-column-wrong.mjs      # add a column to a table that already has data: the wrong way and the right way
```

With a real Supabase (needs the Supabase CLI; a local `db reset` needs Docker):

```bash
npx supabase migration new tao_bang_bai_viet   # creates an empty file in supabase/migrations/
npx supabase db reset                          # local: reruns every migration, then seed.sql
npx supabase db push                           # pushes the migrations to the linked project
```

What is left: the table does not have Row Level Security yet. Since 30/10/2026 Supabase no longer opens new tables to the Data API by itself,
so for the page to read, you must `grant`; granting write access to `anon` by mistake lets anyone with the key edit posts. Next episode: RLS.
