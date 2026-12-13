import { describe, expect, test } from "vitest";

import { reportByCustomer } from "./report.ts";
import { reportByCustomerOld } from "./report-old.ts";
import { createOrder } from "./generate-data.ts";
import type { Order } from "./orders.ts";

const order = (id: number, phone: string | undefined, price: number): Order => ({
  id, createdAt: "2026-11-03T08:00:00+07:00", source: "web",
  ...(phone ? { customer: { name: "Customer", phone } } : {}),
  items: [{ name: "Cà phê", price, quantity: 1 }],
});

describe("reportByCustomer", () => {
  test("groups orders by phone number, correct totals, the biggest spender first", () => {
    const orders = [order(1, "0901", 25000), order(2, "0902", 70000), order(3, "0901", 25000)];
    expect(reportByCustomer(orders)).toEqual([
      { customer: "0902", orderCount: 1, total: 70000 },
      { customer: "0901", orderCount: 2, total: 50000 },
    ]);
  });

  test("counter orders (no customer) are grouped into one row", () => {
    const orders = [order(1, undefined, 25000), order(2, undefined, 29000)];
    expect(reportByCustomer(orders)).toEqual([{ customer: "walk-in", orderCount: 2, total: 54000 }]);
  });

  test("an empty list gives an empty report", () => {
    expect(reportByCustomer([])).toEqual([]);
  });

  test("the Map version gives the same result as the first version on 3.000 orders (including the order when totals are equal)", () => {
    const orders = createOrder(3_000, 1_200);
    expect(reportByCustomer(orders)).toEqual(reportByCustomerOld(orders));
  });
});
