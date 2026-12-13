# Episode 13 — A README so a newcomer can run the project

Continues episode 12. The order server reads its configuration neatly, but a newcomer to the team still loses half a day before the project runs. This episode writes the README for that project, then checks it in two ways: a fake "newcomer" (a script) follows the README in an empty folder, and a check that the README is not stale compared with the code.

**Important note:** `try-readme.ts` only checks whether a computer can follow the README (it takes 3.5 seconds). It does not check whether the README is easy for a human to understand, and it does not measure "10 minutes". The script was written and run on Windows (it uses `taskkill` to stop the server).

- `README.md`: the new README of the project (this episode is about this file).
- `README-old.md`: the first README (two command lines) for comparison. `README-stale.md`: a README that is deliberately out of date.
- `scripts/setup.ts` (+ test): `npm run setup` creates `.env` with a random key.
- `try-readme.ts`: follows the `npm` commands in the bash block of a README, in an empty folder.
- `check-readme.ts` (+ test): checks that the sections, paths and npm commands still exist.
- `src/`, `data/`, `.env.example`: the project of episode 12.

```bash
npm install
node try-readme.ts README-old.md      # the newcomer gets stuck at npm start
node try-readme.ts README.md          # it runs
node check-readme.ts README.md
node check-readme.ts README-old.md
node check-readme.ts README-stale.md
npm test                             # 23 test
```

Requires Node.js 22.18+. All names and orders are illustrative.
