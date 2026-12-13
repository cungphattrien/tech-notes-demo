# Episode 12 — Streaming: the customer sees text right away instead of waiting for the whole answer

Continues episode 11. The bill is lighter, but the customer still looks at an empty chat box for a few seconds. This episode changes the Mộc shop's chat route to return the answer piece by piece with Server-Sent Events, and writes the client side that reads that stream.

**Important:** no real model is called. `lib/fake-model.js` is a fake model: it waits 800 ms and then emits a piece every 25 ms (numbers I picked to make them easy to measure). The chat box `app/chat-box.js` had not run in a real browser when the post was written; its stream reading uses exactly the `SseReader` and `TextDecoder` that the scripts and tests in this folder have run.

- `app/api/chat-wait-full/route.js`: the old version, waits for the whole answer and returns one JSON blob.
- `app/api/chat/route.js`: the streaming version, SSE, stops the model when the customer disconnects.
- `lib/sse.js`: builds SSE events and the buffered reader `SseReader`.
- `lib/fake-model.js`: the fake model.
- `app/chat-box.js`: the chat box (Client Component) that reads the stream and appends text.
- `measure-timing.js`: measures the time to the first text and to the full answer. `try-abort.js`: cut the connection half way. `try-split-chunk.js`: two bugs when a chunk is cut.
- `lib/sse.test.js`: 9 tests.

```bash
npm install
npm run build && npm start      # port 3200
node measure-timing.js          # in another terminal
node try-abort.js
node try-split-chunk.js         # no server needed
node --test lib/sse.test.js
```

Needs Node.js 22.18+. Next.js 16.4.4. All names and answers are illustrative.
