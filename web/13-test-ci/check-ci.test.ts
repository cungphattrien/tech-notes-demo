import { readFileSync } from "node:fs";
import { describe, expect, it } from "vitest";
import { checkCi } from "./check-ci.ts";

const scripts = { test: "vitest run", typecheck: "tsc --noEmit" };
const co = () => true;
const doc = (f: string) => readFileSync(f, "utf8");

describe("checkCi", () => {
  it("the workflow of this episode has no problems", () => {
    expect(checkCi(doc(".github/workflows/ci.yml"), scripts, co)).toEqual([]);
  });
  it("a broken workflow is reported with all 5 problems", () => {
    const problems = checkCi(doc("bad-examples/bad-ci.yml"), scripts, (f) => f === ".node-version");
    expect(problems).toHaveLength(5);
    expect(problems.join("\n")).toMatch(/permissions/);
    expect(problems.join("\n")).toMatch(/concurrency/);
    expect(problems.join("\n")).toMatch(/\.nvmrc/);
    expect(problems.join("\n")).toMatch(/npm ci/);
    expect(problems.join("\n")).toMatch(/"lint"/);
  });
  it("npm test is reported when there is no test script", () => {
    const yml = "permissions: {}\nconcurrency: x\njobs:\n  a:\n    steps:\n      - run: npm test\n";
    expect(checkCi(yml, {}, co)).toHaveLength(1);
  });
  it("a multi-line command inside one step is also checked", () => {
    const yml = "permissions: {}\nconcurrency: x\njobs:\n  a:\n    steps:\n      - run: |\n          npm ci\n          npm run build\n";
    expect(checkCi(yml, scripts, co).join()).toMatch(/"build"/);
  });
});
