import { readFileSync } from "node:fs";

import { normalizeOrder, type Order, type RawOrder } from "./orders.ts";

// Read the order file and normalize it right away: from here on, prices are always numbers.
// One bad price makes the whole function throw, so the server stops instead of skipping the order.
export function loadOrders(file: URL): Order[] {
  const ordersInFile: RawOrder[] = JSON.parse(readFileSync(file, "utf8"));
  return ordersInFile.map(normalizeOrder);
}
