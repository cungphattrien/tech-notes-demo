// Before deploying: compares the environment variables the CODE uses with the ones `.env.example` DECLARES.
// A variable the code uses that nobody declares is one the person deploying will forget to set on Vercel. Run: node check-env.ts <project-folder>
// It only reads files and changes nothing. It only sees the forms `process.env.NAME` or `env.NAME`; any other way of reading, it is blind to (see the post).
import { existsSync, readdirSync, readFileSync, statSync } from "node:fs";
import { join } from "node:path";

export type SourceFile = { file: string; content: string };
export type Result = {
  /** Used by the code but not declared in .env.example. */
  missingInExample: string[];
  /** Declared in .env.example but not seen in the code (maybe a variable read dynamically, or an unused one). */
  notSeenInCode: string[];
  /** NEXT_PUBLIC_ variables: Next.js hard-codes the value into the build, so changing it on Vercel needs a rebuild. */
  publicVars: string[];
  /** Places that read a variable by a dynamic name (process.env[name]): Next.js cannot hard-code them, so the browser will not see the value. */
  dynamicReads: { file: string; line: number }[];
};

/** Variables set by the platform or tools, which need no declaration in .env.example. */
const PLATFORM_VARS = /^(VERCEL(_.*)?|NODE_ENV|CI|NEXT_RUNTIME|NEXT_PHASE|PORT|TZ)$/;

const ENV_REF = /(?<![\w.])(?:process\.env|env)\.([A-Z][A-Z0-9_]{2,})\b/g;
const DYNAMIC_READ = /process\.env\[/;

export function analyze(sources: SourceFile[], envExample: string): Result {
  const used = new Set<string>();
  const dynamicReads: Result["dynamicReads"] = [];
  for (const { file, content } of sources) {
    content.split(/\r?\n/).forEach((line, i) => {
      for (const m of line.matchAll(ENV_REF)) used.add(m[1]!);
      if (DYNAMIC_READ.test(line)) dynamicReads.push({ file, line: i + 1 });
    });
  }
  const declared = new Set([...envExample.matchAll(/^([A-Z][A-Z0-9_]+)=/gm)].map((m) => m[1]!));
  const needDeclaring = [...used].filter((b) => !PLATFORM_VARS.test(b));
  return {
    missingInExample: needDeclaring.filter((b) => !declared.has(b)).sort(),
    notSeenInCode: [...declared].filter((b) => !used.has(b)).sort(),
    publicVars: needDeclaring.filter((b) => b.startsWith("NEXT_PUBLIC_")).sort(),
    dynamicReads,
  };
}

function* walk(dir: string): Generator<string> {
  for (const name of readdirSync(dir)) {
    if (name === "node_modules" || name.startsWith(".")) continue;
    const filePath = join(dir, name);
    if (statSync(filePath).isDirectory()) yield* walk(filePath);
    else if (/\.(ts|tsx|js|mjs)$/.test(name) && !/\.test\./.test(name)) yield filePath;
  }
}

if (process.argv[1]?.endsWith("check-env.ts")) {
  const root = process.argv[2];
  if (!root) throw new Error("A project folder is required, for example: node check-env.ts ../../tech-notes");
  const sources: SourceFile[] = [...(existsSync(join(root, "src")) ? walk(join(root, "src")) : [])].map((f) => ({ file: f.slice(root.length + 1).replaceAll("\\", "/"), content: readFileSync(f, "utf8") }));
  for (const name of ["next.config.ts", "next.config.mjs", "next.config.js"]) {
    if (existsSync(join(root, name))) sources.push({ file: name, content: readFileSync(join(root, name), "utf8") });
  }
  const example = existsSync(join(root, ".env.example")) ? readFileSync(join(root, ".env.example"), "utf8") : "";
  const res = analyze(sources, example);
  console.log(`Read ${sources.length} files. Variables in .env.example: ${(example.match(/^[A-Z][A-Z0-9_]+=/gm) ?? []).length}.`);
  console.log(`Used by the code but not declared in .env.example: ${res.missingInExample.length === 0 ? "(none)" : res.missingInExample.join(", ")}`);
  console.log(`Declared in .env.example but not seen in the code: ${res.notSeenInCode.length === 0 ? "(none)" : res.notSeenInCode.join(", ")}`);
  console.log(`NEXT_PUBLIC_ variables (hard-coded at build time): ${res.publicVars.join(", ") || "(none)"}`);
  console.log(`Places that read a variable by a dynamic name: ${res.dynamicReads.length === 0 ? "(none)" : res.dynamicReads.map((d) => `${d.file}:${d.line}`).join(", ")}`);
  process.exitCode = res.missingInExample.length > 0 ? 1 : 0;
}
