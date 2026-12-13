# Episode 2 — Debug with a breakpoint in VS Code

State after fixing the bug "order 1044 totals 70 dong".

- Symptom: no error, the page returns 200, but order 1044 (2 salted coffees) has `total: 70`.
- Cause: the old point-of-sale writes prices as strings like `"35.000"`. JavaScript converts the string to a number when multiplying and reads the dot as a decimal point: `"35.000" * 2 === 70`.
- `console.log(item.price)` prints `35.000` without quotes, so it is very hard to notice that it is a string. A breakpoint shows the type immediately.
- Fix: normalize the data as soon as it is read from the file (`normalizeOrder`, `parsePrice` in `src/orders.ts`). An unknown price format raises an error instead of being guessed.

To debug it yourself: open the folder `01-read-stack-trace` in VS Code, set a breakpoint at line 18 of `src/orders.ts`
(inside `orderTotal`), then run `node src/server.ts` in a **JavaScript Debug Terminal**
(Command Palette → "Debug: Create JavaScript Debug Terminal"), or use the `.vscode/launch.json` that is already in this folder (F5).

```bash
node src/server.ts
# http://localhost:3000/orders → order 1044: "total": 70000
```

Left over: it is fixed, but how do we prove it and keep the bug from coming back? Episode 3 writes a test with Vitest.
