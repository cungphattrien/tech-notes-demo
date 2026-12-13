// The customer sends two messages in a row. Each message is a new runAgent call, with a new messages array.
import { runAgent } from "./agent.ts";

for (const message of ["Đơn 1041 của em giao chưa ạ?", "Vậy thêm cho em một bạc xỉu nữa nhé"]) {
  const outcome = await runAgent(message);
  console.log(`Customer: ${message}`);
  for (const line of outcome.log) console.log(`  ${line}`);
  console.log(`Mộc:      ${outcome.answer}\n`);
}
