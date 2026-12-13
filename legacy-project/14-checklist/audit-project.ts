// Examine a project you have just inherited with the 11 questions I think you should ask before changing the first line of code.
// It only reads files, does not run the project's code and changes nothing. Each answer is: pass, missing, warning, or not applicable.
// Run: node audit-project.ts <project-folder>
import { spawnSync } from "node:child_process";
import { existsSync, readdirSync, readFileSync, statSync } from "node:fs";
import { join } from "node:path";

export type Status = "pass" | "missing" | "warning" | "not-applicable";
export type AuditResult = { question: string; status: Status; note: string };
/** A view of a folder as file names (paths use `/`) and contents, so it can be checked without a real disk. */
export type Project = { files: { path: string; content: string; byte: number }[] };

const has = (snapshot: Project, path: string) => snapshot.files.some((f) => f.path === path);
const read = (snapshot: Project, path: string) => snapshot.files.find((f) => f.path === path)?.content ?? null;
const isCode = (path: string) => /\.(ts|tsx|js|jsx|mjs|cjs)$/.test(path);
const isTest = (path: string) => /\.(test|spec)\.(ts|tsx|js|jsx|mjs)$/.test(path);
const usesEnv = (snapshot: Project) => snapshot.files.some((f) => isCode(f.path) && !isTest(f.path) && /process\.env\b/.test(f.content));

const SECRET_PATTERNS = /(sk-[A-Za-z0-9]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----|(?:api[_-]?key|secret|password)\s*[:=]\s*["'][^"'\s]{12,}["'])/i;

export function auditProject(snapshot: Project): AuditResult[] {
  const pkgText = read(snapshot, "package.json");
  const pkg = pkgText ? (JSON.parse(pkgText) as { scripts?: Record<string, string>; engines?: { node?: string }; dependencies?: object; devDependencies?: object }) : null;
  const readme = read(snapshot, "README.md");
  const result: AuditResult[] = [];
  const add = (question: string, status: Status, note: string) => result.push({ question, status, note });

  // 1
  if (!readme) add("Does the README say how to run it?", "missing", "There is no README.md.");
  else if (!/```(bash|sh)?\s*\n[\s\S]*?(npm|node|pnpm|yarn)\s/i.test(readme)) add("Does the README say how to run it?", "missing", "There is a README.md but no command block to run.");
  else add("Does the README say how to run it?", "pass", "There is a README.md with a command block.");

  // 2
  const runCommand = pkg?.scripts?.start ?? pkg?.scripts?.dev;
  add("Is there one command to run it (npm start or npm run dev)?", runCommand ? "pass" : "missing", runCommand ? `Yes: ${runCommand}` : pkg ? "package.json has no start or dev script." : "There is no package.json.");

  // 3
  const testCount = snapshot.files.filter((f) => isTest(f.path)).length;
  if (pkg?.scripts?.test && testCount > 0) add("Do tests run with one command?", "pass", `There is a test script and ${testCount} test files.`);
  else add("Do tests run with one command?", "missing", `Test script: ${pkg?.scripts?.test ? "yes" : "no"}; test files: ${testCount}.`);

  // 4
  const node = pkg?.engines?.node ?? read(snapshot, ".node-version")?.trim() ?? read(snapshot, ".nvmrc")?.trim();
  add("Is the Node version stated?", node ? "pass" : "missing", node ? `Yes: ${node}` : "No engines.node, .node-version or .nvmrc found.");

  // 5
  const hasDependencies = Boolean(pkg && (Object.keys(pkg.dependencies ?? {}).length + Object.keys(pkg.devDependencies ?? {}).length > 0));
  if (!hasDependencies) add("Is there a lockfile to install the right library versions?", "not-applicable", "The project has no external libraries.");
  else add("Is there a lockfile to install the right library versions?", ["package-lock.json", "yarn.lock", "pnpm-lock.yaml"].some((f) => has(snapshot, f)) ? "pass" : "missing", "There are external libraries.");

  // 6
  if (!usesEnv(snapshot)) add("Are environment variables declared in .env.example?", "not-applicable", "The code does not read environment variables.");
  else add("Are environment variables declared in .env.example?", has(snapshot, ".env.example") ? "pass" : "missing", has(snapshot, ".env.example") ? "The code uses environment variables and there is a .env.example." : "The code uses process.env but there is no .env.example.");

  // 7
  const gitignore = read(snapshot, ".gitignore") ?? "";
  const missingIgnore = [!/^\.env\s*$/m.test(gitignore) && (usesEnv(snapshot) || has(snapshot, ".env")) ? ".env" : "", pkg && !/^node_modules\/?\s*$/m.test(gitignore) ? "node_modules" : ""].filter(Boolean);
  if (!usesEnv(snapshot) && !pkg && !has(snapshot, ".env")) add("Does .gitignore block .env and node_modules?", "not-applicable", "There are no environment variables or libraries.");
  else add("Does .gitignore block .env and node_modules?", missingIgnore.length === 0 ? "pass" : "missing", missingIgnore.length === 0 ? "Yes." : `.gitignore does not block: ${missingIgnore.join(", ")}.`);

  // 8
  const hasCi = snapshot.files.some((f) => /^\.github\/workflows\/[^/]+\.ya?ml$/.test(f.path));
  add("Is there CI that runs checks on every push?", hasCi ? "pass" : "missing", hasCi ? "There is a workflow in .github/workflows." : "No .github/workflows found.");

  // 9
  const leakedSecrets = snapshot.files.filter((f) => !/^\.env(\.|$)/.test(f.path.split("/").pop()!) && !/\.example$/.test(f.path) && !isTest(f.path) && /\.(ts|tsx|js|mjs|json|md|ya?ml|sh)$/.test(f.path) && SECRET_PATTERNS.test(f.content)).map((f) => f.path);
  add("Are there keys or passwords in the code?", leakedSecrets.length === 0 ? "pass" : "warning", leakedSecrets.length === 0 ? "No familiar key pattern found (only the patterns I know, not exhaustive)." : `There may be keys in: ${leakedSecrets.slice(0, 3).join(", ")}.`);

  // 10
  const debt: string[] = [];
  for (const f of snapshot.files.filter((x) => isCode(x.path) && !isTest(x.path))) {
    f.content.split(/\r?\n/).forEach((d, i) => {
      if (/\/\/\s*(TODO|FIXME)\b|\/\*\s*(TODO|FIXME)\b/.test(d)) debt.push(`${f.path}:${i + 1}`);
    });
  }
  add("How many TODO/FIXME are still open?", debt.length === 0 ? "pass" : "warning", debt.length === 0 ? "None." : `${debt.length} places, for example ${debt.slice(0, 3).join(", ")}.`);

  // 11
  const large = snapshot.files.filter((f) => f.byte > 1_000_000).map((f) => f.path);
  add("Is any file unusually large (over 1 MB)?", large.length === 0 ? "pass" : "warning", large.length === 0 ? "No." : `Yes: ${large.slice(0, 3).join(", ")}.`);

  return result;
}

const SKIP = new Set(["node_modules", ".git", ".next", "dist", "build", "coverage"]);

const READABLE = /\.(ts|tsx|js|jsx|mjs|cjs|json|md|ya?ml|sh|example|gitignore|txt)$|^\.|\.env/;
const readContent = (path: string, name: string, byte: number) => (byte <= 1_000_000 && READABLE.test(name) ? readFileSync(path, "utf8") : "");

/**
  * Read a real folder into a Project. If the folder is inside a Git repository, only the files a person who clones it would get are taken
  * (tracked, or new but not blocked by .gitignore). Otherwise the whole folder is walked, skipping node_modules, .git, .next...
  * Binary or very large files only record their size, their contents are not read.
 */
export function readFolder(root: string): Project {
  const git = spawnSync("git", ["ls-files", "-z", "--cached", "--others", "--exclude-standard"], { cwd: root, encoding: "utf8" });
  if (git.status === 0 && git.stdout.length > 0) {
    const files: Project["files"] = [];
    for (const relativePath of git.stdout.split("\0").filter(Boolean)) {
      const path = join(root, relativePath);
      if (!existsSync(path)) continue; // the file was deleted but Git still remembers it
      const byte = statSync(path).size;
      files.push({ path: relativePath, byte, content: readContent(path, relativePath.split("/").pop()!, byte) });
    }
    return { files };
  }
  const files: Project["files"] = [];
  const walk = (dir: string, prefix: string) => {
    for (const name of readdirSync(dir)) {
      if (SKIP.has(name)) continue;
      const path = join(dir, name);
      const stat = statSync(path);
      if (stat.isDirectory()) walk(path, `${prefix}${name}/`);
      else files.push({ path: `${prefix}${name}`, byte: stat.size, content: readContent(path, name, stat.size) });
    }
  };
  walk(root, "");
  return { files };
}

if (process.argv[1]?.endsWith("audit-project.ts")) {
  const root = process.argv[2];
  if (!root || !existsSync(root)) throw new Error("A project folder is needed, for example: node audit-project.ts ../00-starting-point");
  const results = auditProject(readFolder(root));
  const applicable = results.filter((k) => k.status !== "not-applicable");
  const icons = { dat: "✓", missing: "✗", "warning": "!", "not-applicable": "-" } as const;
  console.log(`${root}: passed ${applicable.filter((k) => k.status === "pass").length}/${applicable.length} applicable questions`);
  for (const k of results) console.log(`  ${icons[k.status]} ${k.question}\n      ${k.note}`);
}
