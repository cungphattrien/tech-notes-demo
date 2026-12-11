# Lesson 9 — The first week at work

Every detail about Minh, company A, Phuc, Ms. Hanh, the working days and the journal is illustrative. It continues lesson 8: Minh signed the offer letter and the first day of work is 01/12/2026.

- `timeline.ts` — the map of the 60 probation days (01/12/2026 to 29/01/2027): which date day N is, which weekday, and how many real working days there are.
- `check-setup.ts` — checks whether the machine is ready (Node.js, Git, Git identity, SSH key); it only prints ✓/✗ and never prints personal values.
- `daily-journal.md` — a sample end-of-day journal.
- `calculations.test.ts` — 6 tests.

```bash
node timeline.ts
node check-setup.ts
node --test calculations.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install). The result of `check-setup.ts` depends on your machine.
