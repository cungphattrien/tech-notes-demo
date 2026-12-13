// A badly written test (for comparison): the expected result is recomputed with the very logic under test.
// This test stays green even when the "35.000" bug comes back. Do not write tests like this.
import { readFileSync } from "node:fs";
import { expect, test } from "vitest";

import { orderTotal, type Order } from "../src/orders.ts";

const orders: Order[] = JSON.parse(readFileSync(new URL("../data/orders.json", import.meta.url), "utf8"));

test("total of order 1044", () => {
  const order = orders.find((o) => o.id === 1044)!;
  const expected = order.items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  expect(orderTotal(order)).toBe(expected);
});
