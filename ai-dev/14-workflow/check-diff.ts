// A look before you click "accept" on a change AI wrote: what signals does this diff have that deserve a careful read?
// It only looks at the list of files and line counts (the output of `git diff --numstat`), it does NOT read the content, so it cannot know whether the code is right or wrong.
// Run: node check-diff.ts <repo-folder> <commit>        or        node check-diff.ts <repo-folder> --history <path>
import { spawnSync } from "node:child_process";

export type Change = { added: number; removed: number; path: string };
export type Finding = { code: "code-without-test" | "removed-tests" | "large-diff" | "sensitive-file" | "many-files"; message: string };

export const LINE_THRESHOLD = 300;
export const FILE_THRESHOLD = 20;

/** Read the output of `git diff --numstat` (each line: added TAB removed TAB path; a binary file is written as "-"). */
export function parseNumstat(text: string): Change[] {
  return text
    .split(/\r?\n/)
    .filter((d) => d.trim() !== "")
    .map((d) => {
      const [added, removed, ...path] = d.split("\t");
      return { added: Number(added) || 0, removed: Number(removed) || 0, path: path.join("\t") };
    });
}

const isTest = (path: string) => /\.(test|spec)\.(ts|tsx|js|jsx|mjs)$/.test(path);
const isCode = (path: string) => /\.(ts|tsx|js|jsx|mjs|cjs)$/.test(path) && !isTest(path);
// Files where a wrong change can break many things at once: configuration, libraries, CI, the database, real environment variables.
const SENSITIVE = /(^|\/)(\.env(\.[\w.-]+)?|package\.json|package-lock\.json|tsconfig[\w.-]*\.json|vercel\.json)$|(^|\/)\.github\/workflows\/|\.sql$/;

export function checkDiff(changes: Change[]): Finding[] {
  const out: Finding[] = [];
  const tests = changes.filter((t) => isTest(t.path));
  const codeFiles = changes.filter((t) => isCode(t.path));
  if (codeFiles.length > 0 && tests.length === 0) out.push({ code: "code-without-test", message: `Changed ${codeFiles.length} code files but no test file changed.` });
  const addedTests = tests.reduce((s, t) => s + t.added, 0);
  const removedTests = tests.reduce((s, t) => s + t.removed, 0);
  if (removedTests > addedTests) out.push({ code: "removed-tests", message: `Tests were removed by ${removedTests} lines and only ${addedTests} lines were added: removing checks is a sign to ask why.` });
  const totalLines = changes.reduce((s, t) => s + t.added + t.removed, 0);
  if (totalLines > LINE_THRESHOLD) out.push({ code: "large-diff", message: `The change is ${totalLines} lines, above the threshold ${LINE_THRESHOLD}: hard to read carefully in one pass.` });
  const sensitive = changes.filter((t) => SENSITIVE.test(t.path) && !/\.example$/.test(t.path)).map((t) => t.path);
  if (sensitive.length > 0) out.push({ code: "sensitive-file", message: `Touches sensitive files: ${sensitive.slice(0, 3).join(", ")}${sensitive.length > 3 ? "…" : ""}.` });
  if (changes.length > FILE_THRESHOLD) out.push({ code: "many-files", message: `The change spreads across ${changes.length} files, above the threshold ${FILE_THRESHOLD}.` });
  return out;
}

const git = (repo: string, ...args: string[]) => spawnSync("git", args, { cwd: repo, encoding: "utf8" }).stdout;

if (process.argv[1]?.endsWith("check-diff.ts")) {
  const [repo, a, b] = process.argv.slice(2);
  if (!repo || !a) throw new Error("Usage: node check-diff.ts <repo> <commit>  |  node check-diff.ts <repo> --history <path>");
  if (a !== "--history") {
    const changes = parseNumstat(git(repo, "show", "--numstat", "--format=", a));
    const out = checkDiff(changes);
    console.log(`${a}: ${changes.length} files, ${changes.reduce((s, t) => s + t.added + t.removed, 0)} lines`);
    for (const p of out) console.log(`  ! ${p.message}`);
    if (out.length === 0) console.log("  No signals.");
  } else {
    const commits = git(repo, "log", "--format=%h\t%s", "--", b!).split("\n").filter(Boolean).reverse();
    const count: Record<string, number> = {};
    for (const line of commits) {
      const [hash, ...subjects] = line.split("\t");
      const changes = parseNumstat(git(repo, "show", "--numstat", "--format=", hash!));
      const out = checkDiff(changes);
      for (const p of out) count[p.code] = (count[p.code] ?? 0) + 1;
      console.log(`${hash}  ${String(changes.length).padStart(3)} files ${String(changes.reduce((s, t) => s + t.added + t.removed, 0)).padStart(5)} lines  ${out.map((p) => p.code).join(", ") || "-"}   ${subjects.join("\t").slice(0, 48)}`);
    }
    console.log(`\n${commits.length} commits touch ${b}. Number of commits with each signal: ${JSON.stringify(count)}`);
  }
}
