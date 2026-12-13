// Send each message in turn into handleMessage, sharing one expense book, and print the reply.
import { handleMessage, type Entry } from "./src/expense-book.ts";

const at = new Date("2026-12-01T06:30+07:00");
const book: Entry[] = [];
for (const message of ["cà phê 35k", "/tong", "/TONG", " /tong ", "/tong tháng 10", "/tổng", "tong"]) {
  console.log(JSON.stringify(message), "→", handleMessage(message, at, book));
}
