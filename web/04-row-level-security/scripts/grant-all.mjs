// The quick fix (do not do this): the page says "permission denied", so grant everything to anon.
import { countPosts, createDb, asAnon } from "./fake-supabase.mjs";

const db = await createDb(2); // the two migrations from the previous episode: the posts table and the tags column, no RLS yet

await asAnon(db, "Before the grant, anon reads posts", "select slug from public.posts");

await db.exec("grant all on public.posts to anon;");
console.log("\n-- ran: grant all on public.posts to anon --\n");

await asAnon(db, "anon reads posts", "select slug, status from public.posts order by id");
await asAnon(db, "anon edits a title", "update public.posts set title = 'Blog này đã bị sửa' where slug = 'xin-chao' returning slug, title");
await asAnon(db, "anon deletes a post", "delete from public.posts where slug = 'vi-sao-viet-blog'");
console.log(`\nPosts left in the table: ${await countPosts(db)}`);
