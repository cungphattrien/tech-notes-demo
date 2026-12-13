import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { checkReadme } from "./check-readme.ts";
import { getCommands } from "./try-readme.ts";

const scripts = { setup: "x", start: "x", test: "x" };
const root = process.cwd();
const read = (f: string) => readFileSync(f, "utf8");
const allExist = () => true;
const SECTIONS = "## Requirements\n## First run\n## Run the tests\n## Configuration\n## Troubleshooting\n";

test("the README.md of this episode has no problems", () => {
  assert.deepEqual(checkReadme(read("README.md"), { root, scripts }), []);
});

test("the old README is missing all five sections", () => {
  assert.equal(checkReadme(read("README-old.md"), { root, scripts }).filter((l) => l.startsWith("Missing section")).length, 5);
});

test("a stale README: the path was renamed and the script no longer exists", () => {
  const problems = checkReadme(read("README-stale.md"), { root, scripts });
  assert.deepEqual(problems, ['Path "src/settings.ts" no longer exists.', 'Command "npm run dev" but package.json has no script "dev".']);
});

test("'process.env', '.ts' and '.env.example' are not treated as paths", () => {
  assert.deepEqual(checkReadme(SECTIONS + "Use `process.env`, the `.ts` extension, the file `.env.example`.", { root, scripts }, () => false), []);
});

test("npm install and npm ci do not need to be in scripts", () => {
  assert.deepEqual(checkReadme(SECTIONS + "```bash\nnpm install\nnpm ci\n```", { root, scripts }), []);
});

test("paths inside a code block or a URL are not checked", () => {
  assert.deepEqual(checkReadme(SECTIONS + "```bash\ncat src/missing.ts\n```\nXem `https://example.com/a/b`.", { root, scripts }, () => false), []);
});

test("the same problem mentioned several times is reported once", () => {
  const problems = checkReadme(SECTIONS + "`src/a.ts` and `src/a.ts`", { root, scripts }, () => false);
  assert.equal(problems.length, 1);
});

test("getCommands takes the npm commands in the bash block and drops trailing comments", () => {
  const md = "```bash\nnpm install\nnpm run setup    # creates .env\ncurl localhost\n```\n```js\nnpm skip-me\n```";
  assert.deepEqual(getCommands(md), ["npm install", "npm run setup"]);
});
