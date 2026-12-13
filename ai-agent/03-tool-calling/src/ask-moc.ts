// Run: node src/ask-moc.ts
// For each question: call the model once; if the model asks for a tool, run the tool,
// send the result back and call the model a second time to write the answer. Only ONE round like this.
import type Anthropic from "@anthropic-ai/sdk";

import { runTool } from "./tools.ts";
import { hasKey, callModel, getText, MODEL } from "./call-llm.ts";
import { SYSTEM_V3 } from "./prompts.ts";

const QUESTIONS = [
  "Quán mở cửa mấy giờ vậy ạ?",
  "Đơn 1041 của em giao chưa ạ?",
  "Đơn #1099 sao chưa thấy ạ",
  "Sáng nay em đặt mà chưa thấy ai gọi, sđt 0901000001",
];

console.log(hasKey() ? `Calling the real Claude (${MODEL})\n` : "OFFLINE mode (simulated, not a real model)\n");

async function ask(question: string): Promise<string> {
  const messages: Anthropic.MessageParam[] = [{ role: "user", content: question }];
  const call1 = await callModel(SYSTEM_V3, messages);
  if (call1.stop_reason !== "tool_use") return getText(call1.content);

  // The model asks for a tool: run each tool_use block, put all the results in ONE message.
  const results: Anthropic.ToolResultBlockParam[] = [];
  for (const block of call1.content) {
    if (block.type !== "tool_use") continue;
    const outcome = runTool(block.name, block.input);
    console.log(`  [tool] ${block.name}(${JSON.stringify(block.input)}) → ${outcome.content}${outcome.error ? "  (is_error)" : ""}`);
    results.push({ type: "tool_result", tool_use_id: block.id, content: outcome.content, is_error: outcome.error });
  }
  messages.push({ role: "assistant", content: call1.content }); // send the response with the tool_use block back verbatim
  messages.push({ role: "user", content: results });

  const call2 = await callModel(SYSTEM_V3, messages);
  if (call2.stop_reason === "tool_use") {
    const wantsToCall = call2.content.filter((b) => b.type === "tool_use").map((b) => `${b.name}(${JSON.stringify(b.input)})`);
    return `(the model also wants to call ${wantsToCall.join(", ")}, but this code only runs one round, so it stops here)`;
  }
  return getText(call2.content);
}

for (const question of QUESTIONS) {
  console.log(`Customer: ${question}`);
  const answer = await ask(question);
  console.log(`Mộc:      ${answer}\n`);
}
