import assert from "node:assert/strict";
import { mkdtempSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { test } from "node:test";
import { runChecks } from "./check.ts";

// A fake project with only three scripts and arbitrary exit codes, to try how check.ts handles green/red without running the real tsc or tests.
const project = (code: { kind: number; test: number; claude: number }) => {
  const d = mkdtempSync(join(tmpdir(), "check-"));
  const command = (m: number, text: string) => `node -e "console.error('${text}'); process.exit(${m})"`;
  writeFileSync(
    join(d, "package.json"),
    JSON.stringify({ scripts: { "check-types": command(code.kind, "error kind"), test: command(code.test, "not ok 1"), "check-claude-md": command(code.claude, "error claude") } }),
  );
  return d;
};

test("all three green gives passed = true and three ✓ lines", () => {
  const { passed, lines } = runChecks(false, project({ kind: 0, test: 0, claude: 0 }));
  assert.equal(passed, true);
  assert.equal(lines.filter((d) => d.startsWith("✓")).length, 3);
});

test("by default it stops at the first failing step and does not run the later ones", () => {
  const { passed, lines } = runChecks(false, project({ kind: 1, test: 1, claude: 1 }));
  assert.equal(passed, false);
  assert.equal(lines.length, 1);
  assert.match(lines[0]!, /^✗ Type check/);
});

test("--all runs all three steps and reports each failing step", () => {
  const { passed, lines } = runChecks(true, project({ kind: 1, test: 0, claude: 1 }));
  assert.equal(passed, false);
  assert.deepEqual(lines.map((d) => d[0]), ["✗", "✓", "✗"]);
});

test("a failing step shows the line saying what the error is, not only the tail of the output", () => {
  const { lines } = runChecks(false, project({ kind: 0, test: 1, claude: 0 }));
  assert.match(lines[1]!, /not ok 1/);
});
