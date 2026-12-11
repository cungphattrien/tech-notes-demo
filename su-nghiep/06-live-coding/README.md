# Lesson 6 — Pass the technical interview round and live coding

Minh and company A are illustrative. The exercise is a typical live coding task, solved in 20 minutes.

- `practice/first-attempt.ts` — the version written in a hurry in the first 6 minutes, before asking about the task: wrong on the first example.
- `practice/top-notes.ts` — the version after asking about the task and walking through the example by hand.
- `practice/top-notes.test.ts` — 7 tests, each one protects one rule of the task.

```bash
node practice/first-attempt.ts             # hurried version: counts wrong
node practice/top-notes.test.ts            # fixed version: 7 tests
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install).

What is left: after the technical round comes the round with HR, who asks about Minh himself and not about code. Lesson 7.
