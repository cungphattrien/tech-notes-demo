// Builds a minimal Supabase-like database with PGlite (a real Postgres running inside Node).
// Supabase has the roles anon, authenticated and the functions auth.jwt(), auth.uid() built in; here we create them ourselves.
import { readdirSync, readFileSync } from "node:fs";
import { PGlite } from "@electric-sql/pglite";

// On Supabase every request carries a JWT. The API layer decodes it, puts the content (claims) into the session setting
// request.jwt.claims, and only then runs the SQL. auth.jwt() just reads that setting back.
const FAKE_AUTH = `
  create role anon nologin;
  create role authenticated nologin;
  create schema auth;
  grant usage on schema auth to anon, authenticated;
  create function auth.jwt() returns jsonb language sql stable as $$
    select coalesce(nullif(current_setting('request.jwt.claims', true), ''), '{}')::jsonb $$;
  create function auth.uid() returns uuid language sql stable as $$
    select nullif(auth.jwt() ->> 'sub', '')::uuid $$;
`;

// migrationCount: how many of the first migration files (in name order) to run, then run seed.sql.
// extraSql: one more SQL file run last, used to try a policy set that is not in a migration yet.
export async function createDb(migrationCount, extraSql) {
  const db = new PGlite();
  await db.exec(FAKE_AUTH);
  for (const file of readdirSync("supabase/migrations").sort().slice(0, migrationCount)) {
    await db.exec(readFileSync(`supabase/migrations/${file}`, "utf8"));
  }
  await db.exec(readFileSync("supabase/seed.sql", "utf8"));
  if (extraSql) await db.exec(readFileSync(extraSql, "utf8"));
  return db;
}

// Runs one SQL statement as if it came from a specific person. claims = null is a person who is not signed in (role anon);
// with claims it is a signed-in person (role authenticated) with exactly that JWT content.
// Returns a short string: the result, the number of rows affected, or the Postgres error.
export async function runAs(db, claims, sql) {
  await db.query("select set_config('request.jwt.claims', $1, false)", [claims ? JSON.stringify(claims) : ""]);
  await db.exec(`set role ${claims ? "authenticated" : "anon"}`);
  try {
    const res = await db.query(sql);
    if (res.rows.length > 0) return res.rows.map((r) => Object.values(r).join(" | ")).join("; ");
    return `${res.affectedRows ?? 0} rows`;
  } catch (error) {
    return `ERROR ${error.message}`;
  } finally {
    await db.exec("reset role");
  }
}
