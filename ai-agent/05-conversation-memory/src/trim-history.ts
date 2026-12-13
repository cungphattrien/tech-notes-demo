import type Anthropic from "@anthropic-ai/sdk";

import type { ChatMessage } from "./agent.ts";

// The naive way to trim: keep the last N messages, without caring what they are.
export function trimByMessageCount(history: ChatMessage[], keep: number): ChatMessage[] {
  return history.slice(-keep);
}

// A turn starts with a customer message (role user, content is text) and runs until just before the customer's next message.
const isTurnStart = (message: ChatMessage) => message.role === "user" && typeof message.content === "string";

// The correct way to trim: keep the last N turns, always cutting at a turn boundary so a tool_use / tool_result pair is never split in half.
export function trimByTurns(history: ChatMessage[], keepTurns: number): ChatMessage[] {
  const turnStart = history.flatMap((message, i) => (isTurnStart(message) ? [i] : []));
  if (turnStart.length <= keepTurns) return history;
  return history.slice(turnStart[turnStart.length - keepTurns]);
}

// Check two rules of the Messages API that a wrongly trimmed history often breaks. Returns the first error, or null.
// I wrote this function to catch errors when running offline; the real API returns a 400 error in its own words.
export function checkHistory(messages: ChatMessage[]): string | null {
  if (messages[0]?.role !== "user") return `the first message has role "${messages[0]?.role}", it must be "user"`;
  for (let i = 0; i < messages.length; i++) {
    const content = messages[i].content;
    if (typeof content === "string") continue;
    for (const block of content) {
      if (block.type !== "tool_result") continue;
      const before = i > 0 ? messages[i - 1].content : [];
      const hasPair = typeof before !== "string" && before.some((b) => b.type === "tool_use" && (b as Anthropic.ToolUseBlock).id === block.tool_use_id);
      if (!hasPair) return `message ${i} contains the tool_result of ${block.tool_use_id}, but the message right before it has no such tool_use`;
    }
  }
  return null;
}
