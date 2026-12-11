// Check whether the machine is ready for work: the toolset, the Git identity, the SSH key. It only prints ✓ or ✗, never personal values.
// Run: node check-setup.ts
import { execFileSync } from "node:child_process";
import { existsSync, readdirSync } from "node:fs";
import { homedir } from "node:os";
import { join } from "node:path";

export type Check = { name: string; run: () => boolean; hint: string };

const exec = (command: string, args: string[]): string => execFileSync(command, args, { encoding: "utf8", stdio: ["ignore", "pipe", "ignore"] }).trim();
const attempt = (f: () => boolean) => () => {
  try {
    return f();
  } catch {
    return false;
  }
};

export const CHECKS: Check[] = [
  { name: "Node.js 22.18 or newer", run: attempt(() => { const [major, minor] = process.versions.node.split(".").map(Number); return major > 22 || (major === 22 && minor >= 18); }), hint: "Install the Node.js version the project requires (see the README or .nvmrc)" },
  { name: "Git is installed", run: attempt(() => exec("git", ["--version"]).startsWith("git version")), hint: "Install Git and reopen the terminal" },
  { name: "Git has a user name", run: attempt(() => exec("git", ["config", "user.name"]).length > 0), hint: 'git config --global user.name "Your name"' },
  { name: "Git has an email", run: attempt(() => exec("git", ["config", "user.email"]).includes("@")), hint: 'git config --global user.email "company-email"' },
  { name: "There is an SSH key", run: attempt(() => { const dir = join(homedir(), ".ssh"); return existsSync(dir) && readdirSync(dir).some((name) => /^id_(ed25519|rsa|ecdsa)$/.test(name)); }), hint: "Create a key with ssh-keygen, then send the public key (.pub) to the person who manages the account" },
];

export function runChecks(checks: Check[]): { mark: string; name: string; hint?: string }[] {
  return checks.map((check) => (check.run() ? { mark: "✓", name: check.name } : { mark: "✗", name: check.name, hint: check.hint }));
}

if (import.meta.main) {
  const results = runChecks(CHECKS);
  for (const item of results) console.log(`${item.mark} ${item.name}${item.hint ? `\n    hint: ${item.hint}` : ""}`);
  console.log(`\n${results.filter((r) => r.mark === "✓").length}/${results.length} items ready`);
}
