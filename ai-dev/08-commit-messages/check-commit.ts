// Check the commits in a Git repo against a few simple rules. Run: node check-commit.ts <repo-path>
// These are rules I made up for this post, not a Git standard or the Conventional Commits standard.
import { execFileSync } from "node:child_process";

export const MAX_SUBJECT = 72;
const TYPE_PATTERN = /^(feat|fix|docs|test|refactor|chore|perf|build|ci|style)(\([\w-]+\))?!?: \S.*/;
// A subject line with only one generic word says nothing about the change.
const VAGUE = /^(fix|update|ok|done|fix again|fix more|wip|test|tmp)$/i;

export type Commit = { hash: string; subject: string; body: string };

export function checkCommit({ subject, body }: Commit): string[] {
  const problems: string[] = [];
  if (VAGUE.test(subject.trim())) problems.push("vague subject, it does not say what changed");
  else if (!TYPE_PATTERN.test(subject)) problems.push("does not follow the form type(scope): description");
  if (subject.length > MAX_SUBJECT) problems.push(`subject is ${subject.length} characters (at most ${MAX_SUBJECT})`);
  // A change that adds a feature or fixes a bug should say why; docs/test usually need not.
  if (/^(feat|fix)[(:!]/.test(subject) && body.trim() === "") problems.push("missing a body explaining why");
  return problems;
}

export function readCommits(repo: string): Commit[] {
  const raw = execFileSync("git", ["log", "--reverse", "--format=%h%x00%s%x00%b%x01"], { cwd: repo, encoding: "utf8" });
  return raw.split("\x01").map((chunk) => chunk.trim()).filter(Boolean).map((chunk) => {
    const [hash, subject, body = ""] = chunk.split("\x00");
    return { hash, subject, body };
  });
}

if (import.meta.main) {
  const repo = process.argv[2];
  if (!repo) throw new Error("Usage: node check-commit.ts <repo-path>");
  let withProblems = 0;
  const commits = readCommits(repo);
  for (const commit of commits) {
    const problems = checkCommit(commit);
    if (problems.length) withProblems++;
    console.log(`${problems.length ? "✗" : "✓"} ${commit.hash} ${commit.subject}${problems.map((p) => `\n    - ${p}`).join("")}`);
  }
  console.log(`\n${commits.length} commits, ${withProblems} with problems`);
}
