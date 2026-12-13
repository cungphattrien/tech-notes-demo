# Episode 4 — Using AI to read an unfamiliar library (grammY) before writing code

The expense-book app is connected to Telegram through grammY 1.46.0. Every line of `src/bot.ts` was checked against
the source in `node_modules/grammy/` and tried offline, with no token and no network.

```bash
npm install
TZ=UTC node try-offline.ts       # 5 fake updates, run twice: the time unit right (seconds) and wrong (milliseconds)
TZ=UTC node two-users.ts    # two people message the same bot: /tong adds up both of them (a bug left for episode 5)
npx tsc --noEmit --strict --skipLibCheck --module nodenext --allowImportingTsExtensions draft/from-memory.ts
                                 # draft written by AI from memory: 2 bugs (botInfo missing 6 fields, bot.catch = ...)
BOT_TOKEN=<token from @BotFather> node src/run-bot.ts   # run the real bot
```

What I read in the source (grammY 1.46.0):
- `@grammyjs/types/message.d.ts:18` — `date` is Unix time (seconds).
- `grammy/out/filter.js:403-407` — `message:text` does not match an edited message.
- `grammy/out/bot.js:91-100` — the default error handler stops the bot; `:383` — `catch` is a method.
- `grammy/out/bot.js:222-226` — `handleUpdate` needs `botInfo`.

Needs Node.js 22.18+.

What is left: the whole bot shares one book, so one person's `/tong` includes another person's expenses. Episode 5: debugging with AI.
