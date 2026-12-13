// Check whether a guidance file for AI (CLAUDE.md) still matches the project.
// This file is only worth something while what it says is still TRUE: commands still run, paths still exist.
// Run: node check-claude-md.ts CLAUDE.md      (exits with code 1 if there are errors, not for warnings)
import { existsSync, readFileSync } from "node:fs";
import { resolve } from "node:path";
import { pathToFileURL } from "node:url";

export type Issue = { level: "error" | "warning"; line: number; message: string };
export type Env = { exists: (path: string) => boolean; scripts: string[] };

// Claude Code's documentation recommends each file stay under about 200 lines: longer costs context and AI follows it worse.
export const MAX_LINES = 200;

// Phrases that sound right but do not tell AI to do anything specific. This list is one I gathered myself, not exhaustive.
const VAGUE_PHRASES = ["code sạch", "best practice", "viết code tốt", "cẩn thận", "tuân theo quy ước", "đúng chuẩn"];

const PATH_PATTERN = /^(\.\/)?[\w.-]+(\/[\w.-]+)*\.(ts|js|mjs|md|json|sh|sql|yml)$/;

export function validate(text: string, env: Env): Issue[] {
  const lines = text.split("\n");
  const issues: Issue[] = [];
  if (lines.length > MAX_LINES) {
    issues.push({ level: "warning", line: MAX_LINES + 1, message: `File is ${lines.length} lines long, it should be under ${MAX_LINES}.` });
  }

  let insideCodeBlock = false;
  lines.forEach((row, i) => {
    if (row.trim().startsWith("```")) {
      insideCodeBlock = !insideCodeBlock;
      return;
    }
    if (insideCodeBlock) return;
    const lineNo = i + 1;

    for (const match of row.matchAll(/`([^`]+)`/g)) {
      const snippet = match[1];
      if (snippet.startsWith("import ")) continue; // a syntax example, paths are relative to another file
      for (const command of snippet.matchAll(/npm run ([\w:-]+)/g)) {
        if (!env.scripts.includes(command[1])) issues.push({ level: "error", line: lineNo, message: `The command "npm run ${command[1]}" is not in package.json.` });
      }
      for (const command of snippet.matchAll(/\bnpm (test|start)\b/g)) {
        if (!env.scripts.includes(command[1])) issues.push({ level: "error", line: lineNo, message: `The command "npm ${command[1]}" is not in package.json.` });
      }
      for (const part of snippet.split(/\s+/)) {
        if (PATH_PATTERN.test(part) && !env.exists(part.replace(/^\.\//, ""))) {
          issues.push({ level: "error", line: lineNo, message: `The path "${part}" does not exist.` });
        }
      }
    }

    const lower = row.toLowerCase();
    for (const phrase of VAGUE_PHRASES) {
      if (lower.includes(phrase)) issues.push({ level: "warning", line: lineNo, message: `Vague sentence ("${phrase}"): replace it with a command or a rule that can be checked.` });
    }
  });
  return issues;
}

function runLines(command: string[]): number {
  const file = command[0];
  if (!file) throw new Error("A file name is required, for example: node check-claude-md.ts CLAUDE.md");
  const root = process.cwd();
  const pkg = JSON.parse(readFileSync(resolve(root, "package.json"), "utf8")) as { scripts?: Record<string, string> };
  const issues = validate(readFileSync(resolve(root, file), "utf8"), {
    scripts: Object.keys(pkg.scripts ?? {}),
    exists: (path) => existsSync(resolve(root, path)),
  });
  const errorCount = issues.filter((v) => v.level === "error").length;
  console.log(`${file}: ${errorCount} errors, ${issues.length - errorCount} warnings`);
  for (const v of issues) console.log(`  ${v.level === "error" ? "✗" : "!"} line ${String(v.line).padStart(2)}: ${v.message}`);
  return errorCount > 0 ? 1 : 0;
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) process.exitCode = runLines(process.argv.slice(2));
