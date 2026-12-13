// Runs the files in supabase/migrations in name order, then seed.sql, on PGlite.
// Then retries exactly the four bad rows of the "quick" table.
import { readdirSync, readFileSync } from "node:fs";
import { PGlite } from "@electric-sql/pglite";

const db = new PGlite();
for (const file of readdirSync("supabase/migrations").sort()) {
  await db.exec(readFileSync(`supabase/migrations/${file}`, "utf8"));
  console.log(`migration ok: ${file}`);
}
await db.exec(readFileSync("supabase/seed.sql", "utf8"));
console.log("seed ok: supabase/seed.sql\n");

const badRows = [
  ["Xin Chao", "Xin chào", "published", "2026-11-03"],
  ["vi-sao-viet-blog-2", "Vì sao mình viết blog", "publised", "2026-11-04"],
  ["bai-chua-xong", "Bài chưa xong", "published", null],
  ["xin-chao", "Xin chào (bản trùng)", "published", "2026-11-03"],
  ["ngay-sai", "Ngày viết kiểu Việt", "published", "13/11/2026"],
  ["ngay-03-11", "Ngày 3 tháng 11 viết kiểu Việt", "published", "03/11/2026"],
];
for (const [slug, title, status, publishedAt] of badRows) {
  try {
    await db.query("insert into public.posts (slug, title, status, published_at) values ($1, $2, $3, $4)", [slug, title, status, publishedAt]);
    const { rows } = await db.query("select published_at::date::text as day from public.posts where slug = $1", [slug]);
    console.log(`saved ${slug}, but published_at = ${rows[0].day}`);
  } catch (error) {
    console.log(`rejected ${slug}: ${error.message}`);
  }
}

const before = await db.query("select updated_at from public.posts where slug = 'xin-chao'");
await db.query("update public.posts set title = 'Xin chào!' where slug = 'xin-chao'");
const after = await db.query("select updated_at from public.posts where slug = 'xin-chao'");
console.log(`\nupdated_at changes by itself when a post is edited: ${before.rows[0].updated_at.getTime() !== after.rows[0].updated_at.getTime()}`);

const homePage = await db.query("select slug, tags from public.posts where status = 'published' order by published_at desc");
console.log(`Home page: ${homePage.rows.map((r) => `${r.slug} (tags: ${JSON.stringify(r.tags)})`).join(", ")}`);
