import assert from "node:assert/strict";
import { test } from "node:test";
import { auditProject, type Project, type Status } from "./audit-project.ts";

const file = (path: string, content = "") => ({ path, content, byte: content.length });
const project = (...files: ReturnType<typeof file>[]): Project => ({ files });
const statusOf = (results: ReturnType<typeof auditProject>, question: string): Status => results.find((k) => k.question.startsWith(question))!.status;

const FULL_PKG = JSON.stringify({ scripts: { start: "node a.ts", test: "node --test" }, engines: { node: ">=22" }, dependencies: { zod: "1" } });
const GOOD_README = "# A\n\n```bash\nnpm install\nnpm start\n```\n";

test("a complete project: every applicable question passes", () => {
  const results = auditProject(
    project(
      file("README.md", GOOD_README),
      file("package.json", FULL_PKG),
      file("package-lock.json", "{}"),
      file("a.test.ts", "// test"),
      file("a.ts", "const k = process.env.PORT;"),
      file(".env.example", "PORT=3000"),
      file(".gitignore", ".env\nnode_modules/\n"),
      file(".github/workflows/ci.yml", "name: CI"),
    ),
  );
  assert.deepEqual(results.filter((k) => k.status !== "pass"), []);
  assert.equal(results.length, 11);
});

test("a nearly empty folder: missing README, run command, tests, Node version, CI", () => {
  const results = auditProject(project(file("a.ts", "console.log(1)")));
  assert.equal(statusOf(results, "Does the README"), "missing");
  assert.equal(statusOf(results, "Is there one command to run it"), "missing");
  assert.equal(statusOf(results, "Do tests run"), "missing");
  assert.equal(statusOf(results, "Is the Node version stated"), "missing");
  assert.equal(statusOf(results, "Is there CI"), "missing");
  assert.equal(statusOf(results, "Is there a lockfile"), "not-applicable");
});

test("a README without a command block is still treated as missing instructions to run", () => {
  assert.equal(statusOf(auditProject(project(file("README.md", "# Name\nA project of the Moc shop."))), "Does the README"), "missing");
});

test("a test script without test files (or the other way round) counts as missing", () => {
  assert.equal(statusOf(auditProject(project(file("package.json", FULL_PKG))), "Do tests run"), "missing");
  assert.equal(statusOf(auditProject(project(file("a.test.ts"))), "Do tests run"), "missing");
});

test("the Node version can come from .node-version or .nvmrc", () => {
  assert.equal(statusOf(auditProject(project(file(".node-version", "22.20.0\n"))), "Is the Node version stated"), "pass");
  assert.equal(statusOf(auditProject(project(file(".nvmrc", "v22"))), "Is the Node version stated"), "pass");
});

test("external libraries without a lockfile count as missing", () => {
  assert.equal(statusOf(auditProject(project(file("package.json", FULL_PKG))), "Is there a lockfile"), "missing");
});

test("code that reads process.env (even the whole object) without a .env.example counts as missing", () => {
  assert.equal(statusOf(auditProject(project(file("a.ts", "export function f(env = process.env) {}"))), "Are environment variables"), "missing");
  assert.equal(statusOf(auditProject(project(file("a.ts", "const x = process.env.A;"), file(".env.example"))), "Are environment variables"), "pass");
});

test("a test file that only mentions process.env does not make it a project that uses environment variables", () => {
  assert.equal(statusOf(auditProject(project(file("a.test.ts", "process.env.X = '1'"))), "Are environment variables"), "not-applicable");
});

test("a .gitignore missing .env or node_modules counts as missing and says exactly what is missing", () => {
  const results = auditProject(project(file("package.json", FULL_PKG), file("a.ts", "process.env.A"), file(".gitignore", "dist/\n")));
  const k = results.find((x) => x.question.startsWith("Does .gitignore"))!;
  assert.equal(k.status, "missing");
  assert.match(k.note, /\.env, node_modules/);
});

test("a key in the code gives a warning with the file name; .env.example and test files are ignored", () => {
  const secretLine = 'const k = "sk-abcdefghijklmnopqrstuvwxyz123456";';
  const results = auditProject(project(file("src/a.ts", secretLine), file(".env.example", secretLine), file("a.test.ts", secretLine)));
  const k = results.find((x) => x.question.startsWith("Are there keys"))!;
  assert.equal(k.status, "warning");
  assert.match(k.note, /src\/a\.ts/);
  assert.doesNotMatch(k.note, /example|test/);
});

test("counts TODO and FIXME in code, with file and line; the word 'todo' inside a string does not count", () => {
  const results = auditProject(project(file("a.ts", "const a = 1;\n// TODO: fix\nconst todo = 'TODO';\n/* FIXME x */")));
  const k = results.find((x) => x.question.startsWith("How many TODO"))!;
  assert.equal(k.status, "warning");
  assert.match(k.note, /2 places.*a\.ts:2, a\.ts:4/);
});

test("a file over 1 MB gives a warning", () => {
  const results = auditProject(project({ path: "du-lieu/large.json", content: "", byte: 2_000_000 }));
  assert.equal(statusOf(results, "Is any file unusually large"), "warning");
});

test("known limit: the key patterns cover only a few familiar shapes, a key of an unusual shape still slips through", () => {
  const results = auditProject(project(file("a.ts", 'const token = "ghp_ThisIsAGithubTokenLookingString1234";')));
  assert.equal(statusOf(results, "Are there keys"), "pass");
});
