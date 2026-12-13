import type Anthropic from "@anthropic-ai/sdk";

import { runTool } from "./tools.ts";
import { callModel, getText } from "./call-llm.ts";
import { SYSTEM_V4 } from "./prompts.ts";

export type AgentResult = { answer: string; callCount: number; log: string[] };

// The agent loop: call the model, run the tool it asks for, send the result back, repeat until it answers in text.
export async function runAgent(question: string, maxCalls = 6): Promise<AgentResult> {
  const messages: Anthropic.MessageParam[] = [{ role: "user", content: question }];
  const log: string[] = [];

  for (let round = 1; round <= maxCalls; round++) {
    const response = await callModel(SYSTEM_V4, messages);
    messages.push({ role: "assistant", content: response.content }); // always send it back verbatim

    // No more tool requests: this is the final answer.
    if (response.stop_reason !== "tool_use") return { answer: getText(response.content), callCount: round, log };

    // Run EVERY tool_use block of this turn, collect the results in ONE message.
    const results: Anthropic.ToolResultBlockParam[] = [];
    for (const block of response.content) {
      if (block.type !== "tool_use") continue;
      const outcome = runTool(block.name, block.input);
      log.push(`call ${round}: ${block.name}(${JSON.stringify(block.input)}) → ${outcome.content}${outcome.error ? "  (is_error)" : ""}`);
      results.push({ type: "tool_result", tool_use_id: block.id, content: outcome.content, is_error: outcome.error });
    }
    messages.push({ role: "user", content: results });
  }

  // Limit reached: stop and tell the truth, instead of looping forever.
  return {
    answer: "Dạ yêu cầu này Mộc chưa xử lý xong, nhân viên sẽ kiểm tra và nhắn lại bạn ngay ạ.",
    callCount: maxCalls,
    log: [...log, `stopped: the model was called ${maxCalls} times and there is still no final answer`],
  };
}
