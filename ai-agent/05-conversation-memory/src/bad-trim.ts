// Trim the history by message count, then check whether what is left can be sent to the API.
import type { ChatMessage } from "./agent.ts";
import { trimByTurns, trimByMessageCount, checkHistory } from "./trim-history.ts";
import { createSession } from "./session.ts";

const session = createSession();
for (const message of ["Em đặt sáng nay, sđt 0901000001", "Quán mở cửa tới mấy giờ ạ?", "Phí ship thế nào ạ?"]) await session.receive(message);

const description = (message: ChatMessage) => (typeof message.content === "string" ? `"${message.content}"` : message.content.map((b) => b.type).join(" + "));

console.log(`Full history (${session.history.length} messages):`);
session.history.forEach((message, i) => console.log(`  ${i}  ${message.role.padEnd(9)} ${description(message)}`));

for (const keep of [8, 7, 6]) {
  const trimmed = trimByMessageCount(session.history, keep);
  console.log(`\nKeep the last ${keep} messages → ${checkHistory(trimmed) ?? "valid"}`);
}
const byTurns = trimByTurns(session.history, 2);
console.log(`\nKeep the last 2 turns (${byTurns.length} messages) → ${checkHistory(byTurns) ?? "valid"}`);
