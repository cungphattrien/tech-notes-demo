# Episode 5 — Debugging with AI: give it the right context

- `PROMPT-DEBUG.md` — a debugging prompt for the "shared book" bug, following the template: context, bug, reproduction, actual result,
  expected result, relevant code, what was ruled out, request.
- `two-users.ts` — reproduces the bug with no token: two people send messages, and the first one asks /tong.
- `src/bot.ts` — fixed: one book per Telegram user (a `Map` keyed by `ctx.from.id`). `createBot` no longer
  takes the `book` parameter.
- `try-offline.ts`, `src/run-bot.ts` — updated for the new signature of `createBot`.

```bash
TZ=UTC node two-users.ts            # after the fix: /tong shows only 1 expense, 35.000đ
TZ=UTC node src/expense-book.test.ts      # 7 test
TZ=UTC node src/parse-expense.test.ts    # 16 test
TZ=UTC node try-offline.ts
```

Needs Node.js 22.18+. Node runs `.ts` directly by stripping the types, without type checking.

What is left: there is no test for `bot.ts`. This fix changed the signature of `createBot` and broke `try-offline.ts`
while all 23 tests stayed green. Episode 6: let AI write tests, and check those tests.
