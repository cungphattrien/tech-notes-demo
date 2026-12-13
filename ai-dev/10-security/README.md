# Episode 10 — Security when using AI: keys, data and code

Continues episode 9. When asking AI to fix the expense-book bot, people often paste a whole log or config file into the chat, and in it there are tokens, database passwords and user information. This episode builds a small filter that hides those things before pasting, a folder scanner, and covers what to do once something has leaked.

**Note:** every key, token, password, phone number and email in this folder is FAKE, assembled from several pieces at runtime (see `src/sample-log.ts`) so the file does not contain a whole string that looks like a real key. The filter only recognizes known shapes, so it is a net, not a shield.

- `src/secrets.ts`: `redactSecrets` finds and hides 7 kinds (a URL with a password, a Telegram bot token, an AWS key, a JWT, `key=value` assignments, an email, a phone number), and skips placeholder values such as `your_token_here`.
- `src/sample-log.ts`: a bot error log rebuilt for illustration, and the fake values.
- `redact-before-pasting.ts`: hides secrets in a piece of text (the sample log by default).
- `scan-folder.ts`: scans a folder for secrets in files, and checks whether `.env` is excluded by `.gitignore`. Its `--demo` mode builds a sample project in a temp folder.
- `src/secrets.test.ts`: 7 tests, including one that records a known limit.

```bash
node redact-before-pasting.ts
node scan-folder.ts --demo
node --test src/secrets.test.ts
```

Needs Node.js 22.18+ (runs `.ts` files directly, nothing to install).
