# Lesson 10 — How to ask your colleagues the right way

Every detail about Minh, company A, Phuc, the error `ENOTFOUND db`, the dates and the messages is illustrative. It continues lesson 9: Minh is stuck on a strange error when running tests and loses almost an afternoon trying alone without asking anyone.

- `bad-question.txt`: the first message of Minh (it lacks almost everything).
- `good-question.txt`: the message after fixing it, with all six parts.
- `question-template.txt`: a template to fill in.
- `src/check-question.ts` and `check.ts`: check whether a message has all six parts (they only check that each part is present, not its quality).
- `src/check-question.test.ts`: 7 tests, including two tests that record the limits of the checker.

```bash
node check.ts bad-question.txt
node check.ts good-question.txt
node --test src/check-question.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install).
