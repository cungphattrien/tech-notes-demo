# Episode 10 — Eval: a test suite for an AI agent

Continues episode 9. The Mộc agent has a few protection layers, but nobody knows whether it gets worse after each change. This episode builds a small eval: 12 test cases, graded by code on the run's "trace" (the tools called, whether it handed off to a human, what the answer says), run many times per case, with a "gate" that decides whether to merge or block a change.

**Important:** no real model is called. `src/agent.ts` uses a fake "model" (it obeys the customer's command, and about 1 time in 10 it skips the tool and guesses). Both versions `v1` and `v2` are simulated: `v2` imitates a "make it friendlier" change that removed the layer that blocks refund promises. The lesson is in how it is graded, not in how smart the fake model is.

- `src/data.ts`: three illustrative orders.
- `src/agent.ts`: a compact agent that returns the "trace" of each run.
- `src/test-cases.ts`: 12 test cases, each with a list of things to check.
- `src/grade.ts`: grades one run trace with code.
- `src/run-eval.ts`: runs each case N times, groups by group, pass/fail gate.
- `run.ts`: prints the results of `v1` and `v2`. `verbatim-compare.ts`: the first way of grading (wrong). `measure-stability.ts`: number of runs and number of model calls.
- `src/eval.test.ts`: 7 tests.

```bash
node run.ts v1 v2
node verbatim-compare.ts
node measure-stability.ts
node --test src/eval.test.ts
```

Needs Node.js 22.18+ (runs .ts files directly, nothing to install). All names, phone numbers and orders are illustrative.
