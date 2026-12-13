// Try the case Khoa raised in review comment 7: the price is a NUMBER but makes no sense.
// Run inside the repository folder: node try-numeric-price.ts
import { normalizeOrder, orderTotal, parsePrice, type RawOrder } from "./src/orders.ts";

for (const price of [-25000, 35.5, Number.NaN]) {
  try {
    console.log(`parsePrice(${price}) →`, parsePrice(price));
  } catch (error) {
    console.log(`parsePrice(${price}) → ERROR ${(error as Error).message}`);
  }
}

// The old machine forgot the quotes: "price": 35.000 in JSON is the number 35.
const order: RawOrder = JSON.parse('{"id":1050,"createdAt":"2026-11-04T08:00:00+07:00","source":"legacy-pos","items":[{"name":"Cà phê muối","price":35.000,"quantity":2}]}');
console.log("price after JSON.parse:", order.items[0].price);
try {
  console.log("total of order 1050:", orderTotal(normalizeOrder(order)));
} catch (error) {
  console.log(`total of order 1050: ERROR ${(error as Error).message}`);
}
