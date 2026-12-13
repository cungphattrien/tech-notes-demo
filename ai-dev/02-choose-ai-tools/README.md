# Episode 2 — Choosing AI tools for a side project

The task used for the comparison: fix the "35 nghìn" bug (episode 1) and add the `/tong` command.

- `SPEC.md` — spec v1.1: adds nghìn/ngàn/triệu, adds the rules for `/tong` (the month follows Vietnam time).
- `PROMPTS.md` — a shared prompt, and three ways of working: suggestions while typing, an agent in the editor, an agent in the terminal.
- `src/parse-expense.ts` + test — 16 tests (11 old + 5 new).
- `src/expense-book.ts` + test — records an expense, the `/tong` command, 5 tests, including a month-boundary case between Vietnam time and UTC.

```bash
TZ=UTC node src/parse-expense.test.ts   # 16 test
TZ=UTC node src/expense-book.test.ts     # 5 test
```

Run with `TZ=UTC` to match a real server (Vercel and GitHub Actions both run in UTC). Needs Node.js 22.18+.

What is left: the code runs and the tests pass, but can you explain what `Intl.DateTimeFormat(... timeZone ...)` does? Episode 3: prompt templates for everyday use.
