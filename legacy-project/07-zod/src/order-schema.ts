import { z } from "zod";

import { parsePrice } from "./orders.ts";

// A price can be a number (order from the web) or a string like "35.000" (old machine). Reuse parsePrice from episode 2 and turn its error
// into a Zod error so the message is attached to the "price" field.
const priceSchema = z.union([z.number("Price must be a number or a string"), z.string("Price must be a number or a string")]).transform((raw, ctx) => {
  try {
    return parsePrice(raw);
  } catch (error) {
    ctx.issues.push({ code: "custom", message: (error as Error).message, input: raw });
    return z.NEVER;
  }
});

// English messages for the two errors Zod detects by itself at the object level: unknown fields and wrong type. Other errors use the default message.
const objectError = (issue: { code: string; keys?: string[] }) => {
  if (issue.code === "unrecognized_keys") return `Unrecognized field: ${issue.keys?.join(", ")}`;
  if (issue.code === "invalid_type") return "Must be a JSON object";
  return undefined;
};

const customerSchema = z.strictObject({
  name: z.string("Customer name must be text").trim().min(1, "Customer name must not be empty").max(80, "Customer name must be at most 80 characters"),
  phone: z.string("Phone number must be text").regex(/^0\d{9}$/, "Phone number must have 10 digits and start with 0"),
}, { error: objectError });

const itemSchema = z.strictObject({
  name: z.string("Dish name must be text").trim().min(1, "Dish name must not be empty"),
  price: priceSchema,
  quantity: z.number("Quantity must be a number").int("Quantity must be an integer").min(1, "Quantity must be at least 1").max(50, "Quantity must be at most 50"),
}, { error: objectError });

// An order sent by the website. strictObject rejects unknown fields: the website must not set id, source or createdAt itself.
export const newOrderSchema = z.strictObject({
  customer: customerSchema,
  items: z.array(itemSchema, "Items must be an array").min(1, "An order needs at least one item").max(20, "An order has at most 20 items"),
}, { error: objectError });

// The TypeScript type is inferred from the schema: no need to write it twice.
export type NewOrder = z.infer<typeof newOrderSchema>;

// The error list for the API caller: one error per line, saying which field and what is wrong.
export function listIssues(error: z.ZodError): { field: string; error: string }[] {
  return error.issues.map((issue) => ({ field: issue.path.join(".") || "(whole order)", error: issue.message }));
}
