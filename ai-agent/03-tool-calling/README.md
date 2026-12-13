# Episode 3 — Tool calling: let the chatbot look up real orders

The Mộc chatbot is given two tools (`get_order`, `find_order_by_phone`). When a customer asks about an order,
the model returns a `tool_use` block; the code runs the real function and sends a `tool_result` back so the model can write the answer.

```bash
npm install
node src/ask-moc.ts                 # 4 sample questions, at most ONE round of tool calls each
node src/show-request.ts            # prints the tool definitions and all 4 messages of the exchange about order 1041
node src/stuff-everything-in-prompt.ts   # the first approach: put 200 orders into the system prompt, how long is it
```

- With the environment variable `ANTHROPIC_API_KEY`: calls the real Claude (model `claude-opus-5-5`, effort `low`).
- Without a key (or with `MOC_OFFLINE=1`): runs in **offline mode**, a scripted simulation that returns exactly the shape of the API response
  (a `tool_use` block, `stop_reason: "tool_use"`). It is not a real model.

Needs Node.js 22.18 or newer (runs `.ts` files directly).

What is left: a question that needs two steps (find the order by phone number, then look at its status) stops half way,
because the code only runs one round. The next episode turns that into an agent loop.
