import assert from "node:assert/strict";
import { test } from "node:test";
import { createHandover } from "./handover.ts";

const audit = [
  { question: "Is there CI?", status: "missing" as const, note: "No workflow found." },
  { question: "Are there keys in the code?", status: "warning" as const, note: "There may be a key in a.ts." },
  { question: "Are there tests?", status: "pass" as const, note: "Yes." },
];

test("the handover has all five sections in order", () => {
  const md = createHandover({ name: "demo", scripts: { start: "node a.ts" }, commits: [], audit });
  const headings = [...md.matchAll(/^## (.+)$/gm)].map((m) => m[1]);
  assert.deepEqual(headings, ["Run the project", "Recent work", "Missing", "Watch out", "What the machine does not know"]);
});

test("only start and test have the short form, other scripts need 'run'", () => {
  const md = createHandover({ name: "demo", scripts: { start: "a", test: "b", setup: "c" }, commits: [], audit: [] });
  assert.match(md, /- `npm start`: a/);
  assert.match(md, /- `npm test`: b/);
  assert.match(md, /- `npm run setup`: c/);
  assert.doesNotMatch(md, /`npm setup`/);
});

test("a missing question goes to 'Missing', a warning to 'Watch out', a passing question appears nowhere", () => {
  const md = createHandover({ name: "demo", scripts: {}, commits: [], audit });
  const [missingSection, watchSection] = md.split(/^## /m).slice(3);
  assert.match(missingSection!, /Is there CI\?/);
  assert.match(watchSection!, /Are there keys in the code\?/);
  assert.doesNotMatch(md, /Are there tests\?/);
});

test("commits are listed with date and hash; with no commits it says clearly that the history could not be read", () => {
  const out = createHandover({ name: "d", scripts: {}, commits: [{ hash: "abc123", date: "2026-11-14", subject: "episode 13: README" }], audit: [] });
  assert.match(out, /- 2026-11-14 \(abc123\): episode 13: README/);
  assert.match(createHandover({ name: "d", scripts: {}, commits: [], audit: [] }), /Cannot read the Git history/);
});

test("with nothing missing and no warnings it says so instead of leaving a section empty", () => {
  const md = createHandover({ name: "d", scripts: {}, commits: [], audit: [] });
  assert.match(md, /Nothing missing/);
  assert.match(md, /No warnings/);
});

test("it always says that the reasons for decisions and the contact person must be written by hand, and never invents a person's name", () => {
  const md = createHandover({ name: "d", scripts: {}, commits: [], audit: [] });
  assert.match(md, /write this part by hand/);
  assert.doesNotMatch(md, /contact:/i);
});
