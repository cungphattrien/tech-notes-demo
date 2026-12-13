# Episode 13 — Tests and CI for the blog

Continues episode 12. The blog has a newsletter form, and every time you change the code you worry about breaking something else. This episode uses the functions of the newsletter form themselves (`src/newsletter.ts`, copied from episode 12) to show: a green test suite does not necessarily protect anything, how to check with "deliberately breaking the code", and a GitHub Actions workflow that runs the type check and the tests on every push.

**Important note:** I cannot run GitHub Actions on my machine. `.github/workflows/ci.yml` was only checked by `check-ci.ts` (a few rules I set myself) and by running each command in it on my machine. The original workflow of the Tech Notes blog (`.github/workflows/ci.yml` in the blog repo) is longer (it adds a governance check, lint, build and npm audit). This episode has no Playwright (the blog does not use Playwright yet).

- `src/newsletter.ts`: the four pure functions of the sign-up form.
- `src/newsletter.skeleton.test.ts` (5 tests, the "happy path") and `src/newsletter.test.ts` (23 tests, boundaries and special cases).
- `break-code.ts`: changes `newsletter.ts` in one small place, runs the tests, and sees whether any test goes red. 10 deliberate bugs.
- `.github/workflows/ci.yml`, `check-ci.ts`, `check-ci.test.ts` (4 test), `bad-examples/bad-ci.yml`.

```bash
npm install
npm test                                        # 32 test
node break-code.ts src/newsletter.skeleton.test.ts    # 2/10 caught
node break-code.ts src/newsletter.test.ts            # 9/10 caught
node check-ci.ts .github/workflows/ci.yml
node check-ci.ts bad-examples/bad-ci.yml
```

Needs Node.js 22.18+. Vitest 5.1.0.
