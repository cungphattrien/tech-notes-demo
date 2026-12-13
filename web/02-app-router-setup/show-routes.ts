// Prints a "folder → URL" table for an app/ folder, following the Next.js App Router conventions.
// Run: node show-routes.ts <path-to-the-app-folder>
//
// Conventions (from the Next.js docs, Project structure section):
//   - Every folder is one URL segment; only a folder with page.tsx (or route.ts) becomes a public page.
//   - (group-name): a route group, it does not appear in the URL.
//   - _name: a private folder, Next.js ignores both the folder and its subfolders.
//   - [slug]: a dynamic segment, it matches any value.
//   - @slot: a slot of the parent layout, not a URL segment.
import { readdirSync, statSync } from "node:fs";
import { join, relative, sep } from "node:path";

const root = process.argv[2];
if (!root) {
  console.error("Usage: node show-routes.ts <app-folder>");
  process.exit(1);
}

type Row = { url: string; file: string; kind: "page" | "route" | "layout" };
const rows: Row[] = [];
const notPages: string[] = [];
const privateDirs: string[] = [];

function toUrl(dir: string): string {
  const segments = relative(root, dir)
    .split(sep)
    .filter((s) => s && !(s.startsWith("(") && s.endsWith(")")) && !s.startsWith("@"));
  return "/" + segments.join("/");
}

function walk(dir: string) {
  const entries = readdirSync(dir);
  const files = entries.filter((e) => statSync(join(dir, e)).isFile());
  const page = files.find((f) => /^page\.(tsx|ts|jsx|js|mdx)$/.test(f));
  const route = files.find((f) => /^route\.(ts|js)$/.test(f));
  const layout = files.find((f) => /^layout\.(tsx|ts|jsx|js)$/.test(f));
  const rel = (f: string) => relative(root, join(dir, f)).split(sep).join("/");

  if (page) rows.push({ url: toUrl(dir), file: rel(page), kind: "page" });
  if (route) rows.push({ url: toUrl(dir), file: rel(route), kind: "route" });
  if (layout) rows.push({ url: toUrl(dir), file: rel(layout), kind: "layout" });

  const subdirs = entries.filter((e) => statSync(join(dir, e)).isDirectory());
  if (!page && !route && dir !== root && subdirs.length === 0 && !layout) {
    notPages.push(relative(root, dir).split(sep).join("/") + "/");
  }
  for (const sub of subdirs) {
    if (sub.startsWith("_")) {
      privateDirs.push(relative(root, join(dir, sub)).split(sep).join("/") + "/");
      continue;
    }
    walk(join(dir, sub));
  }
}

walk(root);

const width = Math.max(...rows.map((r) => r.url.length), 10);
for (const kind of ["page", "route", "layout"] as const) {
  const list = rows.filter((r) => r.kind === kind).sort((a, b) => a.url.localeCompare(b.url));
  if (list.length === 0) continue;
  console.log(kind === "page" ? "Public pages:" : kind === "route" ? "Route handlers (return data, not pages):" : "Layouts (wrap the pages below them):");
  for (const r of list) console.log(`  ${r.url.padEnd(width)}  ←  ${r.file}`);
  console.log();
}
if (notPages.length) console.log(`Folders without page.tsx, so they are NOT pages: ${notPages.join(", ")}`);
if (privateDirs.length) console.log(`Private folders (start with _), ignored by Next.js: ${privateDirs.join(", ")}`);
