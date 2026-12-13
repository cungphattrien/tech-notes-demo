# Episode 11 — Handle a merge conflict and rebase without fear of losing code

Continues episode 10. Two people edited the delivery fee function of the Moc shop: you added a fee by distance on your own branch, while Khoa merged a new promotion into `main`. When you merge `main` into your branch, Git reports a conflict. This episode builds exactly that situation in a real repository and goes through each way to handle it: `merge`, `rebase`, the abort commands, and how to recover from a wrong choice.

All names (the Moc shop, Khoa), email addresses and amounts are illustrative.

- `build-conflict-repo.sh`: builds the repo `moc-conflict` with the conflict ready (branch `feat/delivery-fee-by-km` has 2 commits, `main` has 1 more commit from Khoa).
- `check.ts`: five checks for the function `deliveryFee`; copy it into the repo folder and do NOT `git add` it.
- `conflict.test.ts`: 7 tests, each builds a fresh repo in a temporary folder and verifies every step of the post.

```bash
bash build-conflict-repo.sh
node --test conflict.test.ts
```

Requires Git, bash (Git Bash on Windows) and Node.js 22.18+ (runs `.ts` files directly, nothing to install). Commit hashes (like `2b19d91`) differ on every build, because Git includes the commit time.
