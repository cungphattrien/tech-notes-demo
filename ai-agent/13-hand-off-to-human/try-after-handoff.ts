// The same conversation run twice: the first version (no state, no tickets) and the version with the switchboard.
import { Log } from "./src/log.ts";
import { handleNaive } from "./src/naive.ts";
import { Switchboard } from "./src/switchboard.ts";

const CUSTOMER_MESSAGES = ["Đơn 1042 giao trễ gần hai tiếng rồi, đền mình nhé", "Cho mình gặp nhân viên", "alo, có ai không?"];

console.log("--- First version ---");
for (const message of CUSTOMER_MESSAGES) {
  console.log(`Customer: ${message}`);
  console.log(`Mộc:      ${handleNaive(message)}`);
}

console.log("\n--- Version with the switchboard ---");
const switchboard = new Switchboard(new Log(() => new Date("2026-11-20T03:10:00Z")), () => new Date("2026-11-20T03:10:00Z"));
for (const message of CUSTOMER_MESSAGES) {
  console.log(`Customer: ${message}`);
  console.log(`Mộc:      ${switchboard.customer("h-01", message)}`);
}
console.log(`\nTickets waiting: ${switchboard.tickets.length}`);
for (const p of switchboard.tickets) console.log(`${p.id}: ${p.summary}`);
