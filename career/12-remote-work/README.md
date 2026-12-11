# Lesson 12 — Remote work and asynchronous communication

Every detail about Minh, company A, Phuc, Ms. Hanh, Karl, the pull request, the links and the messages is illustrative (the domain `.example`). It continues lesson 11: the whole team works remotely three days a week and the other person no longer sits next to you to answer at once.

- `bad-message.txt`: a message that asks for work in the style "are you free yet".
- `good-message.txt`: a message that asks for work so that the reader can act at once even when reading a few hours later, in another time zone.
- `check-message.ts`: checks five parts (no permission asked first, has context, says clearly what is needed, a deadline with a time and a time zone, says what you do while waiting). It only checks presence with keywords.
- `team.json`: four people, four time zones (Vietnam, Singapore, Berlin), each one works 09:00–18:00 in their own time.
- `overlap.ts`: finds the window in which the whole team works on one day, with daylight saving time included.
- `remote-work.test.ts`: 12 tests, including one that records a known limit of the message checker.

```bash
node check-message.ts bad-message.txt     # 0/5
node check-message.ts good-message.txt    # 5/5
node overlap.ts team.json 2026-12-14      # overlap 120 minutes
node overlap.ts team.json 2027-07-12      # Berlin changes its clock: overlap 180 minutes
node --test remote-work.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install).
