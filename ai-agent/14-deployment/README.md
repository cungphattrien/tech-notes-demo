# Episode 14 — Put the AI agent in production: health checks, monitoring, a kill switch

Continues episode 13. The Mộc agent knows how to hand off to a person, but it only runs as a library on a laptop. This episode wraps it in an HTTP service with what a real service needs: `/healthz` and `/readyz`, rate and size limits, metrics (counts, p50/p95 latency), a switch to turn the agent off, a graceful stop, and configuration from environment variables.

**Important:** I did **not** put it on any server, so there are no numbers from a real environment. The model is a fake model (`MODEL_LATENCY_MS` simulates latency), and everything runs on my machine with Node 22 on Windows. A graceful stop on an outside SIGTERM can **not** be tried on Windows (SIGTERM kills the process at once); the `stop()` function was tried directly.

- `src/config.ts`: reads and validates environment variables, reports every wrong place at once.
- `src/server.ts`: the HTTP server (`POST /message`, `GET /healthz`, `/readyz`, `/metrics`).
- `src/meter.ts`: in-memory counters and latency measurement.
- `src/switchboard.ts`, `decision.ts`, `fake-model.ts`, `log.ts`, `test-cases.ts`, `data.ts`: the switchboard of episode 13 (adds `handOffDirectly` and the reason `agent-off`).
- `run.ts`: runs the service (`npm start`, needs `.env`, see `.env.example`).
- `try-load.ts`: tries steady load, a burst, the kill switch and the graceful stop.
- `src/deployment.test.ts`: 15 tests (runs a real server on a random port).

```bash
cp .env.example .env     # fill in ADMIN_KEY (at least 16 characters)
npm start
node try-load.ts
npm test
```

To send a test with curl on Windows: put the JSON in a file and use `curl --data-binary @message.json localhost:3300/message`, because `-d` with accented text can break the encoding. Needs Node.js 22.18+. No `npm install` needed.
