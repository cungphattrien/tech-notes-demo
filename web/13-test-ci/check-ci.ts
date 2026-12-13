// Checks a GitHub Actions workflow file without pushing it to GitHub: common mistakes are caught right on the machine.
// It only checks a few rules I set; it does NOT replace a real run on GitHub (see the README).
// Run: node check-ci.ts .github/workflows/ci.yml
import { existsSync, readFileSync } from "node:fs";
import { parse } from "yaml";

type Step = { run?: string; uses?: string; with?: Record<string, string> };

export function checkCi(content: string, scripts: Record<string, string>, exists: (filePath: string) => boolean): string[] {
  const problems: string[] = [];
  const wf = parse(content) as { permissions?: unknown; concurrency?: unknown; jobs?: Record<string, { steps?: Step[] }> };
  if (!wf.permissions) problems.push("Missing `permissions:`; by default the workflow token may have write access, set `contents: read`.");
  if (!wf.concurrency) problems.push("Missing `concurrency:`; every new push would keep running the old run too, wasting run minutes.");
  for (const [jobName, job] of Object.entries(wf.jobs ?? {})) {
    for (const step of job.steps ?? []) {
      for (const command of (step.run ?? "").split("\n")) {
        const l = command.trim();
        if (l === "npm install" || l.startsWith("npm install ")) problems.push(`${jobName}: use \`npm ci\` instead of \`${l}\`; npm install may rewrite package-lock.json instead of reporting a mismatch.`);
        const m = l.match(/^npm run ([\w:-]+)/);
        if (m && !scripts[m[1]!]) problems.push(`${jobName}: \`${l}\` but package.json has no script "${m[1]}".`);
        if (l === "npm test" && !scripts.test) problems.push(`${jobName}: \`npm test\` but package.json has no "test" script.`);
      }
      const file = step.uses?.startsWith("actions/setup-node") ? step.with?.["node-version-file"] : undefined;
      if (file && !exists(file)) problems.push(`${jobName}: node-version-file points to "${file}" but this file does not exist.`);
    }
  }
  return problems;
}

if (process.argv[1]?.endsWith("check-ci.ts")) {
  const file = process.argv[2];
  if (!file) throw new Error("A workflow file name is required, for example: node check-ci.ts .github/workflows/ci.yml");
  const scripts = JSON.parse(readFileSync("package.json", "utf8")).scripts as Record<string, string>;
  const problems = checkCi(readFileSync(file, "utf8"), scripts, existsSync);
  console.log(problems.length === 0 ? `${file}: no problem found` : `${file}: ${problems.length} problems`);
  for (const l of problems) console.log("  ✗ " + l);
  process.exitCode = problems.length === 0 ? 0 : 1;
}
