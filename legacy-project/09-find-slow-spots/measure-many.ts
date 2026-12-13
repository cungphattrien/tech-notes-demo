// Compare the first version and the Map version: each runs 5 times on the same data, and the median (middle value) is printed.
// Smaller sizes than the old version can handle, to show how the time grows with the number of orders. Run: node measure-many.ts
import { reportByCustomer } from "./src/report.ts";
import { reportByCustomerOld } from "./src/report-old.ts";
import { createOrder } from "./src/generate-data.ts";

function median(run: () => unknown, times = 5): number {
  const durations = Array.from({ length: times }, () => {
    const startedAt = performance.now();
    run();
    return performance.now() - startedAt;
  }).sort((a, b) => a - b);
  return durations[Math.floor(times / 2)];
}

for (const orderCount of [5_000, 10_000, 25_000, 50_000]) {
  const orders = createOrder(orderCount, Math.round(orderCount * 0.4));
  const oldMs = median(() => reportByCustomerOld(orders));
  const newMs = median(() => reportByCustomer(orders));
  console.log(`${String(orderCount).padStart(6)} orders: first version ${String(Math.round(oldMs)).padStart(5)} ms, Map version ${newMs.toFixed(1).padStart(5)} ms`);
}
