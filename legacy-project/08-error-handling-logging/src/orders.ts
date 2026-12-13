export type Customer = { name: string; phone: string };
export type OrderItem = { name: string; price: number; quantity: number };
export type Order = {
  id: number;
  createdAt: string;
  source: "web" | "legacy-pos";
  // Orders from the old point-of-sale (source "legacy-pos") are sold at the counter and may have no customer.
  customer?: Customer;
  items: OrderItem[];
};

// Data read from the file, not validated yet. The old point-of-sale writes prices as strings with a dot as the thousands separator ("35.000").
export type RawOrder = Omit<Order, "items"> & {
  items: { name: string; price: number | string; quantity: number }[];
};

// No dish on the Moc menu costs less than 1.000 dong. A smaller price is almost certainly broken data,
// for example "35.000" that lost its quotes in JSON and became the number 35.
export const MIN_PRICE = 1000;

// "35.000" → 35000. An unknown format, or a price that is not an integer from MIN_PRICE up, raises an error instead of being guessed.
export function parsePrice(raw: number | string): number {
  const price = typeof raw === "number" ? raw : parsePriceText(raw);
  if (!Number.isInteger(price) || price < MIN_PRICE) throw new Error(`Invalid price: ${quoteIfText(raw)}`);
  return price;
}

function parsePriceText(raw: string): number {
  const text = raw.trim();
  // Thousands grouped with dots. Matches: "35.000", "1.250.000". Does not match: "35,000", "35.00", "3500.000".
  if (/^\d{1,3}(\.\d{3})+$/.test(text)) return Number(text.replaceAll(".", ""));
  if (/^\d+$/.test(text)) return Number(text);
  throw new Error(`Invalid price: ${quoteIfText(raw)}`);
}

// Strings go in quotes, numbers stay as they are, so the error message can tell "35" from 35.
const quoteIfText = (raw: number | string) => (typeof raw === "string" ? `"${raw}"` : String(raw));

export function normalizeOrder(raw: RawOrder): Order {
  return {
    ...raw,
    items: raw.items.map((item) => ({ ...item, price: parsePrice(item.price) })),
  };
}

export function customerLabel(order: Order): string {
  if (!order.customer) return "WALK-IN CUSTOMER";
  return order.customer.name.toUpperCase();
}

export function orderTotal(order: Order): number {
  return order.items.reduce((sum, item) => sum + item.price * item.quantity, 0);
}

export function listOrders(orders: Order[]) {
  return orders.map((order) => {
    try {
      return { id: order.id, customer: customerLabel(order), total: orderTotal(order) };
    } catch (error) {
      // Add context (which order) and keep the root error in cause, so the log can point at the broken order.
      throw new Error(`Cannot list order ${order.id}`, { cause: error });
    }
  });
}
