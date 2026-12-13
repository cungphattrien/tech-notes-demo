# Episode 6 — Let AI write tests, and check those tests

Adds tests for `src/bot.ts`, the layer that connects the expense-book app to Telegram, which had no test in episode 5.

- `src/bot-harness.ts` — shared test tooling: a bot with a fake `botInfo`, a transformer that blocks calls to Telegram, fake updates.
- `src/weak-bot.test.ts` — the test version that "looks like enough": 3 green tests that protect very little.
- `src/bot.test.ts` — the strict test version: 4 tests, each protecting one thing that broke before or is in the spec.
- `mutate.ts` — breaks `bot.ts` on purpose (mutation testing by hand) to see which tests catch it.
- `src/nonexistent-function.test.ts` — a test that calls a grammY function that does not exist (`processUpdate`); it only shows up when you run it.

```bash
npm install
node --test src/bot.test.ts src/expense-book.test.ts src/parse-expense.test.ts   # 27 test
node mutate.ts src/weak-bot.test.ts      # catches 1/5 breakages
node mutate.ts src/bot.test.ts          # catches 5/5 breakages
node --test --experimental-test-coverage --test-coverage-include="src/bot.ts" src/weak-bot.test.ts
node --test src/nonexistent-function.test.ts # TypeError: ... processUpdate is not a function
```

Needs Node.js 22.18+. The two test versions are ones I built to illustrate, not taken from one particular AI run.

What is left: AI called a function that does not exist and the test was still "written". Episode 7: verifying code that AI wrote.
