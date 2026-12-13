# Episode 3 — 7 prompt templates for everyday coding

- `PROMPTS.md` — 7 prompt templates, each with a self-check.
- `SPEC.md` — v1.2: a message starting with `/` is a command (`/tong tháng 10` used to be recorded as a 10-dong expense), and `/tổng` with the accent works too.
- `src/expense-book.ts` — reuses one `Intl.DateTimeFormat` instead of creating a new one every time, drops the `!` operator, handles commands.
- `src/expense-book.test.ts` — 7 tests (5 old + 2 new); `src/parse-expense.test.ts` — 16 tests, unchanged.
- `measure-speed.ts` — times 10,000 month calculations: a new formatter each time versus reusing one formatter.

```bash
TZ=UTC node src/expense-book.test.ts
TZ=UTC node src/parse-expense.test.ts
node measure-speed.ts
```

Needs Node.js 22.18+. Run the tests with `TZ=UTC` to match a real server.

What is left: to take real messages over Telegram you need a library I have never used. Episode 4: using AI to read an unfamiliar library.
