# Episode 1 — Read the stack trace

State after fixing the bug "the orders page crashes".

- Error: `TypeError: Cannot read properties of undefined (reading 'name')` in `customerLabel`.
- Cause: orders imported from the old point-of-sale (`source: "legacy-pos"`) are sold at the counter and have no `customer`, while the `Order` type says `customer` is always present.
- Fix: correct the type to match the real data (`customer?`) and show "WALK-IN CUSTOMER".

```bash
node src/server.ts
# http://localhost:3000/orders → 200
```

One problem left: look closely at the total of order 1044. Continue with episode 2.
