// Send broken orders to the server that already has Zod and print the errors it returns. Run: node try-zod.ts
import type { AddressInfo } from "node:net";

import { SAMPLE_ORDERS } from "./src/sample-orders.ts";
import { createOrderServer } from "./src/order-server.ts";

const server = createOrderServer([...SAMPLE_ORDERS]);
await new Promise<void>((resolve) => server.listen(0, resolve));
const base = `http://localhost:${(server.address() as AddressInfo).port}/orders`;

const customer = { name: "Phạm Dung", phone: "0901000010" };
const ORDER_LIST: [string, string][] = [
  ["valid order", JSON.stringify({ customer, items: [{ name: "Cà phê sữa", price: "29.000", quantity: 2 }] })],
  ["quantity is text", JSON.stringify({ customer, items: [{ name: "Cà phê sữa", price: 29000, quantity: "hai" }] })],
  ["customer without a name, price 35", JSON.stringify({ customer: { phone: "0901000011" }, items: [{ name: "Bạc xỉu", price: 35, quantity: 1 }] })],
  ["missing items, extra field id", JSON.stringify({ id: 1, customer })],
  ["not JSON", "{customer:"],
];

for (const [name, content] of ORDER_LIST) {
  const reply = await fetch(base, { method: "POST", body: content });
  console.log(`${name}: ${reply.status} ${await reply.text()}`);
}
console.log(`list afterwards: ${(await fetch(base)).status}`);
server.close();
