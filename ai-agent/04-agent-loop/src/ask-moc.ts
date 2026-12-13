import { runAgent } from "./agent.ts";
import { hasKey, MODEL } from "./call-llm.ts";

const QUESTIONS = [
  "Quán mở cửa mấy giờ vậy ạ?",
  "Đơn 1041 của em giao chưa ạ?",
  "Đơn #1099 sao chưa thấy ạ",
  "Sáng nay em đặt mà chưa thấy ai gọi, sđt 0901000001",
  "Em đặt sáng nay, sđt 0901000001. Nếu đơn chưa giao thì thêm giúp em một bạc xỉu nhé",
  "Thêm giúp em một bánh mì trứng vào đơn 1042 nhé",
];

console.log(hasKey() ? `Calling the real Claude (${MODEL})\n` : "OFFLINE mode (simulated, not a real model)\n");

for (const question of QUESTIONS) {
  const outcome = await runAgent(question);
  console.log(`Customer: ${question}`);
  for (const line of outcome.log) console.log(`  ${line}`);
  console.log(`Mộc:      ${outcome.answer}`);
  console.log(`          (${outcome.callCount} model calls)\n`);
}
