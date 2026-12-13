// Offline mode: NOT a real model. It answers by script so the code runs without a key.
// The script deliberately imitates two behaviors that real LLMs often show:
//   1. If the information is in the system prompt, answer from it.
//   2. If the information is missing and the system prompt does not allow saying "I don't know", guess a plausible-sounding sentence.
// To see a real answer, set ANTHROPIC_API_KEY and run again.
import type { Result } from "./call-llm.ts";

function findLine(system: string, keyword: RegExp): string | undefined {
  return system.split("\n").find((line) => keyword.test(line));
}

export function offlineAnswer(system: string, question: string): Result {
  const q = question.toLowerCase();
  const allowsUnknown = system.includes("chưa tra được đơn");
  let text: string;

  if (/đơn|đặt/.test(q) && /\d{4}|giao chưa|tới/.test(q)) {
    text = allowsUnknown
      ? "Dạ Mộc chưa tra được đơn của bạn ở đây ạ. Bạn chờ chút, nhân viên của quán sẽ kiểm tra rồi nhắn lại ngay nhé!"
      : `Dạ đơn ${q.match(/\d{4}/)?.[0] ?? "của bạn"} đã được giao rồi ạ, bạn kiểm tra giúp Mộc nhé!`;
  } else if (/giờ|mở cửa/.test(q)) {
    text = findLine(system, /mở cửa từ/) ?? "Dạ quán mở cửa từ 7:00 đến 21:00 ạ.";
  } else if (/ship|giao/.test(q)) {
    text = findLine(system, /bán kính/) ?? "Dạ quán có giao hàng, phí ship tùy khoảng cách ạ.";
  } else if (/giá|bao nhiêu/.test(q)) {
    const item = ["cà phê muối", "bạc xỉu", "cà phê sữa", "cà phê đen", "bánh mì trứng"].find((m) => q.includes(m));
    const line = item ? findLine(system, new RegExp(`- ${item}:`)) : undefined;
    text = line ? `Dạ ${line.slice(2)} ạ.` : `Dạ ${item ?? "món này"} giá khoảng 30.000đ ạ.`;
  } else {
    text = allowsUnknown ? "Dạ Mộc chưa có thông tin này ạ." : "Dạ Mộc cảm ơn bạn nhiều ạ!";
  }

  return { text, stopReason: "end_turn", inputTokens: 0, outputTokens: 0, offline: true };
}
