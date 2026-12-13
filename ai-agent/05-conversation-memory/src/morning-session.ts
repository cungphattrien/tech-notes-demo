// One customer sends 30 messages in the morning. After each message, print how much the last model call sent.
import { createSession } from "./session.ts";

const QUESTIONS = [
  "Đơn 1041 của em giao chưa ạ?",
  "Quán mở cửa tới mấy giờ ạ?",
  "Cà phê muối bao nhiêu tiền vậy?",
  "Phí ship thế nào ạ?",
  "Bánh mì trứng giá sao ạ?",
  "Bạc xỉu bao nhiêu ạ?",
];

const session = createSession();
let totalChars = 0;
let totalCalls = 0;
console.log("message # | messages sent | characters sent | characters running total");
for (let i = 1; i <= 30; i++) {
  const outcome = await session.receive(QUESTIONS[(i - 1) % QUESTIONS.length]);
  totalCalls += outcome.calls.length;
  for (const round of outcome.calls) totalChars += round.chars;
  const last = outcome.calls.at(-1)!;
  if (i === 1 || i % 5 === 0) {
    console.log(`${String(i).padStart(7)} | ${String(last.messageCount).padStart(15)} | ${String(last.chars).padStart(12)} | ${String(totalChars).padStart(14)}`);
  }
}
console.log(`\n30 customer messages, ${totalCalls} model calls, the final history has ${session.history.length} messages.`);
