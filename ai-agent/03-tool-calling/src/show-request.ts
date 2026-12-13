// Print the whole exchange for the question about order 1041: 4 messages, 2 model calls.
// Run in offline mode so the result is the same every time.
import type Anthropic from "@anthropic-ai/sdk";

import { TOOLS, runTool } from "./tools.ts";
import { offlineModel } from "./offline.ts";
import { SYSTEM_V3 } from "./prompts.ts";

console.log("The first tool in the list sent with every request:");
console.log(JSON.stringify(TOOLS[0], null, 2));

const messages: Anthropic.MessageParam[] = [{ role: "user", content: "Đơn 1041 của em giao chưa ạ?" }];
const call1 = offlineModel(SYSTEM_V3, messages);
const toolUse = call1.content.find((b) => b.type === "tool_use")!;
const outcome = runTool(toolUse.name, toolUse.input);
messages.push({ role: "assistant", content: call1.content });
messages.push({ role: "user", content: [{ type: "tool_result", tool_use_id: toolUse.id, content: outcome.content }] });
const call2 = offlineModel(SYSTEM_V3, messages);
messages.push({ role: "assistant", content: call2.content });

console.log(`\nCall 1: stop_reason = "${call1.stop_reason}". Call 2: stop_reason = "${call2.stop_reason}".`);
console.log("The messages array after two calls:");
for (const m of messages) console.log(`${m.role}: ${JSON.stringify(m.content)}`);
