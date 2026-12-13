// The first two approaches (both wrong) on line 4 of legacy-orders.csv. Run: node try-naive-ways.ts
import { readFileSync } from "node:fs";

const lines = readFileSync("src/legacy-orders.csv", "utf8").split(/\r?\n/);
const line4 = lines[3]; // order 2003, the customer name is "Lê, Văn Cường"

console.log(`Original line: ${line4}`);
const o = line4.split(",");
console.log(`split(","):    ${o.length} cells (expected 6)`);
console.log(`  cell 3 (customer): ${o[2]}`);
console.log(`  cell 4 (phone):    ${o[3]}`);
console.log(`  cell 6 (total):    ${o[5]}`);

console.log("\nCheck the phone number with /^0\\d{9}$/ directly on the raw cell:");
for (const phone of ["0901000001", "0901 000 001", "+84 902 000 002", "(090)1000003"]) console.log(`  ${JSON.stringify(phone).padEnd(20)} → ${/^0\d{9}$/.test(phone)}`);
