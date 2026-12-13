// Application 2: the chatbot. Get the tool list from the MCP server, convert it to the shape the Anthropic API accepts, then run one round of tool calling.
// No ANTHROPIC_API_KEY needed: the tool_use block below is written by hand in place of the model's answer. Run: node src/try-chatbot.ts
import { callTool, connectToServer } from "./mcp-client.ts";

const client = await connectToServer();
const { tools } = await client.listTools();

// MCP and the Anthropic API are almost the same shape: rename inputSchema to input_schema, and drop the $schema field (the JSON Schema version line) to keep it short.
const toolsForModel = tools.map(({ name, description, inputSchema: { $schema, ...inputSchema } }) => ({ name, description, input_schema: inputSchema }));
console.log("Tool given to the model:", JSON.stringify(toolsForModel.find((t) => t.name === "get_order"), null, 2));

// Suppose the model answers with this tool_use block (the customer asked: "đơn 1042 của em đâu rồi?").
const toolUse = { type: "tool_use", id: "toolu_01", name: "get_order", input: { order_id: "1042" } };
const outcome = await callTool(client, toolUse.name, toolUse.input);
// This block will be sent back to the model on the next turn, just like in the tool calling episode.
console.log("Sent back to the model:", JSON.stringify({ type: "tool_result", tool_use_id: toolUse.id, content: outcome.content, is_error: outcome.error }));
await client.close();
