# Episode 11 — Adding AI to the app: auto-categorizing expenses through the Telegram bot

Continues episode 10. The expense-book app can already record expenses through Telegram, but users want to see "how much did I spend on food this month". This episode lets a language model suggest a category for each expense, with these layers of protection: validating the returned label, a deadline, recording the expense before asking AI, sending only the cleaned note, and checking the webhook's secret_token.

**Important note:** everything runs on a FAKE "model" (`src/model.ts`, seven kinds imitating the ways a real model often answers), with no API key or network. The `realModel` function calls Anthropic's Messages API but is NOT run in the post. Every name, amount and token is illustrative.

- `src/read-expense.ts`: a shortened expense reader ("cà phê 35k" becomes a note and an amount).
- `src/categorize.ts`: the category list, the prompt for the model, note cleaning, answer validation, the deadline, a label cache.
- `src/model.ts`: the fake model (7 kinds) and `realModel`.
- `src/bot.ts`: the grammY 1.46.0 bot and `createWebhook` (checks `secret_token`).
- `src/bot-harness.ts`: tooling to try the bot with no token or network.
- `first-attempt.ts`: the first approach (wrong). `try-categorize.ts`: the seven model kinds going through the validation. `try-bot.ts`: a few messages when AI is good and when AI fails. `try-webhook.ts`: three fake requests to the webhook.
- `src/categorize.test.ts`: 11 test.

```bash
npm install
node first-attempt.ts
node try-categorize.ts
node try-bot.ts
node try-webhook.ts
node --test src/categorize.test.ts
```

Needs Node.js 22.18+ (runs `.ts` files directly).
