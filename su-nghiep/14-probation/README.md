# Lesson 14 — End of the 2-month probation: self-review and the plan for the first year

Every detail about Minh, Phuc, Ms. Hanh, Karl, the PRs, the dates and the hours in this folder is **illustrative** (the domain `.example`, no real company). It continues lesson 13: the two months of probation are almost over, and Minh wants to review himself with evidence before other people review him.

- `work-notes.json`: the work notes of Minh over 8 weeks (12 notes), each note linked to one or more skills, with evidence and an outcome.
- `self-review.ts`: `statistics` (how much evidence each skill has, which skill has none) and `checkSelfReview` (whether a self-review has five parts, has evidence attached, and does not use empty adjectives). It only checks presence with keywords and evidence patterns, it **does not understand the content**.
- `self-review-bad.md`, `self-review-good.md`: two versions to compare.
- `self-review.test.ts`: 12 tests, including one that records a known limit.

```bash
node self-review.ts stats
node self-review.ts check self-review-bad.md
node self-review.ts check self-review-good.md
node --test self-review.test.ts
```

Needs Node.js 22.18+. No `npm install` needed. The list of seven skills is an assumption of the illustrative team; your team will have a different list.
