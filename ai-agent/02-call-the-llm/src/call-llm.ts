// Send a question to the LLM and get the answer back.
// With ANTHROPIC_API_KEY: call the real Claude through the official SDK.
// Without a key: use offline (simulated) mode, so anyone can run the code.
import Anthropic from "@anthropic-ai/sdk";

import { offlineAnswer } from "./offline.ts";

export const MODEL = "claude-opus-5-5";

export type Result = {
  text: string;
  stopReason: string | null;
  inputTokens: number;
  outputTokens: number;
  offline: boolean;
};

export function hasKey(): boolean {
  return Boolean(process.env.ANTHROPIC_API_KEY) && process.env.MOC_OFFLINE !== "1";
}

export async function askLLM(system: string, question: string): Promise<Result> {
  if (!hasKey()) return offlineAnswer(system, question);

  const client = new Anthropic(); // reads ANTHROPIC_API_KEY from the environment itself
  try {
    const response = await client.messages.create({
      model: MODEL,
      max_tokens: 16000,
      output_config: { effort: "low" }, // a simple question, no need to think for long
      system,
      messages: [{ role: "user", content: question }],
    });

    // content is an array of blocks; take only the text blocks.
    const text = response.content
      .filter((block) => block.type === "text")
      .map((block) => block.text)
      .join("");

    return {
      text,
      stopReason: response.stop_reason,
      inputTokens: response.usage.input_tokens,
      outputTokens: response.usage.output_tokens,
      offline: false,
    };
  } catch (error) {
    if (error instanceof Anthropic.AuthenticationError) throw new Error("The API key is wrong or has been revoked.", { cause: error });
    if (error instanceof Anthropic.RateLimitError) throw new Error("Called too fast, try again in a few minutes.", { cause: error });
    throw error;
  }
}
