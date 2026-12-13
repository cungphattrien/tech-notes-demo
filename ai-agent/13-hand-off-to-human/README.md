# Episode 13 — Hand off to a real person and write a log

Continues episode 12. The text now appears right away, but there are messages the agent should not answer by itself (allergies, refunds, an angry customer). This episode adds: a rule in code that decides when to hand off to a person, a hand-off ticket with a summary, a conversation status so the agent stays silent after the hand-off, and a JSON Lines log (phone numbers masked) so the whole conversation can be read back.

**Important:** no real model is called. `src/fake-model.ts` is a rule-based fake model, and its confidence is a number I picked. The 14 messages in `src/test-cases.ts` and the rules were written by the same person, so "nothing missed" here says nothing about new messages. Names, orders and phone numbers are all illustrative.

- `src/decision.ts`: the hand-off rules (safety → money → emotion → repetition → unsure).
- `src/switchboard.ts`: the conversation, the ticket, staff receiving / replying / closing the ticket.
- `src/log.ts`: the JSON Lines log, masks phone numbers.
- `src/naive.ts`: the first version, for comparison.
- `try-missed.ts`, `try-after-handoff.ts`, `try-log.ts`: three scripts that print the output used in the post.
- `src/handoff.test.ts`: 16 tests.

```bash
node try-missed.ts
node try-after-handoff.ts
node try-log.ts
node --test src/handoff.test.ts
```

Needs Node.js 22.18+ (runs `.ts` directly). No `npm install` needed.
