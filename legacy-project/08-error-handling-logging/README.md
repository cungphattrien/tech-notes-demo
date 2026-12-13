# Episode 8: Error handling and logging

Continues episode 7. The order server of the Moc shop already rejects broken orders, but when something happens while nobody is watching, it leaves too little to find the cause. This episode adds JSON logs with a `requestId`, separates the sender's errors (4xx, warn) from the server's errors (5xx, error), and keeps the original error when wrapping errors (`cause`).

- `episode-07/order-server.ts`: the server of episode 7. `node try-before.ts` shows what it leaves behind when a GET fails.
- `src/logger.ts`: a small JSON logger (`createLogger`, `child`, `describeError`).
- `src/order-server.ts`: writes one summary line per request, logs why an order was rejected, catches unexpected errors and returns an error id to the caller.
- `src/orders.ts`: `listOrders` wraps errors together with the order id.
- `try-logging.ts`: sends three requests to the server with logging and prints the log.

```bash
npm ci
npx vitest run src      # 7 file, 47 test
node try-before.ts
node try-logging.ts
```

Requires Node.js 22.18+ (runs `.ts` files directly). No logging library is added: the hand-written logger only shows the idea.
