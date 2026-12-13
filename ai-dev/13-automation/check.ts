// One command in place of the three jobs I used to type by hand before each commit: type check, run tests, check CLAUDE.md.
// By default it stops at the first failing step (no need to look further once it is red). `--all` runs all three to see every error at once.
// Run: node check.ts [--all]      (or npm run check)
import { spawnSync } from "node:child_process";

export const STEPS = [
  { name: "Type check", command: "npm run check-types --silent" },
  { name: "Test", command: "npm test --silent" },
  { name: "CLAUDE.md still matches", command: "npm run check-claude-md --silent" },
];

// Prefer the lines that say what the error is ("not ok", "error"); if there are none, take the tail of the output.
const tail = (text: string, lineCount = 6) => {
  const lines = text.trim().split(/\r?\n/);
  const error = lines.filter((d) => /not ok|error|✗/i.test(d));
  return (error.length > 0 ? error : lines).slice(-lineCount).map((d) => "      " + d.trim()).join("\n");
};

export function runChecks(all: boolean, cwd = process.cwd()): { passed: boolean; lines: string[] } {
  const lines: string[] = [];
  let passed = true;
  for (const step of STEPS) {
    const startedAt = Date.now();
    const result = spawnSync(step.command, { cwd, shell: true, encoding: "utf8" });
    const seconds = ((Date.now() - startedAt) / 1000).toFixed(1);
    if (result.status === 0) {
      lines.push(`✓ ${step.name} (${seconds}s)`);
      continue;
    }
    passed = false;
    lines.push(`✗ ${step.name} (${seconds}s)\n${tail(result.stdout + result.stderr)}`);
    if (!all) break;
  }
  return { passed, lines };
}

if (process.argv[1]?.endsWith("check.ts")) {
  const { passed, lines } = runChecks(process.argv.includes("--all"));
  for (const d of lines) console.log(d);
  console.log(passed ? "\nGreen: you can commit." : "\nRed: fix it and run again.");
  process.exitCode = passed ? 0 : 1;
}
