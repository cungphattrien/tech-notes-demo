# Episode 14 — After 2 weeks working with AI: a workflow that keeps your thinking

Continues episode 13. Everything is faster thanks to automation, so the remaining question is: do I still understand the code that AI writes? This episode has two small tools for two habits: looking at the diff before accepting (`check-diff.ts`) and guessing before AI acts (`predictions.ts`).

**Important note:**
- No AI is run in this episode. `check-diff.ts` only looks at the list of files and line counts (`git diff --numstat`), **it does not read the content**, so it cannot know whether the code is right or wrong.
- Running `check-diff.ts` on the real Git history of this demo repo gives real results; but the changes in the demo repo often add whole new folders (so a new `package.json` being flagged as a "sensitive file" is noise).
- The entries in the `predictions.ts` example in the post are illustrations, not anyone's measurements.

- `check-diff.ts`: five signals (code changed without tests, tests removed, a large diff, sensitive files, many files). The thresholds of 300 lines and 20 files are ones I chose myself.
- `predictions.ts`: a "guess first" log (JSON Lines), with `record`, `settle` and `summary`.
- `check-diff.test.ts`: 13 tests for both.

```bash
node check-diff.ts ../.. --history ai-dev      # the commits of the ai-dev folder in the demo repo
node check-diff.ts ../.. <commit-hash>
PREDICTIONS_FILE=log.jsonl node predictions.ts record "Add the /xoa command" "AI will add a function that deletes the last expense and a test for it"
node predictions.ts settle 1 right
node predictions.ts summary
npm test
```

Needs Node.js 22.18+ and Git. No `npm install` needed.
