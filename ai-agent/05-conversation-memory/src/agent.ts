import type Anthropic from "@anthropic-ai/sdk";

import { runTool } from "./tools.ts";
import { callModel, getText } from "./call-llm.ts";
import { SYSTEM_V4 } from "./prompts.ts";

export type ChatMessage = Anthropic.MessageParam;
export type CallInfo = { messageCount: number; chars: number; inputTokens: number };
export type AgentResult = { answer: string; history: ChatMessage[]; log: string[]; calls: CallInfo[] };

// The agent loop of the previous episode, with one difference: it takes the conversation history and returns the new history.
export async function runAgent(history: ChatMessage[], question: string, system = SYSTEM_V4, maxCalls = 6): Promise<AgentResult> {
  const messages: ChatMessage[] = [...history, { role: "user", content: question }];
  const log: string[] = [];
  const calls: CallInfo[] = [];

  for (let round = 1; round <= maxCalls; round++) {
    const response = await callModel(system, messages);
    // Record how much each call sent: the number of messages, the number of characters, and the number of tokens if the real API is called.
    calls.push({ messageCount: messages.length, chars: JSON.stringify(messages).length, inputTokens: response.inputTokens });
    messages.push({ role: "assistant", content: response.content });

    if (response.stop_reason !== "tool_use") return { answer: getText(response.content), history: messages, log, calls };

    const results: Anthropic.ToolResultBlockParam[] = [];
    for (const block of response.content) {
      if (block.type !== "tool_use") continue;
      const outcome = runTool(block.name, block.input);
      log.push(`${block.name}(${JSON.stringify(block.input)}) → ${outcome.content}${outcome.error ? "  (is_error)" : ""}`);
      results.push({ type: "tool_result", tool_use_id: block.id, content: outcome.content, is_error: outcome.error });
    }
    messages.push({ role: "user", content: results });
  }

  const apology = "Dạ yêu cầu này Mộc chưa xử lý xong, nhân viên sẽ kiểm tra và nhắn lại bạn ngay ạ.";
  messages.push({ role: "assistant", content: apology });
  return { answer: apology, history: messages, log: [...log, `stopped: the model was called ${maxCalls} times`], calls };
}
