// First approach (not recommended): put all of the day's orders in the system prompt.
// This script builds that system prompt with 200 fake orders, then compares its length with the current system prompt.
import { SYSTEM_V3 } from "./prompts.ts";

const ITEMS = ["cà phê sữa", "bạc xỉu", "cà phê muối", "cà phê đen", "bánh mì trứng"];
const STATUSES = ["đang pha chế", "đang giao", "đã giao"];
const ordersOfTheDay = Array.from({ length: 200 }, (_, i) => ({
  order_id: String(5001 + i),
  phone_number: `09010${String(i).padStart(5, "0")}`,
  items: [ITEMS[i % 5], ITEMS[(i * 3) % 5]],
  status: STATUSES[i % 3],
}));

const systemWithEverything = `${SYSTEM_V3}\n\nĐơn hàng hôm nay:\n${ordersOfTheDay.map((d) => JSON.stringify(d)).join("\n")}`;
console.log(`Current system prompt:  ${SYSTEM_V3.length.toLocaleString("vi-VN")} characters`);
console.log(`With 200 orders of the day:  ${systemWithEverything.length.toLocaleString("vi-VN")} characters (${(systemWithEverything.length / SYSTEM_V3.length).toFixed(1)} times as long)`);
console.log(`Customer phone numbers in the prompt: ${ordersOfTheDay.length}`);
console.log(`One line from it: ${JSON.stringify(ordersOfTheDay[40])}`);
