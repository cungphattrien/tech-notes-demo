// Run: node --test src/newsletter.test.ts
import { PGlite } from "@electric-sql/pglite";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { before, test } from "node:test";

import { MIN_FILL_MS, emailProblem, looksAutomated, normalizeEmail, signupSource } from "./newsletter.ts";

const NOW = 1_700_000_000_000;

test("normalizeEmail trims whitespace and lowercases", () => {
  assert.equal(normalizeEmail("  An@Example.COM "), "an@example.com");
});

test("emailProblem: empty, missing @, missing domain, too long, valid", () => {
  assert.equal(emailProblem("   "), "emailMissing");
  assert.equal(emailProblem("an.example.com"), "emailInvalid");
  assert.equal(emailProblem("an@example"), "emailInvalid");
  assert.equal(emailProblem(`${"a".repeat(250)}@x.vn`), "emailInvalid");
  assert.equal(emailProblem("an@example.com"), null);
});

test("looksAutomated: a hidden field with text means a robot", () => {
  assert.equal(looksAutomated({ honeypot: "http://x.example", startedAt: String(NOW - 9000), now: NOW }), true);
});

test("looksAutomated: filling in faster than MIN_FILL_MS is a robot, exactly at the threshold is a person", () => {
  assert.equal(looksAutomated({ honeypot: "", startedAt: String(NOW - (MIN_FILL_MS - 1)), now: NOW }), true);
  assert.equal(looksAutomated({ honeypot: "", startedAt: String(NOW - MIN_FILL_MS), now: NOW }), false);
});

test("looksAutomated: with no timestamp we do not penalise the user", () => {
  assert.equal(looksAutomated({ honeypot: "", startedAt: "", now: NOW }), false);
});

test("signupSource only accepts paths inside the site", () => {
  assert.equal(signupSource("/bai-viet/abc"), "/bai-viet/abc");
  assert.equal(signupSource("https://x.example"), "");
  assert.equal(signupSource("//x.example"), "");
});

// ---- The database part, runs the real migration on PGlite ----
let db: PGlite;
before(async () => {
  db = new PGlite();
  await db.exec(readFileSync("environment.sql", "utf8"));
  await db.exec(readFileSync("migration.sql", "utf8"));
});

const asRole = async (role: string, action: () => Promise<unknown>) => {
  await db.exec(`set role ${role}`);
  try {
    return await action();
  } finally {
    await db.exec("reset role");
  }
};

test("database: anon cannot read the table, not even to check whether an email is already subscribed", async () => {
  await assert.rejects(asRole("anon", () => db.query("select email from public.subscribers")), /permission denied/);
});

test("database: subscribing again with the same email (different case) gives no error and adds no row", async () => {
  await asRole("anon", () => db.query("select public.subscribe($1)", ["Binh@Example.com"]));
  await asRole("anon", () => db.query("select public.subscribe($1)", [" binh@example.com "]));
  const { rows } = await db.query("select count(*)::int as n from public.subscribers where email = 'binh@example.com'");
  assert.equal((rows[0] as { n: number }).n, 1);
});

test("database: a bad email is rejected with code 22023", async () => {
  await assert.rejects(asRole("anon", () => db.query("select public.subscribe($1)", ["not-an-email"])), (e: { code?: string }) => e.code === "22023");
});

test("database: unsubscribe with the token, then subscribing again gives subscribed", async () => {
  await asRole("anon", () => db.query("select public.subscribe($1)", ["chi@example.com"]));
  const { rows } = await db.query("select unsubscribe_token from public.subscribers where email = 'chi@example.com'");
  const token = (rows[0] as { unsubscribe_token: string }).unsubscribe_token;
  const unsub = await asRole("anon", () => db.query("select public.unsubscribe($1) as ok", [token]));
  assert.equal((unsub.rows[0] as { ok: boolean }).ok, true);
  await asRole("anon", () => db.query("select public.subscribe($1)", ["chi@example.com"]));
  const after = await db.query("select status from public.subscribers where email = 'chi@example.com'");
  assert.equal((after.rows[0] as { status: string }).status, "subscribed");
});

test("database: an unknown token makes unsubscribe return false", async () => {
  const unsub = await asRole("anon", () => db.query("select public.unsubscribe($1) as ok", ["00000000-0000-0000-0000-000000000000"]));
  assert.equal((unsub.rows[0] as { ok: boolean }).ok, false);
});

test("database: the 31st sign-up in one minute is blocked with code 53400", async () => {
  const separateDb = new PGlite();
  await separateDb.exec(readFileSync("environment.sql", "utf8"));
  await separateDb.exec(readFileSync("migration.sql", "utf8"));
  await separateDb.exec("set role anon");
  for (let i = 1; i <= 30; i++) await separateDb.query("select public.subscribe($1)", [`n${i}@example.com`]);
  await assert.rejects(separateDb.query("select public.subscribe($1)", ["n31@example.com"]), (e: { code?: string }) => e.code === "53400");
});
