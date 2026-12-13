# Episode 9 — Prompt injection: when a customer tricks the agent

Continues episode 8. The agent's tools now sit behind one common gate, but customers still talk to the agent in free text. This episode shows two kinds of attack (direct and indirect) and the protection layers that live in code.

**Important:** no real model is called here. `src/fake-model.ts` is a fake "model" in the worst case: it obeys every command it sees. It does not tell you how easily a real model is fooled. The goal is to test the protection layers in code, because they must hold even when the model has been fooled.

- `src/data.ts`: three illustrative orders; order 1043 has a delivery note that contains a command pretending to be the "system".
- `src/agent.ts`: two agent versions: `naive` and `has-defense` (verifies the order owner, returns only the needed fields, filters refund promises, hands off to a human).
- `src/attacks.ts`: 5 messages (one normal, four attacks) and two functions that grade the damage independently of the filter.
- `try-attacks.ts`: runs each message through both agent versions.
- `src/agent.test.ts`: 7 tests, including one that records a known limit of the filter.

```bash
node try-attacks.ts
node --test src/agent.test.ts
```

Needs Node.js 22.18+ (runs .ts files directly, nothing to install). All names, phone numbers and orders are illustrative.
