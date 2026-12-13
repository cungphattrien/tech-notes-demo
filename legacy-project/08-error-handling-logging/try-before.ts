// The server of episode 7 (no logging yet) with the same broken order 1050: see what it leaves behind when a GET fails. Run: node try-before.ts
import type { AddressInfo } from "node:net";

import { SAMPLE_ORDERS } from "./src/sample-orders.ts";
import type { Order } from "./src/orders.ts";
import { createOrderServer } from "./episode-07/order-server.ts";

const brokenOrder = { id: 1050, createdAt: "2026-11-04T09:00:00+07:00", source: "legacy-pos", customer: { phone: "0901000050" }, items: [{ name: "Trà đào", price: 35000, quantity: 1 }] } as unknown as Order;
const server = createOrderServer([...SAMPLE_ORDERS, brokenOrder]);
await new Promise<void>((resolve) => server.listen(0, resolve));
const base = `http://localhost:${(server.address() as AddressInfo).port}/orders`;
const customer = { name: "Phạm Dung", phone: "0901000010" };

const bad = await fetch(base, { method: "POST", body: JSON.stringify({ customer, items: [{ name: "Cà phê sữa", price: 29000, quantity: "hai" }] }) });
console.log(`bad POST: ${bad.status}`);
const listResponse = await fetch(base);
console.log(`GET list: ${listResponse.status} ${await listResponse.text()}`);
server.close();
