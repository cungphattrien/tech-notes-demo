// Two ways to build the newsletter subscriber table, run on a real Postgres (PGlite runs right inside Node, no Supabase needed).
// Run: node run.ts
import { PGlite } from "@electric-sql/pglite";
import { readFileSync } from "node:fs";

async function setUpEnvironment() {
  const db = new PGlite();
  await db.exec(readFileSync("environment.sql", "utf8"));
  return db;
}

const errorOf = async (action: () => Promise<unknown>) => {
  try {
    await action();
    return "no error";
  } catch (e) {
    const err = e as { message: string; code?: string };
    return `error ${err.code}: ${err.message}`;
  }
};

// ---------- Way 1: let the browser write straight into the table ----------
console.log("=== Way 1: a table where the role anon can insert and select directly ===");
{
  const db = await setUpEnvironment();
  await db.exec(`
    create table public.subscribers (id bigint generated always as identity primary key, email text unique not null);
    alter table public.subscribers enable row level security;
    create policy "anyone can insert" on public.subscribers for insert to anon with check (true);
    create policy "anyone can read"   on public.subscribers for select to anon using (true);
    grant insert, select on public.subscribers to anon;
  `);
  await db.exec("set role anon");
  for (const email of ["an@example.com", "binh@example.com", "chi@example.com"]) {
    await db.query("insert into public.subscribers (email) values ($1)", [email]);
  }
  // A stranger with only the public key of the site reads the whole list:
  const leaked = await db.query("select email from public.subscribers order by id");
  console.log("A stranger can read:", leaked.rows.map((r) => (r as { email: string }).email).join(", "));
}

// ---------- Way 1b: drop the read policy to be safe? ----------
console.log("\n=== Way 1b: drop the read policy, allow insert only ===");
{
  const db = await setUpEnvironment();
  await db.exec(`
    create table public.subscribers (id bigint generated always as identity primary key, email text unique not null);
    alter table public.subscribers enable row level security;
    create policy "anyone can insert" on public.subscribers for insert to anon with check (true);
    grant insert on public.subscribers to anon;
  `);
  await db.exec("set role anon");
  await db.query("insert into public.subscribers (email) values ('an@example.com')");
  console.log("anon reads the table:", await errorOf(() => db.query("select email from public.subscribers")));
  console.log("anon adds an existing email:", await errorOf(() => db.query("insert into public.subscribers (email) values ('an@example.com')")));
  console.log("anon adds a new email:", await errorOf(() => db.query("insert into public.subscribers (email) values ('moi@example.com')")));
}

// ---------- Way 2: the blog's real migration ----------
console.log("\n=== Way 2: the blog's real migration (only calls the subscribe function) ===");
{
  const db = await setUpEnvironment();
  await db.exec(readFileSync("migration.sql", "utf8"));
  await db.exec("set role anon");

  console.log("anon selects directly:", await errorOf(() => db.query("select * from public.subscribers")));
  console.log("anon subscribes 'An@Example.com ':", await errorOf(() => db.query("select public.subscribe($1, $2)", ["An@Example.com ", "/bai-viet/lam-blog-ca-nhan-0d"])));
  console.log("anon subscribes again 'an@example.com':", await errorOf(() => db.query("select public.subscribe($1)", ["an@example.com"])));
  console.log("anon subscribes with a bad email 'not-an-email':", await errorOf(() => db.query("select public.subscribe($1)", ["not-an-email"])));

  await db.exec("reset role");
  const rows = (await db.query("select email, source, status, unsubscribe_token from public.subscribers")).rows as {
    email: string; source: string; status: string; unsubscribe_token: string;
  }[];
  console.log("The author sees:", rows.map(({ email, source, status }) => ({ email, source, status })));

  await db.exec("set role anon");
  console.log("Unsubscribe with the token:", (await db.query("select public.unsubscribe($1) as ok", [rows[0].unsubscribe_token])).rows);
  await db.exec("reset role");
  console.log("Status after unsubscribing:", (await db.query("select status, unsubscribed_at is not null as has_unsubscribed_at from public.subscribers")).rows);

  await db.exec("set role anon");
  await db.query("select public.subscribe($1)", ["an@example.com"]);
  await db.exec("reset role");
  console.log("Subscribe again after unsubscribing:", (await db.query("select status, unsubscribed_at from public.subscribers")).rows);

  // Overflow guard: 30 sign-ups in one minute is enough, the 31st is rejected.
  await db.exec("set role anon");
  let firstRejected = 0;
  for (let i = 2; i <= 40; i++) {
    const res = await errorOf(() => db.query("select public.subscribe($1)", [`nguoi${i}@example.com`]));
    if (res !== "no error") {
      firstRejected = i;
      console.log(`Sign-up number ${i} in one minute:`, res);
      break;
    }
  }
  await db.exec("reset role");
  console.log("Rows in the table:", (await db.query("select count(*)::int as n from public.subscribers")).rows, "(rejected attempt:", firstRejected + ")");
}
