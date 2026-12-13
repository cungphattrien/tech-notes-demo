# Episode 12 — Guidance files for AI: CLAUDE.md, rules and project context

Continues episode 11. AI starts every working session from blank, so it stumbles again on the same unwritten convention of the project (for example, Node running `.ts` files in strip-only mode does not understand `constructor(private x)`). This episode writes that convention down as `CLAUDE.md`, builds a check so the file does not go "stale" against the project, and lets the machine catch convention errors instead of a reminder.

**Note:** no real AI is run in this demo. I do not measure whether AI follows `CLAUDE.md` better; only the code around it is run and checked.

- `CLAUDE.md`: the guidance file for the expense-book project (the "good" version).
- `CLAUDE-old.md`: the "old" version: vague sentences, commands and paths that no longer exist.
- `check-claude-md.ts`: checks `npm run` commands, paths, vague sentences and the length of a guidance file.
- `bad-example/memory.ts`: code using syntax that Node's strip-only mode cannot run.
- `npm run check-types`: `tsc --noEmit --erasableSyntaxOnly` catches exactly that kind of syntax.
- `src/`, `try-*.ts`: the expense-book project from episode 11.
- `check-claude-md.test.ts`: 10 test.

```bash
npm install
npm run check-claude-md                 # CLAUDE.md: 0 errors
node check-claude-md.ts CLAUDE-old.md    # 4 errors, 4 warnings
node bad-example/memory.ts               # SyntaxError: parameter property is not supported in strip-only mode
npm run check-types                      # clean; copy bad-example/memory.ts into src/ and it reports TS1294
npm test
```

Needs Node.js 22.18+ (runs `.ts` files directly) and TypeScript 7.0.2.
