// Check that a README is not "stale": it has all the sections a newcomer needs, and every path and npm command it mentions still exists.
// It cannot check whether the README is EASY TO UNDERSTAND (that needs a real person to follow it, see try-readme.ts).
// Run: node check-readme.ts README.md
import { existsSync, readFileSync } from "node:fs";
import { join } from "node:path";

const REQUIRED_SECTIONS = ["Requirements", "First run", "Run the tests", "Configuration", "Troubleshooting"];

export type ReadmeContext = { root: string; scripts: Record<string, string> };

export function checkReadme(markdown: string, { root, scripts }: ReadmeContext, exists: (path: string) => boolean = existsSync): string[] {
  const problems: string[] = [];
  const headings = [...markdown.matchAll(/^#{2,3}\s+(.+)$/gm)].map((m) => m[1]!);
  for (const section of REQUIRED_SECTIONS) {
    if (!headings.some((t) => t.startsWith(section))) problems.push(`Missing section "${section}".`);
  }
  // Only look at text inside backticks outside code blocks: remove the ``` blocks first.
  const text = markdown.replace(/```[\s\S]*?```/g, "");
  for (const m of text.matchAll(/`([^`\n]+)`/g)) {
    const snippet = m[1]!.trim();
    if (/^https?:/.test(snippet) || snippet.includes(" ")) continue;
    const looksLikePath = snippet.includes("/") || /^[\w-][\w.-]*\.(ts|json|md)$/.test(snippet);
    if (looksLikePath && !snippet.startsWith(".env") && !exists(join(root, snippet.replace(/:$/, "")))) problems.push(`Path "${snippet}" no longer exists.`);
  }
  for (const m of markdown.matchAll(/`npm (run )?([\w:-]+)`|^\s*npm (run )?([\w:-]+)/gm)) {
    const name = m[2] ?? m[4];
    const isRun = Boolean(m[1] ?? m[3]);
    const runs = isRun || name === "start" || name === "test";
    if (name === "install" || name === "ci") continue;
    if (runs && name && !scripts[name]) problems.push(`Command "npm ${isRun ? "run " : ""}${name}" but package.json has no script "${name}".`);
  }
  return [...new Set(problems)];
}

if (process.argv[1]?.endsWith("check-readme.ts")) {
  const file = process.argv[2];
  if (!file) throw new Error("A file name is needed, for example: node check-readme.ts README.md");
  const root = process.cwd();
  const scripts = JSON.parse(readFileSync(join(root, "package.json"), "utf8")).scripts as Record<string, string>;
  const problems = checkReadme(readFileSync(join(root, file), "utf8"), { root, scripts });
  console.log(problems.length === 0 ? `${file}: no problems found` : `${file}: ${problems.length} problems`);
  for (const l of problems) console.log("  ✗ " + l);
  process.exitCode = problems.length === 0 ? 0 : 1;
}
