# Episode 4 — Git branch, commits and a pull request for the first fix

The code is unchanged from episode 3. This episode puts the price fix and its tests into the shared code: create a branch, split two commits, push, open a pull request.

```bash
bash create-practice-repo.sh ~/moc-orders   # build a practice repo: main has the code of episode 1, the working folder has the uncommitted changes of episodes 2–3
cd ~/moc-orders
git status                           # 2 modified files, 5 untracked items (including .vscode/, wrong-test/ and a forgotten console.log line)
```

The "remote" is a bare repository next to it (`~/moc-orders.git`) that stands in for GitHub, so `git push` works without an account.

The steps in the post:

```bash
git switch -c fix/legacy-pos-order-price
git diff src/server.ts                        # you see the DEBUG console.log line, remove it
git add src/orders.ts src/server.ts           # commit 1: the fix
git commit                                    # fix: read prices like "35.000" from the old point-of-sale correctly
npm install && npm test                       # 11 tests pass
git add package.json package-lock.json src/orders.test.ts
git commit                                    # test: add Vitest and a test that locks the order 1044 bug
git push -u origin fix/legacy-pos-order-price
```

`PR-DESCRIPTION.md` is a sample pull request description.

Left over: the pull request received 12 comments. Next post: read them, reply and fix the code according to the review.
