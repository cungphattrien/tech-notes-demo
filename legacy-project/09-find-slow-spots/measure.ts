// Measure the first version of reportByCustomer with 50.000 orders. Run: node measure.ts
import { reportByCustomer } from "./src/report.ts";
import { createOrder } from "./src/generate-data.ts";

const orders = createOrder(50_000, 20_000);
const startedAt = performance.now();
const report = reportByCustomer(orders);
console.log(`${orders.length} orders → ${report.length} rows, took ${Math.round(performance.now() - startedAt)} ms`);
console.log("Top row:", JSON.stringify(report[0]));
