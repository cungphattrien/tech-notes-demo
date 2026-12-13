# Episode 6: Naming and extracting functions, a safe refactor thanks to tests

Clean up `server.ts` of the Moc order system following Khoa's review notes (an illustrative character),
without changing behavior.

- `before/`: `server.ts` and `orders.ts` before the cleanup.
- `src/server.test.ts`: a characterization test, written BEFORE the cleanup, green on both the old and the new code.
- `src/order-file.ts`, `src/order-server.ts`, `src/server.ts`: the code after the split.
- `src/order-file.test.ts`, `src/order-server.test.ts`: tests that can only be written after the split.
- `replay-commits.sh <folder>`: builds a practice Git repository and recreates the four commits in the order of the post.

```bash
npm ci
npx vitest run src      # 4 file, 22 test
node src/server.ts      # http://localhost:3000/orders
```

Requires Node.js 22.18+ (runs `.ts` files directly).
