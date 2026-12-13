// Runs all three migrations (with RLS and the policy), then tries every operation as anon.
import { countPosts, createDb, asAnon } from "./fake-supabase.mjs";

const db = await createDb(3);
console.log(`The posts table has ${await countPosts(db)} posts: 2 published, 1 draft, 1 scheduled for 2030.\n`);

await asAnon(db, "anon reads posts", "select slug from public.posts order by published_at desc");
await asAnon(db, "anon asks for the draft directly", "select count(*)::int as row_count from public.posts where slug = 'bai-dang-viet-do'");
await asAnon(db, "anon edits a title", "update public.posts set title = 'Blog này đã bị sửa' where slug = 'xin-chao'");
await asAnon(db, "anon deletes a post", "delete from public.posts where slug = 'vi-sao-viet-blog'");
await asAnon(db, "anon inserts a post", "insert into public.posts (slug, title) values ('bai-la', 'Bài lạ')");

// Suppose one day someone grants everything to anon by mistake. RLS is still there.
await db.exec("grant all on public.posts to anon;");
console.log("\n-- by mistake, ran: grant all on public.posts to anon --\n");

await asAnon(db, "anon reads posts", "select slug from public.posts order by published_at desc");
await asAnon(db, "anon edits a title", "update public.posts set title = 'Blog này đã bị sửa' where slug = 'xin-chao'");
await asAnon(db, "anon deletes a post", "delete from public.posts where slug = 'vi-sao-viet-blog'");
await asAnon(db, "anon inserts a post", "insert into public.posts (slug, title) values ('bai-la', 'Bài lạ')");

const titleRow = await db.query("select title from public.posts where slug = 'xin-chao'");
console.log(`\nPosts left: ${await countPosts(db)}. Title of the post xin-chao: ${titleRow.rows[0].title}`);
