# Lesson 7 — Answer behavioral questions with STAR

Every detail about Minh, his friend Hung, his friend Lan and the project team is illustrative.

- `story-bank.md` — a bank of three stories of Minh, four STAR lines each.
- `behavioral-questions.md` — eight common behavioral questions, which story each one uses.
- `answer-before.md` — the first answer of Minh to the question about a conflict in the team.
- `answer-after.md` — the version rewritten in STAR.
- `check-star.ts` — counts the words of each part, estimates the speaking time, warns when it is off.

```bash
node check-star.ts answer-before.md        # 3 warnings about structure, 1 about "bọn em" (we)
node check-star.ts answer-after.md         # no warning
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install). The warning thresholds and the speaking speed (130 words/minute) are numbers I chose myself,
not anyone's standard.
