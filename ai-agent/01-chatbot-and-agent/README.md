# Episode 1 — How a chatbot, a workflow and an agent differ

The problem: the Mộc coffee shop gets many messages asking about opening hours, delivery fee, item prices and order status.
Three ways to answer automatically, all running without an API key:

```bash
node src/1-rule-chatbot.ts   # keyword matching: right on 5 of 8 sample messages
node src/1b-add-rules.ts     # patch it with more rules: fixes 3 old messages, breaks 2 new ones
node src/2-workflow.ts       # fixed steps: good for questions known in advance
node src/3-agent.ts          # agent loop: picks tools by itself, takes several steps
```

`3-agent.ts` uses a **fake model** so the shape of the loop is easy to see. Episode 2 calls a real LLM.
The data (shop, orders, phone numbers) is illustrative.
