import assert from "node:assert/strict";
import { test } from "node:test";
import { analyze } from "./check-env.ts";

const example = "# notes\nNEXT_PUBLIC_SITE_URL=\nSUPABASE_KEY=\n#NOT_USED_YET=abc\nDECLARED_BUT_UNUSED=\n";
const sources = (content: string) => [{ file: "src/a.ts", content }];

test("a variable the code uses that .env.example does not declare is reported", () => {
  const res = analyze(sources("const k = process.env.SUPABASE_KEY; const x = process.env.BIEN_QUEN_KHAI_BAO;"), example);
  assert.deepEqual(res.missingInExample, ["BIEN_QUEN_KHAI_BAO"]);
});

test("the env.NAME form (a parameter named env) is also counted", () => {
  const res = analyze(sources("const bank = env.DONATE_BANK;"), example);
  assert.deepEqual(res.missingInExample, ["DONATE_BANK"]);
});

test("variables set by the platform (VERCEL_ENV, NODE_ENV, CI) need no declaration", () => {
  const res = analyze(sources("process.env.VERCEL_ENV; process.env.NODE_ENV; process.env.CI; process.env.VERCEL_PROJECT_PRODUCTION_URL"), example);
  assert.deepEqual(res.missingInExample, []);
});

test("a commented line in .env.example is not treated as a declaration", () => {
  const res = analyze(sources("process.env.NOT_USED_YET"), example);
  assert.deepEqual(res.missingInExample, ["NOT_USED_YET"]);
});

test("a declared variable the code does not use is listed separately", () => {
  const res = analyze(sources("process.env.SUPABASE_KEY; process.env.NEXT_PUBLIC_SITE_URL"), example);
  assert.deepEqual(res.notSeenInCode, ["DECLARED_BUT_UNUSED"]);
});

test("NEXT_PUBLIC_ variables are listed as hard-coded at build time", () => {
  const res = analyze(sources("process.env.NEXT_PUBLIC_SITE_URL; process.env.SUPABASE_KEY"), example);
  assert.deepEqual(res.publicVars, ["NEXT_PUBLIC_SITE_URL"]);
});

test("reading a variable by a dynamic name is reported with the file and line", () => {
  const res = analyze([{ file: "src/b.ts", content: "const a = 1;\nconst v = process.env[ten];" }], example);
  assert.deepEqual(res.dynamicReads, [{ file: "src/b.ts", line: 2 }]);
});

test("lowercase or too short names are not treated as environment variables", () => {
  const res = analyze(sources("process.env.lowercase; process.env.AB; obj.env.SOMETHING_ELSE_X"), example);
  assert.deepEqual(res.missingInExample, []);
});

test("known limit: a variable mentioned in a comment is still counted as used by the code", () => {
  const res = analyze(sources("// used to use process.env.OLD_VAR_IN_COMMENT"), example);
  assert.deepEqual(res.missingInExample, ["OLD_VAR_IN_COMMENT"]);
});
