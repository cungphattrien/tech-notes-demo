# Episode 8 — Commit messages and pull request descriptions with AI

Continues episode 7. After finishing the edit-message feature in one evening, the Git history only has "fix", "ok", "done". This episode rebuilds the same series of changes in two ways of recording it, then shows how to ask AI for a commit message without losing the meaning.

- `build-history.ts`: builds two temporary Git repos (`messy`, `tidy`) in the folder you give.
- `check-commit.ts`: checks each commit against a few rules I made up (vague subject, the form `type(scope): description`, length, a body that explains why).
- `build-prompt.ts`: builds a prompt asking AI to write a commit message from `git diff --staged` and your intent. It does not call AI.
- `check-commit.test.ts`: 4 tests for the set of rules.

```bash
mkdir /tmp/repos   # or any temporary folder
node build-history.ts /tmp/kho
node check-commit.ts /tmp/kho/lon-xon
node check-commit.ts /tmp/kho/gon-gang
node --test check-commit.test.ts
```

Needs Node.js 22.18+ (runs `.ts` files directly) and Git. No extra library to install.
