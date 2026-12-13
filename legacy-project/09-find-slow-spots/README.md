# Episode 9 — Find the slow spot: measure first, fix later

Continues episode 8. The log of the order server records the processing time of each request; this episode adds the `/report` route (total spending per customer), finds that it is slow with 50.000 orders, and locates the slow spot by measuring.

- `src/report.ts`: the report using a `Map`. `src/report-old.ts`: the first version using `find`, kept to compare results.
- `src/generate-data.ts`: generates N fake orders, always the same on every run.
- `try-slow-log.ts`: the server with logging, calls `/orders` and `/report`, prints the summary log lines.
- `measure.ts`, `try-guess.ts`: measure the first version; measure money formatting and JSON separately (a wrong hypothesis).
- `read-profile.ts`: reads a `.cpuprofile` file and prints the most time-consuming functions.
- `measure-many.ts`: compares the two versions at 4 data sizes, median of 5 runs.

```bash
npm ci
npx vitest run                                   # 8 file, 51 test
node try-slow-log.ts
node try-guess.ts
node --no-turbo-inlining --cpu-prof --cpu-prof-dir=prof measure.ts
node read-profile.ts prof/*.cpuprofile
node measure-many.ts
```

Requires Node.js 22.18+. Timings were measured on my machine (Windows 11); your machine will give other numbers, but the ratio between the versions will be similar.
