// The customer closes the tab midway: read a few pieces, then drop the connection. The server must stop asking the model.
// Run while the server is running on port 3200:  node try-abort.js   then look for the line "[chat] customer disconnected..." in the server's terminal.
const controller = new AbortController();
const response = await fetch("http://localhost:3200/api/chat", {
  method: "POST",
  body: JSON.stringify({ message: "Giao hàng thế nào?" }),
  signal: controller.signal,
});
const reader = response.body.getReader();
let chunkCount = 0;
while (chunkCount < 10) {
  const { done } = await reader.read();
  if (done) break;
  chunkCount += 1;
}
console.log(`received ${chunkCount} chunks, disconnecting`);
controller.abort();
await new Promise((done) => setTimeout(done, 500));
