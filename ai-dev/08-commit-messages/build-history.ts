// Build two temporary Git repos (in the operating system's temp folder) for the same evening of work on the "edit message" feature:
// one repo with messy commits, one with tidy commits that have explanatory bodies. Run: node build-history.ts <target-folder>
import { execFileSync } from "node:child_process";
import { mkdirSync, rmSync, writeFileSync } from "node:fs";
import { join } from "node:path";

const target = process.argv[2];
if (!target) throw new Error("Usage: node build-history.ts <target-folder>");

const SPEC_V12 = "# Expense book spec v1.2\n\n- When \"cà phê 25k\" is sent, the bot records one expense.\n";
const SPEC_V13 = SPEC_V12.replace("v1.2", "v1.3") + "- Editing a message that was already sent updates the matching expense, without recording another.\n";
const ON_MESSAGE = 'bot.on("message:text", handleMessage);\n';
const BOT = {
  base: ON_MESSAGE,
  wrongFilter: ON_MESSAGE + 'bot.on("edited_message.text", handleEdit);\n',
  rightFilter: ON_MESSAGE + 'bot.on("edited_message:text", handleEdit);\n',
  // Find the expense by the message_id of the edited message, not by taking the last one.
  findById: ON_MESSAGE + 'bot.on("edited_message:text", handleEdit); // find the expense by message_id\n',
};
const TEST = 'test("editing a message updates the expense without recording another", () => {});\n';
const VERIFY_NOTES = "# Verifying code that AI wrote\n\nRun it, compile it, then test it. Look for function names in the library code.\n";

type Step = { message: string; files: Record<string, string> };

// The same series of changes, recorded in two ways.
const MESSY: Step[] = [
  { message: "fix", files: { "src/bot.ts": BOT.wrongFilter } },
  { message: "fix again", files: { "src/bot.ts": BOT.rightFilter } },
  { message: "ok", files: { "src/bot.test.ts": TEST } },
  { message: "update", files: { "spec.md": SPEC_V13, "README.md": "# Expense book\n\nSee spec.md.\n" } },
  { message: "fix more", files: { "src/bot.ts": BOT.findById } },
  { message: "done", files: { "docs/verification.md": VERIFY_NOTES } },
];

const TIDY: Step[] = [
  { message: "docs(spec): add the v1.3 requirement: editing updates the expense", files: { "spec.md": SPEC_V13 } },
  {
    message: [
      "feat(bot): update the expense when the user edits a message",
      "",
      'Telegram sends an edited message as a separate update ("edited_message"), so the handler',
      '"message:text" never receives it. Before, the bot ignored it and the expense kept its old amount.',
      "",
      "Find the expense by the message_id of the edited message, not by order: the user can",
      "edit an old message, not only the last one.",
    ].join("\n"),
    files: { "src/bot.ts": BOT.findById },
  },
  { message: "test(bot): add a test for editing messages", files: { "src/bot.test.ts": TEST } },
  { message: "docs: record how to verify code that AI wrote", files: { "docs/verification.md": VERIFY_NOTES } },
];

function buildRepo(name: string, steps: Step[]): void {
  const folder = join(target, name);
  rmSync(folder, { recursive: true, force: true });
  mkdirSync(join(folder, "src"), { recursive: true });
  mkdirSync(join(folder, "docs"), { recursive: true });
  const git = (...args: string[]) => execFileSync("git", ["-c", "user.name=Minh", "-c", "user.email=minh@example.com", ...args], { cwd: folder, stdio: "pipe" });
  git("init", "-q");
  // The first commit of both repos is the same: spec v1.2 and a bot that cannot handle edited messages yet.
  writeFileSync(join(folder, "spec.md"), SPEC_V12);
  writeFileSync(join(folder, "src/bot.ts"), BOT.base);
  git("add", "-A");
  git("commit", "-q", "-m", "chore: initialize the repo with a bot that records expenses");
  for (const step of steps) {
    for (const [file, text] of Object.entries(step.files)) writeFileSync(join(folder, file), text);
    git("add", "-A");
    git("commit", "-q", "-m", step.message);
  }
}

buildRepo("messy", MESSY);
buildRepo("tidy", TIDY);
console.log(`Built 2 repos in ${target}: messy (7 commits including the initial commit) and tidy (5 commits including the initial commit)`);
