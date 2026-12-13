# Episode 7: Validate incoming data with Zod

Continues episode 6. The Moc website is about to send orders through `POST /orders`. This episode adds that endpoint and validates the incoming data with Zod.

- `naive-version/`: the first POST version, which fully trusts the incoming data. `node naive-version/try-it.ts` shows that one broken order makes `GET /orders` return 500 for everyone.
- `src/order-schema.ts`: the Zod schema of an order from the website; the `NewOrder` type is inferred from the schema.
- `src/order-server.ts`: has `POST /orders`: reads the body (at most 100 KB), validates it, returns 201 or 400 with an error per field.
- `try-zod.ts`: sends five orders (one valid, four invalid) to the server and prints the results.

```bash
npm ci
npx vitest run src        # 5 file, 40 test
node naive-version/try-it.ts
node try-zod.ts
```

Requires Node.js 22.18+ (runs `.ts` files directly). Zod 4.6.7.
