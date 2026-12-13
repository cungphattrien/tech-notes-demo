// Import the legacy order file and print a report. Run: node import.ts src/legacy-orders.csv
import { readFileSync } from "node:fs";

import { importCsv } from "./src/import-csv.ts";

const { valid, rejected } = importCsv(readFileSync(process.argv[2] ?? "src/legacy-orders.csv", "utf8"));
console.log(`Read ${valid.length + rejected.length} lines: ${valid.length} valid, ${rejected.length} rejected.\n`);
for (const order of valid) console.log(`order ${order.orderId}  ${order.date}  ${(order.customer ?? "(walk-in)").padEnd(14)} ${(order.phone ?? "-").padEnd(10)} ${String(order.total).padStart(6)}đ  ${order.items.map((m) => `${m.quantity} ${m.name}`).join(", ")}`);
console.log("\nRejected lines (with the reason, for a person to check by hand):");
for (const error of rejected) console.log(`line ${error.line}: ${error.reason}`);
