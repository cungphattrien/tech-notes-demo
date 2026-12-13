// Run: node --test check-claude-md.test.ts
import assert from "node:assert/strict";
import { existsSync, readFileSync } from "node:fs";
import { test } from "node:test";

import { MAX_LINES, validate, type Env } from "./check-claude-md.ts";

const env: Env = {
  scripts: ["test", "check-types"],
  exists: (path) => ["src/categorize.ts", "docs/a.md"].includes(path),
};

const errors = (text: string) => validate(text, env).filter((v) => v.level === "error").map((v) => v.message);
const warnings = (text: string) => validate(text, env).filter((v) => v.level === "warning");

test("an npm run command that exists in package.json gives no error", () => {
  assert.deepEqual(errors("- Kiểm tra kiểu: `npm run check-types`"), []);
});

test("npm run of a script that does not exist gives an error naming the script", () => {
  assert.deepEqual(errors("- Chạy bot: `npm run bot`"), ['The command "npm run bot" is not in package.json.']);
});

test("npm test and npm start are checked like scripts", () => {
  assert.deepEqual(errors("`npm test`"), []);
  assert.deepEqual(errors("`npm start`"), ['The command "npm start" is not in package.json.']);
});

test("a path that exists gives no error, one that does not exist gives an error", () => {
  assert.deepEqual(errors("Logic ở `src/categorize.ts`."), []);
  assert.deepEqual(errors("Logic ở `src/old.ts`."), ['The path "src/old.ts" does not exist.']);
});

test("a path with ./ at the start is counted from the root folder", () => {
  assert.deepEqual(errors("Xem `./docs/a.md`."), []);
});

test("an import example is not treated as a path from the root folder", () => {
  assert.deepEqual(errors('Ví dụ: `import { x } from "./not-there.ts"`.'), []);
});

test("things inside a code block are not checked (they are examples, not instructions)", () => {
  assert.deepEqual(errors("```bash\nnpm run not-there\n```"), []);
});

test("a vague sentence gets a warning, with the line number", () => {
  const result = warnings("Dòng một\nViết code sạch nhé");
  assert.equal(result.length, 1);
  assert.equal(result[0].line, 2);
});

test("a file that is too long gets a warning", () => {
  const longFile = Array.from({ length: MAX_LINES + 1 }, () => "- một dòng").join("\n");
  assert.equal(warnings(longFile).filter((v) => v.message.startsWith("File is")).length, 1);
});

test("this project's CLAUDE.md is valid, and CLAUDE-old.md has exactly 4 errors", () => {
  const pkg = JSON.parse(readFileSync("package.json", "utf8")) as { scripts: Record<string, string> };
  const real: Env = { scripts: Object.keys(pkg.scripts), exists: existsSync };
  assert.deepEqual(validate(readFileSync("CLAUDE.md", "utf8"), real), []);
  const old = validate(readFileSync("CLAUDE-old.md", "utf8"), real);
  assert.equal(old.filter((v) => v.level === "error").length, 4);
});
