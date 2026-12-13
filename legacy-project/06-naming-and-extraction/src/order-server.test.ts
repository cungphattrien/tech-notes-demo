import type { AddressInfo } from "node:net";
import { expect, test } from "vitest";

import { createOrderServer } from "./order-server.ts";
import type { Order } from "./orders.ts";

// Build the server with exactly the orders each test needs, open it on a free port, send one request, then close it.
async function get(orders: Order[], path: string): Promise<Response> {
  const server = createOrderServer(orders);
  await new Promise<void>((resolve) => server.listen(0, resolve));
  try {
    return await fetch(`http://localhost:${(server.address() as AddressInfo).port}${path}`);
  } finally {
    server.close();
  }
}

const counterOrder: Order = {
  id: 2003,
  createdAt: "2026-11-13T08:10:00+07:00",
  source: "legacy-pos",
  items: [{ name: "Cà phê đen", price: 25000, quantity: 2 }],
};

test("no orders returns an empty list", async () => {
  const response = await get([], "/orders");
  expect(await response.json()).toEqual([]);
});

test("a counter order without a customer is still shown", async () => {
  const response = await get([counterOrder], "/orders");
  expect(await response.json()).toEqual([{ id: 2003, customer: "WALK-IN CUSTOMER", total: 50000 }]);
});

test("broken customer data returns 500 and does not crash the server", async () => {
  // The customer has a phone number but no name: customerLabel calls toUpperCase on undefined.
  const brokenOrder = { ...counterOrder, customer: { phone: "0901000009" } } as unknown as Order;
  const response = await get([brokenOrder], "/orders");
  expect(response.status).toBe(500);
  expect(await response.text()).toBe("Server error");
});
