// Play the newcomer: copy the project to an empty folder (like a fresh `git clone`: no node_modules, no .env),
// then run exactly the `npm ...` commands in the ```bash block of a README file, in order, and report which step breaks.
// Run: node try-readme.ts README-old.md   or   node try-readme.ts README.md
import { spawn, spawnSync } from "node:child_process";
import { cpSync, mkdtempSync, readFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";

const PROJECT_DIR = process.cwd();
const README = process.argv[2];

/** The `npm ...` commands in the ```bash block, in order of appearance. */
export function getCommands(markdown: string): string[] {
  const commands: string[] = [];
  for (const block of markdown.matchAll(/```bash\r?\n([\s\S]*?)```/g)) {
    for (const line of block[1]!.split(/\r?\n/)) {
      const l = line.replace(/\s+#.*$/, "").trim();
      if (l.startsWith("npm ")) commands.push(l);
    }
  }
  return commands;
}

const tail = (snippet: string, lineCount = 6) => snippet.trim().split(/\r?\n/).slice(-soDong).map((d) => "      " + d).join("\n");

async function startServer(dir: string): Promise<string> {
  const child = spawn("npm", ["start"], { cwd: dir, shell: true });
  let log = "";
  child.stdout.on("data", (d) => (log += d));
  child.stderr.on("data", (d) => (log += d));
  const startedAt = Date.now();
  while (!/listening on port/.test(log) && child.exitCode === null && Date.now() - startedAt < 8000) await new Promise((r) => setTimeout(r, 100));
  let result = "";
  if (/listening on port/.test(log)) {
    const reply = await fetch("http://localhost:3000/orders");
    const order = (await reply.json()) as unknown[];
    result = `GET /orders → ${reply.status}, ${orders.length} orders`;
  } else {
    result = "ERROR\n" + tail(log);
  }
  spawnSync("taskkill", ["/PID", String(child.pid), "/T", "/F"], { shell: false });
  child.kill();
  return result;
}

if (process.argv[1]?.endsWith("try-readme.ts")) {
  if (!README) throw new Error("A README file name is needed, for example: node try-readme.ts README.md");
  const dir = mkdtempSync(join(tmpdir(), "readme-"));
  cpSync(PROJECT_DIR, dir, {
    recursive: true,
    filter: (source) => !/(^|[\\/])(node_modules|\.env)$/.test(source),
  });
  const commands = getCommands(readFileSync(join(PROJECT_DIR, README), "utf8"));
  console.log(`${README}: ${commands.length} npm commands in the bash block, run in an empty folder`);
  const startedAt = Date.now();
  let failed = false;
  for (const l of commands) {
    process.stdout.write(`$ ${l}  `);
    if (l === "npm start") {
      const result = await startServer(dir);
      console.log(result);
      failed = result.startsWith("ERROR");
    } else {
      const run = spawnSync(l, { cwd: dir, shell: true, encoding: "utf8" });
      failed = run.status !== 0;
      console.log(failed ? `ERROR (exit code ${run.status})\n${tail(run.stdout + run.stderr)}` : "ok");
    }
    if (failed) break;
  }
  console.log(`\n${failed ? "The newcomer is stuck" : "The newcomer can run it"} after ${((Date.now() - startedAt) / 1000).toFixed(1)} seconds (reading time not included).`);
  process.exitCode = failed ? 1 : 0;
}
