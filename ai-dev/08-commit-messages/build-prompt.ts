// Build a prompt asking AI to write a commit message from the changes already `git add`ed. It does not call AI: it only prints the prompt for you to paste into the tool you use.
// Run: node build-prompt.ts <repo-path> "<your intent: why you changed it>"
import { execFileSync } from "node:child_process";

export const MAX_DIFF_CHARS = 12_000;

const git = (repo: string, ...args: string[]) => execFileSync("git", args, { cwd: repo, encoding: "utf8" }).trim();

export function buildPrompt(repo: string, intent: string): string {
  const diff = git(repo, "diff", "--staged");
  if (!diff) throw new Error("Nothing has been git added: there is no change to describe.");
  if (!intent.trim()) throw new Error("Missing intent: the diff only shows WHAT changed, AI cannot guess WHY you changed it.");
  const files = git(repo, "diff", "--staged", "--stat");
  const recent = git(repo, "log", "-5", "--format=- %s");
  const cut = diff.length > MAX_DIFF_CHARS;
  return [
    "Write a commit message in English for the changes below.",
    "Rules:",
    "- First line: type(scope): short description, at most 72 characters, no trailing period. The type is feat, fix, docs, test, refactor or chore.",
    "- Leave one blank line, then a body (2 to 5 lines) explaining WHY the change was made and why this approach, without retelling each line of code.",
    "- Use only information in the diff and in my intent. Do not mention tests, benchmarks or effects that the diff does not show.",
    "- If the diff mixes several unrelated jobs, do not write one combined message: say how many commits it should be split into and how.",
    "",
    "Subjects of recent commits (to keep the same style):",
    recent,
    "",
    `My intent: ${intent.trim()}`,
    "",
    "Changed files:",
    files,
    "",
    cut ? `Diff (cut to the first ${MAX_DIFF_CHARS} characters because it is too long; make smaller commits):` : "Diff:",
    cut ? diff.slice(0, MAX_DIFF_CHARS) : diff,
  ].join("\n");
}

if (import.meta.main) {
  const [repo, ...intent] = process.argv.slice(2);
  if (!repo) throw new Error('Usage: node build-prompt.ts <repo-path> "<intent>"');
  console.log(buildPrompt(repo, intent.join(" ")));
}
