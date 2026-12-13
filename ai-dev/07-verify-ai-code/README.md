# Episode 7 — When AI makes up an API: verifying code that AI wrote

Spec v1.3 of the expense-book app: when the user edits a message they already sent, the matching expense is updated.

- `ai-written/edit-handler.ts`: the code "AI wrote" for that feature. A version I built to illustrate, not taken from one particular AI run.
  It has three made-up things: the filter `"edited_message.text"` (the correct one is `"edited_message:text"`), `book.update` (arrays have no such function),
  `ctx.replyWithMarkdown` (a Telegraf function; grammY does not have it).
- `src/bot.ts`: the correct version, using grammY's API correctly. `src/bot.test.ts`: adds 4 tests for editing messages.

```bash
npm install
node ai-written/edit-handler.ts                      # runtime error: you only see the first one
npx tsc --noEmit -p tsconfig.ai-written.json        # the compiler lists all three made-up things
npx tsc --noEmit                                 # src/ is clean, no errors
node --test src/bot.test.ts src/expense-book.test.ts src/parse-expense.test.ts   # 30 test
```

Needs Node.js 22.18+ (runs `.ts` files directly). grammy 1.46.0, typescript 7.0.2.
