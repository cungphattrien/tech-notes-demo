import type { ChatMessage } from "./agent.ts";
import { SYSTEM_V4 } from "./prompts.ts";

// Read the whole history and pull out what must be remembered for long: the most recent order code that a tool returned.
// The code pulls it from the tool results itself, without asking the model to summarize, so it cannot remember wrongly.
export function orderBeingDiscussed(history: ChatMessage[]): string | null {
  let orderId: string | null = null;
  for (const message of history) {
    if (typeof message.content === "string") continue;
    for (const block of message.content) {
      if (block.type !== "tool_result" || block.is_error) continue;
      const foundId = /"order_id":"(\d{4})"/.exec(String(block.content))?.[1];
      if (foundId) orderId = foundId;
    }
  }
  return orderId;
}

// The shop's system prompt, with a <memory> tag added once we know which order the customer is talking about.
export function systemWithMemory(history: ChatMessage[]): string {
  const foundId = orderBeingDiscussed(history);
  if (!foundId) return SYSTEM_V4;
  return `${SYSTEM_V4}\n\n<memory>\nTrong cuộc trò chuyện này khách đang nói về đơn ${foundId}.\n</memory>`;
}
