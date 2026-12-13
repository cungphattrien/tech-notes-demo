// Build a temporary Git repo with the hooks installed, then try committing four times to see what the hook blocks and what it lets through.
// Run: node try-hook.ts
import { spawnSync } from "node:child_process";
import { appendFileSync, cpSync, mkdtempSync, symlinkSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";

const ROOT = process.cwd();
const repo = mkdtempSync(join(tmpdir(), "hook-"));
cpSync(ROOT, repo, { recursive: true, filter: (n) => !/(^|[\\/])(node_modules|\.git)$/.test(n) });
symlinkSync(join(ROOT, "node_modules"), join(repo, "node_modules"), "junction"); // share the libraries, no reinstall

const git = (...args: string[]) => spawnSync("git", args, { cwd: repo, encoding: "utf8" });
git("init", "-q", "-b", "main");
git("config", "user.name", "Demo");
git("config", "user.email", "demo@example.com");
git("add", "-A");
git("commit", "-q", "-m", "chore: initialize");
git("config", "core.hooksPath", "hooks"); // from now on Git runs the files in hooks/ instead of .git/hooks/

function attempt(label: string, message: string, ...extra: string[]) {
  git("add", "-A");
  const result = git("commit", "-m", message, ...extra);
  const out = (result.stdout + result.stderr).trim().split(/\r?\n/).filter((d) => !/^\[main|^ \d+ file|create mode|^ \d+ files/.test(d));
  console.log(`\n${label}\n$ git commit -m "${message}"${extra.length ? " " + extra.join(" ") : ""}\n  → ${result.status === 0 ? "COMMIT CREATED" : "COMMIT BLOCKED"}`);
  for (const d of out) console.log("    " + d);
}

const FILE = join(repo, "src", "categorize.ts");
appendFileSync(FILE, "\nenum Kind { Eat, Drink }\n");
attempt("1. Broken code (has an enum), good message", "fix(bot): add the Kind type");
git("checkout", "HEAD", "--", "src/categorize.ts"); // remove the enum, return the file to how it was at the first commit
appendFileSync(FILE, "\n// added a comment line\n");
attempt("2. Fine code, vague message", "fix");
attempt("3. Fine code, message in the right form", "docs(bot): add a comment");
appendFileSync(FILE, "\nenum Kind { Eat, Drink }\n");
attempt("4. Broken code but the hook is skipped", "feat(bot): Kind type", "--no-verify");
