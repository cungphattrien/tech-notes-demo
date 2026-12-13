// Measure the two things a customer feels: how long until the first text appears, and how long until the whole answer is there.
// Run after `npm run build` and `npm start` on port 3200:  node measure-timing.js
const BASE = "http://localhost:3200";
const counter = () => performance.now();

async function measurePath(path) {
  const startedAt = counter();
  const response = await fetch(`${BASE}${path}`, { method: "POST", body: JSON.stringify({ message: "Giao hàng thế nào?" }) });
  const reader = response.body.getReader();
  let firstText = null;
  let chunkCount = 0;
  for (;;) {
    const { value, done } = await reader.read();
    if (done) break;
    chunkCount += 1;
    if (value.length > 0 && firstText === null) firstText = counter() - startedAt;
  }
  const total = counter() - startedAt;
  return { path, firstText: Math.round(firstText), total: Math.round(total), chunkCount, kind: response.headers.get("content-type") };
}

for (const path of ["/api/chat-wait-full", "/api/chat"]) {
  const outcome = await measurePath(path);
  console.log(`${outcome.path.padEnd(18)} first text after ${String(outcome.firstText).padStart(4)} ms, full answer after ${String(outcome.total).padStart(4)} ms, ${outcome.chunkCount} chunks (${outcome.kind})`);
}
