# Episode 5 — Conversation memory and the context window

`src/session.ts` keeps the history of one conversation and sends it back to the model with every message, so the chatbot remembers
what the customer just said. `src/trim-history.ts` trims the history by turns, `src/remember.ts` keeps the order code being discussed.

```bash
npm install
node src/two-messages.ts     # two messages in a row: this time the agent remembers the order code
node src/morning-session.ts  # 30 messages: how much is sent on each call, how much adds up
node src/bad-trim.ts         # trimming by message count breaks a tool_use / tool_result pair
node src/forgot-order.ts     # three ways to choose the history, compared at the fifth message
```

- With the environment variable `ANTHROPIC_API_KEY`: calls the real Claude (model `claude-opus-5-5`, effort `low`).
- Without a key (or with `MOC_OFFLINE=1`): runs in **offline mode**, a scripted simulation. It is not a real model,
  and size is measured in characters instead of tokens.

Needs Node.js 22.18 or newer (runs `.ts` files directly).

What is left: everything the chatbot knows about the shop is still in the system prompt. Sending a long policy document
with every call is expensive; the next episode lets the agent find the right passage to read.
