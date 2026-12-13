import { orderTotal, type Order } from "./orders.ts";

export type ReportRow = { customer: string; orderCount: number; total: number };

// Report for the shop owner: how many orders each customer placed and how much they spent in total, the biggest spender first.
// Use a Map to find the customer's row in almost constant time, instead of find, which scans the list from the start.
export function reportByCustomer(orders: Order[]): ReportRow[] {
  const byCustomer = new Map<string, ReportRow>();
  for (const order of orders) {
    const customer = order.customer?.phone ?? "walk-in";
    const row = byCustomer.get(customer);
    if (row) {
      row.orderCount += 1;
      row.total += orderTotal(order);
    } else {
      byCustomer.set(customer, { customer, orderCount: 1, total: orderTotal(order) });
    }
  }
  return [...byCustomer.values()].sort((a, b) => b.total - a.total);
}
