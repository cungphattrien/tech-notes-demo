// RLS on but no policy written: anon may select, but sees no row.
import { countPosts, createDb, asAnon } from "./fake-supabase.mjs";

const db = await createDb(2);
await db.exec(`
  grant select on public.posts to anon;
  alter table public.posts enable row level security;
`);

await asAnon(db, "anon counts posts", "select count(*)::int as post_count from public.posts");
console.log(`Posts really in the table: ${await countPosts(db)}`);
