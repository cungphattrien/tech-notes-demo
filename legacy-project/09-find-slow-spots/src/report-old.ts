import { orderTotal, type Order } from "./orders.ts";
import type { ReportRow } from "./report.ts";

// Report for the shop owner: how many orders each customer placed and how much they spent in total, the biggest spender first.
// First version (kept to compare results), written to be easy to read: for each order, look for the customer's row in the result.
export function reportByCustomerOld(orders: Order[]): ReportRow[] {
  const result: ReportRow[] = [];
  for (const order of orders) {
    const customer = order.customer?.phone ?? "walk-in";
    const row = result.find((d) => d.customer === customer);
    if (row) {
      row.orderCount += 1;
      row.total += orderTotal(order);
    } else {
      result.push({ customer, orderCount: 1, total: orderTotal(order) });
    }
  }
  return result.sort((a, b) => b.total - a.total);
}
