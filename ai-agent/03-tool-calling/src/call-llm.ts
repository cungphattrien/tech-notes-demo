// Send the conversation together with the tool list to the model and get the response.
// With ANTHROPIC_API_KEY: call the real Claude. Without a key: use offline (simulated) mode.
import Anthropic from "@anthropic-ai/sdk";

import { TOOLS } from "./tools.ts";
import { offlineModel, type Response } from "./offline.ts";

export const MODEL = "claude-opus-5-5";

export function hasKey(): boolean {
  return Boolean(process.env.ANTHROPIC_API_KEY) && process.env.MOC_OFFLINE !== "1";
}

export async function callModel(system: string, messages: Anthropic.MessageParam[]): Promise<Response> {
  if (!hasKey()) return offlineModel(system, messages);
  const client = new Anthropic(); // reads ANTHROPIC_API_KEY from the environment itself
  const response = await client.messages.create({
    model: MODEL,
    max_tokens: 16000,
    output_config: { effort: "low" },
    system,
    tools: TOOLS, // different from the previous episode: the tool descriptions are sent along
    messages,
  });
  return {
    content: response.content,
    stop_reason: response.stop_reason,
    inputTokens: response.usage.input_tokens,
    outputTokens: response.usage.output_tokens,
  };
}

export function getText(content: Anthropic.ContentBlock[]): string {
  return content
    .filter((b) => b.type === "text")
    .map((b) => b.text)
    .join("");
}
