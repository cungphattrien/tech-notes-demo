# Episode 1 — Write the spec before the prompt

Side project: **an expense book over chat messages** (send `cà phê 35k` and one expense is recorded).

- `SPEC.md` — spec v1: the problem, the scope, the table of amount-reading rules, the definition of done.
- `PROMPTS.md` — a vague prompt and a prompt with the spec attached, for the same job.
- `src/guess-version.ts` — an implementation in the "guessing" style (from a vague prompt), graded by the spec table: exactly 5/10 right.
- `src/parse-expense.ts` + `src/parse-expense.test.ts` — the function that reads a message; each row of the spec table is one test.

```bash
node src/guess-version.ts                 # the guessing version: 5/10 rows right
node --test src/parse-expense.test.ts   # 11 tests, needs Node.js 22.18+
```

## Known issues
`cà phê 35 nghìn` is currently read as 35 dong (note "cà phê nghìn") — the word "nghìn" is not in the spec's example table, so there is no test for it. See the post, the section "Passing tests does not mean you understand the code".
