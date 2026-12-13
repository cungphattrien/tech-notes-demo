// Generate a draft of handover notes from what a machine can know: how to run (from package.json), recent work (from git log),
// what is missing and what to watch (from audit-project.ts). Things only people on the project know (why a decision was made, who to ask) the machine cannot know,
// so the draft does not invent them: you add them by hand.
// Run: node handover.ts <project-folder> [--history <folder-to-take-git-log-from>]
import { spawnSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { readFolder, auditProject, type AuditResult } from "./audit-project.ts";

export type Commit = { hash: string; date: string; subject: string };

export function createHandover(opts: { name: string; scripts: Record<string, string>; commits: Commit[]; audit: AuditResult[] }): string {
  const { name, scripts, commits, audit } = opts;
  const lines: string[] = [`# Handover: ${name}`, ""];

  lines.push("## Run the project", "");
  // Only start and test have the short form `npm start`, `npm test`; other scripts must be typed as `npm run <name>`.
  const commands = Object.entries(scripts).map(([k, v]) => `- \`${k === "start" || k === "test" ? `npm ${k}` : `npm run ${k}`}\`: ${v}`);
  lines.push(...(commands.length > 0 ? commands : ["- There is no script in package.json."]), "");

  lines.push("## Recent work", "");
  lines.push(...(commits.length > 0 ? commits.map((c) => `- ${c.date} (${c.hash}): ${c.subject}`) : ["- Cannot read the Git history."]), "");

  const missing = audit.filter((k) => k.status === "missing");
  lines.push("## Missing", "");
  lines.push(...(missing.length > 0 ? missing.map((k) => `- ${k.question} ${k.note}`) : ["- Nothing missing in the 11 questions checked."]), "");

  const warnings = audit.filter((k) => k.status === "warning");
  lines.push("## Watch out", "");
  lines.push(...(warnings.length > 0 ? warnings.map((k) => `- ${k.question} ${k.note}`) : ["- No warnings."]), "");

  lines.push("## What the machine does not know", "", "Why the big decisions were made, what is unfinished, who to ask when needed: the person handing over must write this part by hand.", "");
  return lines.join("\n");
}

function readCommits(dir: string, limit = 8): Commit[] {
  const gitLog = spawnSync("git", ["log", "-n", String(limit), "--format=%h%x09%ad%x09%s", "--date=short", "--", "."], { cwd: dir, encoding: "utf8" });
  if (gitLog.status !== 0) return [];
  return gitLog.stdout.split("\n").filter(Boolean).map((d) => {
    const [hash, date, ...subject] = d.split("\t");
    return { hash: hash!, date: date!, subject: subject.join("\t") };
  });
}

if (process.argv[1]?.endsWith("handover.ts")) {
  const [root, flag, history] = process.argv.slice(2);
  if (!root) throw new Error("Usage: node handover.ts <project-folder> [--history <folder>]");
  const pkg = JSON.parse(readFileSync(join(root, "package.json"), "utf8")) as { name?: string; scripts?: Record<string, string> };
  const audit = auditProject(readFolder(root));
  console.log(createHandover({ name: pkg.name ?? root, scripts: pkg.scripts ?? {}, commits: readCommits(flag === "--history" && history ? history : root), audit }));
}
