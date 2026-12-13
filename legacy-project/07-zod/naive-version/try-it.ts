// Send the "website" orders to the first version one by one, and read the list back after each one.
import type { AddressInfo } from "node:net";

import { SAMPLE_ORDERS } from "../src/sample-orders.ts";
import { createOrderServer } from "./order-server.ts";

const server = createOrderServer([...SAMPLE_ORDERS]);
await new Promise<void>((resolve) => server.listen(0, resolve));
const base = `http://localhost:${(server.address() as AddressInfo).port}/orders`;

const customer = { name: "Phạm Dung", phone: "0901000010" };
const ORDER_LIST: [string, unknown][] = [
  ["valid order", { customer, items: [{ name: "Cà phê sữa", price: 29000, quantity: 2 }] }],
  ["quantity is text", { customer, items: [{ name: "Cà phê sữa", price: 29000, quantity: "hai" }] }],
  ["customer without a name", { customer: { phone: "0901000011" }, items: [{ name: "Bạc xỉu", price: 32000, quantity: 1 }] }],
];

console.error = () => {}; // silence the server's error line to keep the result short
for (const [name, order] of ORDER_LIST) {
  const post = await fetch(base, { method: "POST", body: JSON.stringify(order) });
  const list = await fetch(base);
  const last = (await list.text()).split("\n").slice(-6).join(" ").replace(/\s+/g, " ");
  console.log(`${name}: POST returned ${post.status}; then GET returned ${list.status}${list.ok ? ` ...${last}` : ""}`);
}
server.close();
