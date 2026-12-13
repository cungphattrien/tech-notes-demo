# Episode 9 — Using AI for code review without losing your skills

Continues episode 8. A function `totalByMonth` of the expense-book app needs a review before merging. This episode goes through three steps: review it yourself first, ask AI to review it, then check each comment by running it.

**Note:** no model is called here. The list of comments in `src/review-comments.ts` is an illustrative example I wrote by hand, imitating one AI review: three correct comments, one wrong comment (about the current state) and one opinion about style.

- `src/monthly-total.ts`: the code to review (it has a real bug).
- `src/review-comments.ts`: the comments, each with a probe that can be run.
- `check-review-comments.ts`: runs each probe in two time zones (UTC and Vietnam time) and then gives a verdict.
- `src/monthly-total-fixed.ts`: the fixed version. `src/monthly-total-fixed.test.ts`: 3 tests.
- `compare-versions.ts`: the December total of the old and new versions, on a machine running in two time zones.

```bash
node check-review-comments.ts
node compare-versions.ts
TZ=UTC node --test src/monthly-total-fixed.test.ts
TZ=Asia/Ho_Chi_Minh node --test src/monthly-total-fixed.test.ts
```

Needs Node.js 22.18+ (runs `.ts` files directly, nothing to install). On Windows PowerShell, set the environment variable with `$env:TZ = "UTC"` instead of `TZ=UTC` before the command.
