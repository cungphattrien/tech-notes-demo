import assert from "node:assert/strict";
import { test } from "node:test";
import { settle, readLog, record, writeLog, summarize, type Item } from "./predictions.ts";
import { parseNumstat, checkDiff, LINE_THRESHOLD } from "./check-diff.ts";

const codesOf = (found: ReturnType<typeof checkDiff>) => found.map((p) => p.code);

test("parseNumstat reads added, removed, path; a binary file written as '-' counts as 0 lines; a path with spaces is kept as is", () => {
  assert.deepEqual(parseNumstat("10\t2\tsrc/a.ts\n-\t-\timage.png\n1\t1\tmy folder/b c.ts\n"), [
    { added: 10, removed: 2, path: "src/a.ts" },
    { added: 0, removed: 0, path: "image.png" },
    { added: 1, removed: 1, path: "my folder/b c.ts" },
  ]);
});

test("changing code without changing tests is reported, changing tests as well is not", () => {
  assert.deepEqual(codesOf(checkDiff(parseNumstat("5\t1\tsrc/a.ts"))), ["code-without-test"]);
  assert.deepEqual(codesOf(checkDiff(parseNumstat("5\t1\tsrc/a.ts\n8\t0\tsrc/a.test.ts"))), []);
});

test("changing only docs or tests is not reported as changing code without tests", () => {
  assert.deepEqual(codesOf(checkDiff(parseNumstat("5\t1\tREADME.md"))), []);
  assert.deepEqual(codesOf(checkDiff(parseNumstat("5\t1\tsrc/a.test.ts"))), []);
});

test("tests removed more than added is reported, added more than removed is not", () => {
  assert.ok(codesOf(checkDiff(parseNumstat("1\t40\tsrc/a.test.ts"))).includes("removed-tests"));
  assert.ok(!codesOf(checkDiff(parseNumstat("40\t1\tsrc/a.test.ts"))).includes("removed-tests"));
});

test(`a diff of exactly ${LINE_THRESHOLD} lines is not reported yet, ${LINE_THRESHOLD + 1} lines is`, () => {
  assert.ok(!codesOf(checkDiff(parseNumstat(`${LINE_THRESHOLD}\t0\tdoc.md`))).includes("large-diff"));
  assert.ok(codesOf(checkDiff(parseNumstat(`${LINE_THRESHOLD + 1}\t0\tdoc.md`))).includes("large-diff"));
});

test("sensitive files: .env, package.json, lockfile, CI, .sql are reported; .env.example is not", () => {
  for (const f of [".env", ".env.local", "package.json", "web/package-lock.json", ".github/workflows/ci.yml", "db/001.sql", "tsconfig.json", "vercel.json"]) {
    assert.ok(codesOf(checkDiff(parseNumstat(`1\t0\t${f}`))).includes("sensitive-file"), f);
  }
  assert.ok(!codesOf(checkDiff(parseNumstat("1\t0\t.env.example"))).includes("sensitive-file"));
});

test("spread over many files (over 20) is reported", () => {
  const many = Array.from({ length: 21 }, (_, i) => `1\t0\tdoc/${i}.md`).join("\n");
  assert.ok(codesOf(checkDiff(parseNumstat(many))).includes("many-files"));
  assert.ok(!codesOf(checkDiff(parseNumstat(many.split("\n").slice(0, 20).join("\n")))).includes("many-files"));
});

test("an empty diff has no signals", () => {
  assert.deepEqual(checkDiff([]), []);
});

test("known limit: removing a test and adding a meaningless test with more lines goes unseen by the checker", () => {
  assert.deepEqual(codesOf(checkDiff(parseNumstat("5\t0\tsrc/a.ts\n50\t3\tsrc/a.test.ts"))), []);
});

test("guess-first log: record, settle, summary", () => {
  let log: Item[] = [];
  log = record(log, "Add the /xoa command", "AI will add a function that deletes the last expense and a test for it, without touching bot.ts");
  log = record(log, "Fix the 35 nghìn bug", "AI will fix the regex in categorize.ts, the old tests stay green");
  log = settle(log, 1, "right");
  log = settle(log, 2, "wrong", "AI changed the whole amount-reading function and broke 2 old tests");
  assert.deepEqual(summarize(log), ["2 items, 2 settled, 0 not settled.", "Guessed right 1, partly right 0, wrong 1 (50% completely right).", "  #2 Fix the 35 nghìn bug: wrong. AI changed the whole amount-reading function and broke 2 old tests"]);
});

test("a prediction that is too short is rejected, and a wrong guess without a note saying why is also rejected", () => {
  assert.throws(() => record([], "task", "ok"), /too short/);
  const log = record([], "task", "AI will add a function and a test for that function");
  assert.throws(() => settle(log, 1, "wrong"), /must have a note/);
});

test("once settled it cannot be changed; a missing item gives an error", () => {
  let log = record([], "task", "AI will add a function and a test for that function");
  log = settle(log, 1, "right");
  assert.throws(() => settle(log, 1, "wrong", "x"), /cannot be changed/);
  assert.throws(() => settle(log, 9, "right"), /There is no item number 9/);
});

test("reading and writing the log back and forth changes nothing", () => {
  const log = record([], "task", "AI will add a function and a test for that function");
  assert.deepEqual(readLog(writeLog(log)), log);
});
