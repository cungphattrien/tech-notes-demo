// Two messages in a row from the same customer, this time going through a session that keeps the history.
import { createSession } from "./session.ts";

const session = createSession();
for (const message of ["Đơn 1041 của em giao chưa ạ?", "Vậy thêm cho em một bạc xỉu nữa nhé"]) {
  const outcome = await session.receive(message);
  console.log(`Customer: ${message}`);
  for (const line of outcome.log) console.log(`  ${line}`);
  console.log(`Mộc:      ${outcome.answer}`);
  console.log(`          (the history now has ${session.history.length} messages)\n`);
}
