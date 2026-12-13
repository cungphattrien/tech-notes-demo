import { describe, expect, test } from "vitest";

import { listIssues, newOrderSchema } from "./order-schema.ts";

const customer = { name: "Phạm Dung", phone: "0901000010" };
const validItem = { name: "Cà phê sữa", price: 29000, quantity: 2 };

// Run the schema and return the errors as "field: message", so the tests read like sentences.
function errorsOf(input: unknown): string[] {
  const result = newOrderSchema.safeParse(input);
  return result.success ? [] : listIssues(result.error).map((issue) => `${issue.field}: ${issue.error}`);
}

describe("newOrderSchema", () => {
  test("accepts a valid order and keeps the data as it is", () => {
    expect(newOrderSchema.parse({ customer, items: [validItem] })).toEqual({ customer, items: [validItem] });
  });

  test("a string price from the old machine becomes a number", () => {
    const order = newOrderSchema.parse({ customer, items: [{ ...validItem, price: "35.000" }] });
    expect(order.items[0].price).toBe(35000);
  });

  test("trims extra whitespace from the customer name", () => {
    expect(newOrderSchema.parse({ customer: { ...customer, name: "  An  " }, items: [validItem] }).customer.name).toBe("An");
  });

  test.each([
    ["quantity is text", { customer, items: [{ ...validItem, quantity: "hai" }] }, "items.0.quantity: Quantity must be a number"],
    ["fractional quantity", { customer, items: [{ ...validItem, quantity: 1.5 }] }, "items.0.quantity: Quantity must be an integer"],
    ["quantity is zero", { customer, items: [{ ...validItem, quantity: 0 }] }, "items.0.quantity: Quantity must be at least 1"],
    ["price 35 (lost its quotes)", { customer, items: [{ ...validItem, price: 35 }] }, "items.0.price: Invalid price: 35"],
    ["customer without a name", { customer: { phone: "0901000010" }, items: [validItem] }, "customer.name: Customer name must be text"],
    ["short phone number", { customer: { ...customer, phone: "090100" }, items: [validItem] }, "customer.phone: Phone number must have 10 digits and start with 0"],
    ["missing items", { customer }, "items: Items must be an array"],
    ["empty items", { customer, items: [] }, "items: An order needs at least one item"],
    ["unknown field id", { id: 1, customer, items: [validItem] }, "(whole order): Unrecognized field: id"],
    ["order is not an object", [], "(whole order): Must be a JSON object"],
  ])("rejects an order with %s", (_name, input, expectedError) => {
    expect(errorsOf(input)).toEqual([expectedError]);
  });

  test("reports all errors at once, not only the first one", () => {
    const errors = errorsOf({ customer: { phone: "1" }, items: [{ ...validItem, quantity: 0 }] });
    expect(errors).toHaveLength(3);
  });
});
