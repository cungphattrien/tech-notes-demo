// Verify every step of the post with a real Git repository built in a temporary folder. Needs bash and git. Run: node --test conflict.test.ts
import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { copyFileSync, mkdtempSync, readFileSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join, resolve } from "node:path";
import { test } from "node:test";

const HERE = import.meta.dirname;
const ENV = { ...process.env, LC_ALL: "C", GIT_EDITOR: "true" };

// Build a fresh repo for each test: run build-conflict-repo.sh in a temporary folder and copy check.ts into it.
function buildRepo(): string {
  const work = mkdtempSync(join(tmpdir(), "moc-conflict-"));
  const result = spawnSync("bash", [resolve(HERE, "build-conflict-repo.sh")], { cwd: work, env: ENV, encoding: "utf8" });
  assert.equal(result.status, 0, result.stderr);
  const repo = join(work, "moc-conflict");
  copyFileSync(resolve(HERE, "check.ts"), join(repo, "check.ts"));
  return repo;
}
const git = (repo: string, ...args: string[]) => spawnSync("git", args, { cwd: repo, env: ENV, encoding: "utf8" });
const file = (repo: string) => join(repo, "src", "delivery-fee.ts");
const runCheck = (repo: string) => spawnSync("node", ["check.ts"], { cwd: repo, env: ENV, encoding: "utf8" });

const CORRECT_VERSION = `// Delivery fee of the Moc shop.
export const DELIVERY_FEE = 15000;
export const FREE_FROM = 200000; // new promotion: free delivery from 200.000đ

export function deliveryFee(cartTotal: number, km: number): number {
  if (cartTotal <= 0) return 0; // an empty cart has no fee
  if (cartTotal >= FREE_FROM) return 0;
  return DELIVERY_FEE + Math.max(0, km - 3) * 5000;
}
`;

test("the prepared repo: your branch has 2 commits, main has 1 more commit from a colleague", () => {
  const repo = buildRepo();
  assert.equal(git(repo, "rev-list", "--count", "main").stdout.trim(), "2");
  assert.equal(git(repo, "rev-list", "--count", "feat/delivery-fee-by-km").stdout.trim(), "3");
});

test("merging main into the branch: the promotion line merges by itself, the function deliveryFee conflicts", () => {
  const repo = buildRepo();
  git(repo, "switch", "-q", "feat/delivery-fee-by-km");
  const result = git(repo, "merge", "main");
  assert.notEqual(result.status, 0);
  assert.match(result.stdout, /CONFLICT \(content\): Merge conflict in src\/delivery-fee\.ts/);
  const content = readFileSync(file(repo), "utf8");
  assert.match(content, /^<<<<<<< HEAD$/m);
  assert.match(content, /^>>>>>>> main$/m);
  assert.ok(content.indexOf("FREE_FROM = 200000") < content.indexOf("<<<<<<<"), "the 200000 line merged by itself and sits before the conflict area");
});

test("just deleting the marker lines leaves code that does not run", () => {
  const repo = buildRepo();
  git(repo, "switch", "-q", "feat/delivery-fee-by-km");
  git(repo, "merge", "main");
  writeFileSync(file(repo), readFileSync(file(repo), "utf8").split("\n").filter((d) => !/^(<<<<<<<|=======|>>>>>>>)/.test(d)).join("\n"));
  const result = runCheck(repo);
  assert.notEqual(result.status, 0);
  assert.match(result.stderr, /SyntaxError/);
});

test("a correct manual merge: all 5 checks PASS, the merge commit has two parents", () => {
  const repo = buildRepo();
  git(repo, "switch", "-q", "feat/delivery-fee-by-km");
  git(repo, "merge", "main");
  writeFileSync(file(repo), CORRECT_VERSION.replace("km - 3", "Math.ceil(km) - 3").replace("5000;", "5000; // a fractional km is rounded up"));
  git(repo, "add", "src/delivery-fee.ts");
  assert.equal(git(repo, "commit", "--no-edit").status, 0);
  assert.equal(runCheck(repo).stdout.match(/^PASS/gm)?.length, 5);
  assert.equal(git(repo, "rev-list", "--parents", "-n", "1", "HEAD").stdout.trim().split(" ").length, 3);
});

test("during a rebase, ours is main (the side put underneath) and theirs is your commit: the opposite of merge", () => {
  const repo = buildRepo();
  git(repo, "switch", "-q", "feat/delivery-fee-by-km");
  const result = git(repo, "rebase", "main");
  assert.notEqual(result.status, 0);
  assert.match(git(repo, "status").stdout, /rebas(e|ing)/i);
  git(repo, "checkout", "--ours", "src/delivery-fee.ts");
  assert.doesNotMatch(readFileSync(file(repo), "utf8"), /km: number/); // main's version has no km parameter yet
  git(repo, "checkout", "--theirs", "src/delivery-fee.ts");
  assert.match(readFileSync(file(repo), "utf8"), /km: number/); // your version
});

test("taking the whole 'theirs' file loses the colleague's promotion: 2 checks FAIL", () => {
  const repo = buildRepo();
  git(repo, "switch", "-q", "feat/delivery-fee-by-km");
  git(repo, "rebase", "main");
  git(repo, "checkout", "--theirs", "src/delivery-fee.ts");
  git(repo, "add", "src/delivery-fee.ts");
  assert.equal(git(repo, "rebase", "--continue").status, 0);
  assert.equal(runCheck(repo).stdout.match(/^FAIL/gm)?.length, 2);
});

test("rebase --abort brings the branch back exactly as before; the reflog finds the state from before a broken rebase", () => {
  const repo = buildRepo();
  git(repo, "switch", "-q", "feat/delivery-fee-by-km");
  const before = git(repo, "rev-parse", "HEAD").stdout.trim();
  git(repo, "rebase", "main");
  git(repo, "rebase", "--abort");
  assert.equal(git(repo, "rev-parse", "HEAD").stdout.trim(), before);

  git(repo, "rebase", "main");
  git(repo, "checkout", "--theirs", "src/delivery-fee.ts");
  git(repo, "add", "src/delivery-fee.ts");
  git(repo, "rebase", "--continue");
  assert.notEqual(git(repo, "rev-parse", "HEAD").stdout.trim(), before);
  assert.match(git(repo, "reflog").stdout, new RegExp(before.slice(0, 7)));
  git(repo, "reset", "--hard", before);
  assert.equal(git(repo, "rev-parse", "HEAD").stdout.trim(), before);
});
