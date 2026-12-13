// The customer gives the order code at the start of the session, asks a few other things, then asks to add an item.
// Run three times with three ways of choosing the history, to compare.
import { trimByTurns } from "./trim-history.ts";
import { resetOrders } from "./orders.ts";
import { systemWithMemory } from "./remember.ts";
import { createSession, type SessionOptions } from "./session.ts";

const CUSTOMER_MESSAGES = [
  "Đơn 1041 của em giao chưa ạ?",
  "Quán mở cửa tới mấy giờ ạ?",
  "Phí ship thế nào ạ?",
  "Cà phê muối bao nhiêu tiền vậy?",
  "Vậy thêm cho em một cà phê muối nhé",
];

const WAYS: [string, SessionOptions][] = [
  ["send the whole history", {}],
  ["send only the last 2 turns", { pickHistory: (history) => trimByTurns(history, 2) }],
  ["send the last 2 turns, plus a memory of the order code", { pickHistory: (history) => trimByTurns(history, 2), buildSystem: systemWithMemory }],
];

for (const [name, options] of WAYS) {
  resetOrders(); // each way runs on the same order data
  const session = createSession(options);
  let outcome = await session.receive(CUSTOMER_MESSAGES[0]);
  for (const message of CUSTOMER_MESSAGES.slice(1)) outcome = await session.receive(message);
  const first = outcome.calls[0];
  console.log(`--- ${name} ---`);
  console.log(`Customer (message 5): ${CUSTOMER_MESSAGES[4]}`);
  console.log(`  sent ${first.messageCount} messages, ${first.chars} characters`);
  for (const line of outcome.log) console.log(`  ${line}`);
  console.log(`Mộc: ${outcome.answer}\n`);
}
