# Episode 2 — Your first LLM call with TypeScript

A chatbot that answers the Mộc shop's frequent questions with one LLM call (Claude, through the official SDK `@anthropic-ai/sdk`).

```bash
npm install
node src/ask-moc.ts v1        # the system prompt only has a role: it guesses hours, guesses prices, makes up the order status
node src/ask-moc.ts v2        # has the shop info + may say "cannot look it up yet" + a layer that blocks guesses
node src/show-request.ts      # see the request that is sent: it holds no order data at all
node src/check-fabrication.test.ts # test of the layer that blocks guessed order statuses
```

- With the environment variable `ANTHROPIC_API_KEY`: calls the real Claude (model `claude-opus-5-5`, effort `low`).
- Without a key (or with `MOC_OFFLINE=1`): runs in **offline mode**. This is a scripted simulation, not a real model;
  it imitates two common behaviours so you can run the code right away. A real model answers differently every time.

Needs Node.js 22.18 or newer. Never commit an API key: put it in an environment variable or a `.env` file (already in `.gitignore`).

What is left: the chatbot has stopped making things up, but it still cannot answer "has order 1041 been delivered". Episode 3 lets it look up real orders with tool calling.
