import assert from "node:assert/strict";
import { mkdtempSync, readFileSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { test } from "node:test";
import { createEnv } from "./setup.ts";

const newDir = () => {
  const d = mkdtempSync(join(tmpdir(), "setup-"));
  writeFileSync(join(d, ".env.example"), "PORT=3000\nORDER_API_KEY=\n");
  return d;
};

test("creates .env and fills in a 48-character hex key", () => {
  const d = newDir();
  assert.equal(createEnv(d), "da-tao");
  const env = readFileSync(join(d, ".env"), "utf8");
  assert.match(env, /^PORT=3000$/m);
  assert.match(env, /^ORDER_API_KEY=[0-9a-f]{48}$/m);
});

test("running it a second time keeps .env, the key does not change", () => {
  const d = newDir();
  createEnv(d);
  const before = readFileSync(join(d, ".env"), "utf8");
  assert.equal(createEnv(d), "da-co");
  assert.equal(readFileSync(join(d, ".env"), "utf8"), before);
});

test("two different machines get two different keys", () => {
  const a = newDir();
  const b = newDir();
  createEnv(a);
  createEnv(b);
  assert.notEqual(readFileSync(join(a, ".env"), "utf8"), readFileSync(join(b, ".env"), "utf8"));
});
