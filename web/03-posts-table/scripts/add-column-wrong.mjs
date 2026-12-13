// Add a column to a table that ALREADY has data: the wrong way first, then the right way.
import { readFileSync } from "node:fs";
import { PGlite } from "@electric-sql/pglite";

const db = new PGlite();
await db.exec(readFileSync("supabase/migrations/20261110080000_create_posts_table.sql", "utf8"));
await db.exec(readFileSync("supabase/seed.sql", "utf8"));
console.log("The posts table has 2 posts.\n");

try {
  await db.exec("alter table public.posts add column tags text[] not null;");
  console.log("way 1 worked");
} catch (error) {
  console.log(`way 1 (not null, no default) failed: ${error.message}`);
}

await db.exec(readFileSync("supabase/migrations/20261110090000_add_post_tags.sql", "utf8"));
console.log("way 2 (not null default '{}') worked");

// The old app version does not know the tags column: its insert statement does not mention tags.
await db.query("insert into public.posts (slug, title) values ('bai-tu-app-cu', 'Bài thêm từ bản app cũ')");
const rows = await db.query("select slug, tags from public.posts order by id");
for (const row of rows.rows) console.log(`  ${row.slug}: tags = ${JSON.stringify(row.tags)}`);
