// Builds a minimal Supabase-like database with PGlite (a real Postgres running inside Node).
// Supabase creates the roles anon and authenticated for you; here we create them ourselves so it runs on a laptop.
import { readdirSync, readFileSync } from "node:fs";
import { PGlite } from "@electric-sql/pglite";

// migrationCount: how many of the first migration files (in name order) to run, then run seed.sql.
export async function createDb(migrationCount) {
  const db = new PGlite();
  await db.exec("create role anon nologin; create role authenticated nologin;");
  for (const file of readdirSync("supabase/migrations").sort().slice(0, migrationCount)) {
    await db.exec(readFileSync(`supabase/migrations/${file}`, "utf8"));
  }
  await db.exec(readFileSync("supabase/seed.sql", "utf8"));
  return db;
}

// Runs one SQL statement as anon (a reader who is not signed in), then restores the original role.
// Prints the number of rows returned / affected, or the Postgres error message.
export async function asAnon(db, label, sql) {
  await db.exec("set role anon");
  try {
    const res = await db.query(sql);
    const details = res.rows.length > 0 ? res.rows.map((r) => Object.values(r).join(" | ")).join("; ") : `${res.affectedRows ?? 0} rows affected`;
    console.log(`${label}: ${details}`);
  } catch (error) {
    console.log(`${label}: ERROR ${error.message}`);
  } finally {
    await db.exec("reset role");
  }
}

export async function countPosts(db) {
  const res = await db.query("select count(*)::int as n from public.posts");
  return res.rows[0].n;
}
