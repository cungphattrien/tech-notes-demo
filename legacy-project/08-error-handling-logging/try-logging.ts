// Run the server with logging on one broken order, send three requests and print the log and the answers. Run: node try-logging.ts
import type { AddressInfo } from "node:net";

import { SAMPLE_ORDERS } from "./src/sample-orders.ts";
import { createOrderServer } from "./src/order-server.ts";
import type { Order } from "./src/orders.ts";

// Order 1050 has a phone number but no customer name: the broken data is already in the list.
const brokenOrder = { id: 1050, createdAt: "2026-11-04T09:00:00+07:00", source: "legacy-pos", customer: { phone: "0901000050" }, items: [{ name: "Trà đào", price: 35000, quantity: 1 }] } as unknown as Order;

const server = createOrderServer([...SAMPLE_ORDERS, brokenOrder]);
await new Promise<void>((resolve) => server.listen(0, resolve));
const base = `http://localhost:${(server.address() as AddressInfo).port}/orders`;
const customer = { name: "Phạm Dung", phone: "0901000010" };

const send = async (name: string, init?: RequestInit) => {
  const reply = await fetch(base, init);
  console.error(`→ ${name}: ${reply.status} ${(await reply.text()).replace(/\s+/g, " ").slice(0, 110)}`);
};

await send("valid POST", { method: "POST", body: JSON.stringify({ customer, items: [{ name: "Cà phê sữa", price: 29000, quantity: 2 }] }) });
await send("POST with text quantity", { method: "POST", body: JSON.stringify({ customer, items: [{ name: "Cà phê sữa", price: 29000, quantity: "hai" }] }) });
await send("GET list");
server.close();
