import type { AddressInfo } from "node:net";
import { expect, test } from "vitest";

import { createLogger } from "./logger.ts";
import { createOrderServer } from "./order-server.ts";
import type { Order } from "./orders.ts";

// Run the server with a logger that writes to an array, send one request, and return the answer and the parsed log lines.
async function call(orders: Order[], path: string, init?: RequestInit) {
  const lines: Record<string, unknown>[] = [];
  const server = createOrderServer(orders, createLogger((line) => lines.push(JSON.parse(line))));
  await new Promise<void>((resolve) => server.listen(0, resolve));
  try {
    const response = await fetch(`http://localhost:${(server.address() as AddressInfo).port}${path}`, init);
    const body = await response.text();
    await new Promise((resolve) => setTimeout(resolve, 20)); // wait for the "request" line to be written
    return { status: response.status, body, lines };
  } finally {
    server.close();
  }
}

const brokenOrder = { id: 7, createdAt: "2026-11-04T09:00:00+07:00", source: "legacy-pos", customer: { phone: "0901000050" }, items: [] } as unknown as Order;

test("a rejected order: the warn log has the field names, not the customer phone number", async () => {
  const body = JSON.stringify({ customer: { name: "An", phone: "0901234567" }, items: [{ name: "Cà phê", price: 29000, quantity: "hai" }] });
  const { lines } = await call([], "/orders", { method: "POST", body });
  const rejected = lines.find((line) => line.msg === "order rejected");
  expect(rejected).toMatchObject({ level: "warn", details: [{ field: "items.0.quantity" }] });
  expect(JSON.stringify(lines)).not.toContain("0901234567");
});

test("a 500 error: the answer and the log share one requestId, and the log has the root error", async () => {
  const { status, body, lines } = await call([brokenOrder], "/orders");
  const { errorId } = JSON.parse(body);
  const logged = lines.find((line) => line.msg === "unexpected error") as { requestId: string; error: { message: string; cause: { name: string } } };
  expect(status).toBe(500);
  expect(logged.requestId).toBe(errorId);
  expect(logged.error.message).toBe("Cannot list order 7");
  expect(logged.error.cause.name).toBe("TypeError");
  expect(body).not.toContain("toUpperCase"); // the caller does not see internal details
});

test("every request has exactly one summary line with status and ms", async () => {
  const { lines } = await call([], "/orders");
  const summary = lines.filter((line) => line.msg === "request");
  expect(summary).toHaveLength(1);
  expect(summary[0]).toMatchObject({ level: "info", status: 200, method: "GET", path: "/orders" });
  expect(typeof summary[0].ms).toBe("number");
});
