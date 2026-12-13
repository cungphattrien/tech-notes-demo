# Episode 11 — Run an agent without burning your wallet: cache, small model, limits

Continues episode 10. One run of the eval suite is 85 model calls, and real customers write all day. This episode simulates a day of 200 messages at the Mộc shop and compares the cost across four ways of operating: prompt cache, choosing the model per message, remembering general answers, and limiting the number of calls.

**Important:** no real model is called. Token counts are estimates (3 characters per token), the price list is an ASSUMPTION, and the cache factors (write 1.25 times, read 0.1 times) come from Anthropic's documentation. Read the results as percentages between the approaches, not as dollar amounts.

- `src/token.ts`, `src/prices.ts`: token estimate, assumed price list, the formula for the cost of one call.
- `src/policy.ts`: the fixed instructions sent with every call (about 630 tokens).
- `src/prompt-cache.ts`: simulates the prompt cache (identical prefix, expires after 5 minutes or 1 hour, minimum size).
- `src/routing.ts`: choose the small or the large model in code.
- `src/answer-cache.ts`: remember answers in two ways, one wrong and one right.
- `src/simulation.ts`: generates 200 messages of the day and computes the cost.
- `run.ts`: compares five ways of operating. `try-time-at-start.ts`, `try-answer-cache.ts`: two common mistakes.
- `src/cost.test.ts`: 9 tests.

```bash
node run.ts
node try-time-at-start.ts
node try-answer-cache.ts
node --test src/cost.test.ts
```

Needs Node.js 22.18+ (runs .ts files directly, nothing to install). All names, phone numbers and orders are illustrative.
