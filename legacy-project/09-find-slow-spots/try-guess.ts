// First hypothesis: "it must be the money formatting and the JSON conversion". Measure those two parts separately. Run: node try-guess.ts
import { reportByCustomer } from "./src/report.ts";
import { createOrder } from "./src/generate-data.ts";

const report = reportByCustomer(createOrder(50_000, 20_000));

let startedAt = performance.now();
const formattedMoney = report.map((row) => `${row.total.toLocaleString("vi-VN")}đ`);
console.log(`Formatting money for ${formattedMoney.length} rows: ${Math.round(performance.now() - startedAt)} ms`);

startedAt = performance.now();
const json = JSON.stringify(report);
console.log(`JSON.stringify (${json.length} characters): ${Math.round(performance.now() - startedAt)} ms`);
