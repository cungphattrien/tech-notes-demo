// Scan a folder for secrets still sitting in files, and check whether .env is excluded by .gitignore.
// Run: node scan-folder.ts <folder>, or node scan-folder.ts --demo (builds a sample project in a temp folder).
import { existsSync, mkdirSync, mkdtempSync, readFileSync, readdirSync, statSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join, relative } from "node:path";

import { redactSecrets } from "./src/secrets.ts";
import { FAKE_BOT_TOKEN } from "./src/sample-log.ts";

const SKIP_NAMES = new Set(["node_modules", ".git", ".next"]);
const isEnvFile = (name: string) => /^\.env(\..+)?$/.test(name) && name !== ".env.example";

function* walk(folder: string): Generator<string> {
  for (const name of readdirSync(folder)) {
    if (SKIP_NAMES.has(name)) continue;
    const filePath = join(folder, name);
    if (statSync(filePath).isDirectory()) yield* walk(filePath);
    else yield filePath;
  }
}

function buildSampleProject(): string {
  const root = mkdtempSync(join(tmpdir(), "sample-project-"));
  mkdirSync(join(root, "src"));
  writeFileSync(join(root, ".env"), `BOT_TOKEN=${FAKE_BOT_TOKEN}\n`);
  writeFileSync(join(root, ".env.example"), "BOT_TOKEN=your_token_here\n");
  writeFileSync(join(root, ".gitignore"), "node_modules/\n"); // forgot the .env line: a common mistake
  writeFileSync(join(root, "src", "run-bot.ts"), `// Contact: an.nguyen@example.com\nconst token = "${FAKE_BOT_TOKEN}"; // pasted temporarily to try it\n`);
  return root;
}

const folder = process.argv[2] === "--demo" ? buildSampleProject() : process.argv[2];
if (!folder) throw new Error("Usage: node scan-folder.ts <folder> | --demo");

let leakCount = 0;
for (const filePath of walk(folder)) {
  const name = filePath.split(/[\\/]/).pop()!;
  if (isEnvFile(name)) continue; // a .env file may contain secrets; it just must not get into Git
  for (const p of redactSecrets(readFileSync(filePath, "utf8")).findings) {
    leakCount++;
    console.log(`${relative(folder, filePath)}:${p.line}  ${p.kind} (starts with ${p.preview})`);
  }
}
const gitignore = existsSync(join(folder, ".gitignore")) ? readFileSync(join(folder, ".gitignore"), "utf8") : "";
if (existsSync(join(folder, ".env")) && !/^\.env\b/m.test(gitignore)) {
  leakCount++;
  console.log("WARNING: there is a .env file but .gitignore does not exclude it, so git add . would put the token into the repo");
}
console.log(leakCount === 0 ? "Nothing suspicious found (but this is only a net)." : `${leakCount} spots need attention.`);
