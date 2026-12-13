# Episode 4 — The agent loop: let the chatbot take several steps by itself

`src/agent.ts` calls the model, runs the tool it asks for, sends the result back and repeats until the model answers in text,
with a limit on the number of calls (6 by default). It adds the tool `add_item` (it only works while the order is still being brewed).

```bash
npm install
node src/ask-moc.ts        # 6 sample questions, the hardest needs 3 tools and 4 model calls
node src/limits.ts         # the same question but with only 2 calls allowed: the agent stops and says so honestly
node src/two-messages.ts   # two messages in a row: the agent forgets the order code the customer just said
```

- With the environment variable `ANTHROPIC_API_KEY`: calls the real Claude (model `claude-opus-5-5`, effort `low`).
- Without a key (or with `MOC_OFFLINE=1`): runs in **offline mode**, a scripted simulation that returns exactly the shape of the API response.
  It is not a real model.

Needs Node.js 22.18 or newer (runs `.ts` files directly).

What is left: every message starts with a fresh `messages` array, so the agent does not remember what the customer just said.
The next episode keeps the conversation history and deals with the context limit.
