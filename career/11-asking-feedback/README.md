# Lesson 11 — Ask senior colleagues for feedback effectively

Every detail about Minh, company A, Phuc, Ms. Hanh, the pull request, the dates and the messages is illustrative. It continues lesson 10: Minh now knows how to ask when he is stuck, but after two weeks he still does not know whether he is doing well.

- `bad-request.txt`: the first message of Minh that asks for feedback (vague).
- `good-request.txt`: the message after fixing it (specific, with a limit).
- `src/check-request.ts` and `check-request.ts`: check whether a message that asks for feedback has all five parts (they only check that each part is present, not its quality).
- `feedback-log.txt`: the log of the tasks that came out of the feedback, one task per line.
- `src/track.ts` and `track.ts`: sort the tasks by status on a date (done but not reported back, overdue, within the deadline, loop closed).
- `src/asking-feedback.test.ts`: 8 tests, including one that records a known limit of the checker.

```bash
node check-request.ts bad-request.txt
node check-request.ts good-request.txt
node track.ts feedback-log.txt 2026-12-16
node --test src/asking-feedback.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install).
