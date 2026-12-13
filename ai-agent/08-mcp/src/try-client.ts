// Application 1: an assistant for the staff at the counter, calling tools directly. Run: node src/try-client.ts
import { callTool, connectToServer } from "./mcp-client.ts";

const client = await connectToServer();
const { tools } = await client.listTools();
console.log(`The server has ${tools.length} tools: ${tools.map((t) => t.name).join(", ")}`);

for (const [name, rawInput] of [
  ["get_order", { order_id: "1041" }],
  ["add_item", { order_id: "1041", item: "Bạc xỉu", quantity: 2 }],
  ["add_item", { order_id: "1042", item: "bạc xỉu", quantity: 1 }],
  ["get_order", { order_id: "104" }],
] as const) {
  const outcome = await callTool(client, name, rawInput);
  console.log(`${name} ${JSON.stringify(rawInput)} → ${outcome.error ? "ERROR: " : ""}${outcome.content}`);
}
await client.close();
