# Episode 12 — Environment variables and configuration: no more "it works on my machine"

Continues episode 11. Khoa pulls `main` and the server fails to run, while it runs fine on your machine. This episode builds a small order server that reads its configuration from environment variables in two ways: reading `process.env` directly (which produces five common bugs), then collecting everything in `src/config.ts` with Zod validation, using a `.env` file through `node --env-file`.

The API key in the demo is a fake string. No `.env` file is committed; there is only `.env.example`.

- `src/server-naive.ts`: the first version, reading `process.env` everywhere.
- `src/config.ts`: reads, validates and converts the configuration once; if anything is wrong it stops and lists every problem.
- `src/server.ts`: the server that uses `config.ts`.
- `.env.example`: the list of variables, their meaning and defaults.
- `src/config.test.ts`: 12 test.

```bash
npm install
node src/server-naive.ts            # try the errors: PORT=abc, PORT=, LOG_REQUESTS=false, missing key
cp .env.example .env                 # then fill in ORDER_API_KEY
npm start                            # node --env-file=.env src/server.ts
node --test src/config.test.ts
```

Requires Node.js 22.18+ (runs `.ts` files directly, and `--env-file`). Setting a variable in PowerShell: `$env:PORT = "abc"`.
