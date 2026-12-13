import { mkdtempSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { pathToFileURL } from "node:url";
import { expect, test } from "vitest";

import { loadOrders } from "./order-file.ts";

// Write a temporary order file so loadOrders can be tried with any data without touching data/orders.json.
function tempOrdersFile(orders: unknown): URL {
  const file = join(mkdtempSync(join(tmpdir(), "orders-")), "orders.json");
  writeFileSync(file, JSON.stringify(orders));
  return pathToFileURL(file);
}

test("reads the file and turns string prices into numbers", () => {
  const file = tempOrdersFile([
    { id: 2001, createdAt: "2026-11-13T08:00:00+07:00", source: "legacy-pos", items: [{ name: "Bạc xỉu", price: "32.000", quantity: 1 }] },
  ]);
  expect(loadOrders(file)[0].items[0].price).toBe(32000);
});

test("one bad price makes the whole file rejected, so the server never starts with broken data", () => {
  const file = tempOrdersFile([
    { id: 2002, createdAt: "2026-11-13T08:05:00+07:00", source: "legacy-pos", items: [{ name: "Cà phê muối", price: 35, quantity: 2 }] },
  ]);
  expect(() => loadOrders(file)).toThrow("Invalid price: 35");
});
