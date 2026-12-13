# Episode 3 — Write the first test with Vitest to lock the bug down

The code is unchanged from episode 2 (the bug of order 1044 totaling 70 dong is fixed); Vitest and `src/orders.test.ts` are added.

```bash
npm install
npm test                       # = vitest run src: 11 tests of parsePrice, order 1044 and the four orders in data/orders.json
npx vitest src                 # watch mode: tests rerun whenever you save a file
npx vitest run wrong-test      # an example of a badly written test: it recomputes the expected result with the very logic under test
```

Try breaking it again: in `src/orders.ts`, change the line `items: raw.items.map(...)` of `normalizeOrder` to
`items: raw.items as OrderItem[]`, run `npm test`: 2 tests go red, reporting `expected 70 to be 70000`.
The file in `wrong-test/` stays green, because it compares the code with itself.

Left over: the fix and the tests live only on my machine. The next episode puts them into the shared code with a branch, commits and a pull request.
