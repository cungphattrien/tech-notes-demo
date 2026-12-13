// The first approach: create the table the "quick" way, every column is text and nullable.
// Runs on PGlite (a real Postgres inside Node), no Docker or Supabase account needed.
import { PGlite } from "@electric-sql/pglite";

const db = new PGlite();
await db.exec(`
  create table posts (id serial primary key, slug text, title text, body text, status text, published_at text);
`);

const rows = [
  ["Xin Chao", "Xin chào", "published", "2026-11-03"],
  ["vi-sao-viet-blog", "Vì sao mình viết blog", "publised", "2026-11-04"],
  ["bai-chua-xong", "Bài chưa xong", "published", null],
  ["xin-chao", "Xin chào (bản trùng)", "published", "03/11/2026"],
];
for (const [slug, title, status, publishedAt] of rows) {
  await db.query("insert into posts (slug, title, status, published_at) values ($1, $2, $3, $4)", [slug, title, status, publishedAt]);
  console.log(`saved: ${slug} | ${status} | ${publishedAt}`);
}

const homePage = await db.query("select slug from posts where status = 'published' order by published_at desc");
console.log(`\nHome page (status = 'published', newest first): ${homePage.rows.map((r) => r.slug).join(", ")}`);
