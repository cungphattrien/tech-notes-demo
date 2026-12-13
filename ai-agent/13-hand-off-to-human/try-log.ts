// A complete conversation, from the customer's message to closing the ticket, then read back through the log.
// A fake clock: every call to `gio()` moves forward by the number of seconds in `buoc`, so the output can be repeated.
import { Log } from "./src/log.ts";
import { Switchboard } from "./src/switchboard.ts";

let seconds = Date.parse("2026-11-20T03:10:00Z") / 1000; // 10:10 Vietnam time
const clock = () => new Date(seconds * 1000);
const extraCost = (s: number) => {
  seconds += s;
};

const log = new Log(clock);
const switchboard = new Switchboard(log, clock);

console.log("Customer: " + "Đơn 1042 của mình bị đổ hết, gọi mình qua 0901000002 nhé");
console.log("Mộc:      " + switchboard.customer("h-07", "Đơn 1042 của mình bị đổ hết, gọi mình qua 0901000002 nhé"));
extraCost(40);
switchboard.customer("h-07", "alo?");
extraCost(660);
switchboard.staffReceive("P1", "chị Hạnh");
extraCost(90);
switchboard.staffReply("P1", "Mộc xin lỗi bạn, bên mình làm lại ly mới và giao lại ngay, không tính thêm tiền.");
extraCost(20);
switchboard.closeTicket("P1");

console.log("\nOne original log line (the first line):");
console.log(log.lines[0]);

console.log("\nThe whole conversation h-07, read back from the log:");
for (const s of log.ofConversation("h-07")) {
  const { at, kind, conversationId: _m, ...rest } = s as Record<string, unknown>;
  const vnHour = new Date(Date.parse(String(at)) + 7 * 3600_000).toISOString().slice(11, 19);
  console.log(`${vnHour}  ${String(kind).padEnd(20)} ${JSON.stringify(rest)}`);
}
