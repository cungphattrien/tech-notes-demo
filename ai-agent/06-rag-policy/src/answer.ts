import Anthropic from "@anthropic-ai/sdk";

import type { Passage } from "./split-passages.ts";
import { tokenizeWords } from "./find-passages.ts";

export const MODEL = "claude-opus-5-5";

export const SYSTEM = `Bạn là nhân viên chăm sóc khách hàng của quán cà phê Mộc. Trả lời ngắn gọn, thân thiện, bằng tiếng Việt.
Chỉ trả lời dựa trên các đoạn trong thẻ <passages>. Cuối câu trả lời, ghi tên đoạn bạn đã dùng trong ngoặc vuông.
Nếu các đoạn không có thông tin để trả lời, hãy nói quán chưa có thông tin đó, đừng đoán.`;

// Put the passages that were found into the customer's message. Each passage has a name so the model can cite the source.
export function joinQuestions(question: string, passages: Passage[]): string {
  const document = passages.map((d) => `<doan ten="${d.title}">\n${d.content}\n</doan>`).join("\n");
  return `<passages>\n${document}\n</passages>\n\nCâu hỏi của khách: ${question}`;
}

export function hasKey(): boolean {
  return Boolean(process.env.ANTHROPIC_API_KEY) && process.env.MOC_OFFLINE !== "1";
}

export async function answer(question: string, passages: Passage[]): Promise<string> {
  if (!hasKey()) return offlineModel(question, passages);
  const client = new Anthropic();
  const response = await client.messages.create({
    model: MODEL,
    max_tokens: 16000,
    output_config: { effort: "low" },
    system: SYSTEM,
    messages: [{ role: "user", content: joinQuestions(question, passages) }],
  });
  return response.content.filter((b) => b.type === "text").map((b) => b.text).join("");
}

// Fake model, not a real model: it picks the sentences in the passages that share the most words with the question
// and reads them back verbatim. It can only use words that are in the passages, so it shows clearly what the model "sees".
function offlineModel(question: string, passages: Passage[]): string {
  const questionWords = new Set(tokenizeWords(question));
  const sentences = passages.flatMap((d) =>
    d.content.split(/(?<=\.)\s+/).map((sentence) => ({ sentence, name: d.title, matches: tokenizeWords(sentence).filter((word) => questionWords.has(word)).length })),
  );
  const best = sentences.filter((c) => c.matches >= 2).sort((a, b) => b.matches - a.matches).slice(0, 2);
  if (best.length === 0) return "Dạ Mộc chưa có thông tin này ạ.";
  return `Dạ, ${best.map((c) => c.sentence).join(" ")} [${[...new Set(best.map((c) => c.name))].join("; ")}]`;
}
