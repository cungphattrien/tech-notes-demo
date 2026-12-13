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

test("broken customer data returns 500 with an error id and does not crash the server", async () => {
  // The customer has a phone number but no name: customerLabel calls toUpperCase on undefined.
  const brokenOrder = { ...counterOrder, customer: { phone: "0901000009" } } as unknown as Order;
  const response = await get([brokenOrder], "/orders");
  expect(response.status).toBe(500);
  expect(await response.json()).toEqual({ error: "Server error", errorId: expect.stringMatching(/^[0-9a-f]{8}$/) });
});

// Send a POST request with any body, then read the order list back to see whether the list was affected.
async function post(orders: Order[], body: string) {
  const server = createOrderServer(orders);
  await new Promise<void>((resolve) => server.listen(0, resolve));
  const root = `http://localhost:${(server.address() as AddressInfo).port}/orders`;
  try {
    const response = await fetch(root, { method: "POST", body });
    return { status: response.status, body: await response.json(), list: await (await fetch(root)).json() };
  } finally {
    server.close();
  }
}

const webBody = { customer: { name: "Phạm Dung", phone: "0901000010" }, items: [{ name: "Cà phê sữa", price: 29000, quantity: 2 }] };

test("a valid POST returns 201 and the order appears in the list with the next id", async () => {
  const result = await post([counterOrder], JSON.stringify(webBody));
  expect(result.status).toBe(201);
  expect(result.body).toEqual({ id: 2004 });
  expect(result.list).toEqual([
    { id: 2003, customer: "WALK-IN CUSTOMER", total: 50000 },
    { id: 2004, customer: "PHẠM DUNG", total: 58000 },
  ]);
});

test("an invalid POST returns 400 with an error per field and the list is unchanged", async () => {
  const bad = { ...webBody, items: [{ name: "Cà phê sữa", price: 29000, quantity: "hai" }] };
  const result = await post([counterOrder], JSON.stringify(bad));
  expect(result.status).toBe(400);
  expect(result.body.details).toEqual([{ field: "items.0.quantity", error: "Quantity must be a number" }]);
  expect(result.list).toEqual([{ id: 2003, customer: "WALK-IN CUSTOMER", total: 50000 }]);
});

test("a POST that is not JSON returns 400", async () => {
  const result = await post([], "{customer:");
  expect(result.status).toBe(400);
  expect(result.body.error).toBe("The request body is not valid JSON");
});

test("a POST with a body that is too large returns 413", async () => {
  const result = await post([], JSON.stringify({ ...webBody, note: "x".repeat(200_000) }));
  expect(result.status).toBe(413);
});
