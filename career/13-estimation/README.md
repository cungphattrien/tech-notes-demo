# Lesson 13 — Estimate time and report progress

Every detail about Minh, Phuc, the task "add an orders filter by date", the pull request and the history numbers is **illustrative** (the domain `.example`). It continues lesson 12: Minh gets a task on Monday, believes it takes two days, is still not done on Wednesday, and does not know what to tell Phuc because the number of two days was only a guess.

- `history.json`: 8 tasks Minh did before, each with the estimated hours and the actual hours (illustrative numbers).
- `src/estimate.ts`: the slip factor (actual / estimated), percentiles, an estimate as a range from small tasks, and turning hours into calendar days (weekends skipped).
- `src/progress.ts`: `forecast` (when to report early, the 25% threshold is my own) and `checkReport` (the five parts of a progress report, only checking presence with keywords).
- `try-estimate.ts`, `try-progress.ts`: two scripts that print the output used in the post.
- `bad-report.txt`, `good-report.txt`: two progress reports to compare.
- `src/estimate.test.ts`: 16 tests, including one that records a limit of `checkReport`.

```bash
node try-estimate.ts
node try-progress.ts
node --test src/estimate.test.ts
```

Needs Node.js 22.18+. No `npm install` needed. One working day counts as 5 focused hours (my assumption, every person is different); there are only 8 tasks in the history so the percentiles are very rough.
