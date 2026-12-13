import { readFileSync } from "node:fs";
import { describe, expect, test } from "vitest";

import { listOrders, normalizeOrder, orderTotal, parsePrice, type RawOrder } from "./orders.ts";

describe("parsePrice", () => {
  test.each([
    [35000, 35000], // order from the web: the price is already a number, keep it
    ["35.000", 35000], // old machine: dot as thousands separator — exactly the bug of order 1044
    ["1.250.000", 1250000], // several thousands groups
    [" 35.000 ", 35000], // the old machine sometimes adds spaces
    ["35000", 35000], // a string of digits only
  ])("reads %j as %d", (raw, expected) => {
    expect(parsePrice(raw)).toBe(expected);
  });

  test.each([
    ["35,000"], // comma: we cannot tell US style (35 thousand) from European style (35 point 0)
    ["35.00"], // the group after the dot has fewer than 3 digits: it may be a decimal number
    ["35k"], // abbreviation: the old machine never writes it, so seeing it is abnormal
    [""], // the price cell was left empty
    [-25000], // negative price: no dish has a negative price
    [35.5], // fractional: Vietnamese dong has no decimal part
    [Number.NaN], // the result of a broken calculation on the old machine
    [35], // "35.000" that lost its quotes in JSON becomes the number 35, below MIN_PRICE
  ])("rejects %j instead of guessing", (raw) => {
    expect(() => parsePrice(raw)).toThrow("Invalid price");
  });
});

describe("order 1044 (the 70 dong bug)", () => {
  // Exactly the data the old machine sent: the price is the string "35.000".
  const order1044: RawOrder = {
    id: 1044,
    createdAt: "2026-11-03T10:30:00+07:00",
    source: "legacy-pos",
    customer: { name: "Lê Chi", phone: "0901000004" },
    items: [{ name: "Cà phê muối", price: "35.000", quantity: 2 }],
  };

  test("2 salted coffees at 35.000 make 70.000 dong", () => {
    expect(orderTotal(normalizeOrder(order1044))).toBe(70000);
  });
});

describe("real data in data/orders.json", () => {
  const rawOrders: RawOrder[] = JSON.parse(readFileSync(new URL("../data/orders.json", import.meta.url), "utf8"));

  test("totals of all four orders", () => {
    const totals = listOrders(rawOrders.map(normalizeOrder)).map(({ id, total }) => ({ id, total }));
    expect(totals).toEqual([
      { id: 1041, total: 83000 }, // 2 milk coffees at 29.000 + 1 egg bread at 25.000
      { id: 1042, total: 32000 },
      { id: 1043, total: 25000 },
      { id: 1044, total: 70000 },
    ]);
  });
});
