// Tries three policy sets with four people, each doing three things: count visible posts, edit a title, insert a post.
import { runAs, createDb } from "./fake-supabase.mjs";

// The JWT content (claims) of each person. Supabase creates this part itself when a user signs in.
const PEOPLE = [
  ["stranger, not signed in", null],
  ["visitor who just signed up", { sub: "00000000-0000-0000-0000-000000000002", role: "authenticated", app_metadata: {}, user_metadata: {} }],
  ["visitor who writes role=author into user_metadata themselves", { sub: "00000000-0000-0000-0000-000000000003", role: "authenticated", app_metadata: {}, user_metadata: { role: "author" } }],
  ["author (app_metadata.role=author)", { sub: "00000000-0000-0000-0000-000000000001", role: "authenticated", app_metadata: { role: "author" }, user_metadata: {} }],
];

const BO_POLICY = [
  ["A. Any signed-in user may write", 3, "policy-tests/a-any-signed-in-user-writes.sql"],
  ["B. Check user_metadata", 3, "policy-tests/b-user-metadata.sql"],
  ["C. Check app_metadata (the fourth migration)", 4, undefined],
];

for (const [name, migrationCount, extraSql] of BO_POLICY) {
  console.log(`=== ${name} ===`);
  for (const [person, claims] of PEOPLE) {
    const db = await createDb(migrationCount, extraSql); // a new database per person, so nobody sees anyone else's changes
    const seen = await runAs(db, claims, "select count(*)::int from public.posts");
    const edited = await runAs(db, claims, "update public.posts set title = 'Đã bị sửa' where slug = 'xin-chao'");
    const inserted = await runAs(db, claims, "insert into public.posts (slug, title) values ('bai-moi', 'Bài mới')");
    console.log(`${person}\n    sees ${seen} posts | edit: ${edited} | insert: ${inserted}`);
  }
  console.log();
}
