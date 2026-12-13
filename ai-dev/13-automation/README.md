# Episode 13 — Automating repeated work with scripts and agents

Continues episode 12. The expense-book project already has CLAUDE.md, but before every commit I still type by hand: type check, run tests, check CLAUDE.md, then think of a commit message. This episode gathers the first three jobs into one command (`npm run check`), installs a Git hook so Git runs it before every commit, checks the form of the commit message, and shows how easy it is to bypass a hook with `--no-verify`.

**Important note:** no real AI or agent is run in this episode. The part "which jobs to give to an agent" is only an opinion in the post, not tried. The `pre-commit` hook runs on the working tree, not exactly on what was `git add`ed.

- `check.ts` (+ `check.test.ts`, 4 tests): runs the three steps, stops at the first one that fails; `--all` runs everything.
- `hooks/pre-commit`, `hooks/commit-msg`, `.gitattributes` (keeps hooks in LF form).
- `check-commit-msg.ts` (+ test, 5 tests): checks the first line of a commit message.
- `try-hook.ts`: builds a temporary Git repo, installs the hooks, and commits four times (broken code, vague message, correct, `--no-verify`).
- `src/`, `check-claude-md.ts`, `CLAUDE.md`, ...: the project from episode 12 (`npm test` runs the 30 tests of both episodes).

```bash
npm install
npm run check
node check.ts --all
node try-hook.ts
npm test
```

Needs Node.js 22.18+ and Git. The `.sh` hooks on Linux/macOS need execute permission (`chmod +x hooks/*`).
