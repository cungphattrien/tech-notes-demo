// Minh gets the task "Add a filter of orders by date to the admin page" on Monday 14/12/2026 and guesses "two days".
// Run: node try-estimate.ts   (the history numbers are illustrative)
import { readFileSync } from "node:fs";
import { FOCUSED_HOURS_PER_DAY, slipFactors, finishDate, percentile, weekdayOf, onTimeRate, estimate, type Task } from "./src/estimate.ts";

const history = JSON.parse(readFileSync("history.json", "utf8")) as Task[];
const factors = slipFactors(history);
const formatDate = (date: string) => `${weekdayOf(date)} ${date.slice(8)}/${date.slice(5, 7)}`;
const START = "2026-12-14";

console.log(`History of Minh: ${history.length} tasks`);
console.log(`Actual / estimated: ${factors.map((f) => f.toFixed(2)).join(", ")}`);
console.log(`Finished on time or earlier: ${Math.round(onTimeRate(history) * history.length)}/${history.length} tasks`);
console.log(`Median slip factor (p50): ${percentile(factors, 0.5).toFixed(2)}; p80: ${percentile(factors, 0.8).toFixed(2)}`);

const guess = 2 * FOCUSED_HOURS_PER_DAY;
console.log(`\nMinh guesses "two days" = ${guess} focused hours → done ${formatDate(finishDate(START, guess))}`);

const plannedTasks = [
  { name: "Read the code of the admin page and the existing orders API", hours: 1.5 },
  { name: "API that filters orders by a date range", hours: 3 },
  { name: "Connect the filter to the UI", hours: 3 },
  { name: "Write tests", hours: 2 },
  { name: "Fix things after the review comments", hours: 1.5 },
];
const result = estimate(plannedTasks, history);
console.log("\nSplit into small tasks:");
for (const t of plannedTasks) console.log(`  ${String(t.hours).padStart(3)} hours  ${t.name}`);
console.log(`Sum: ${result.sumHours} hours`);
console.log(`Usual (p50): ${result.usualHours.toFixed(1)} hours → done ${formatDate(finishDate(START, result.usualHours))}`);
console.log(`Safe (p80):  ${result.safeHours.toFixed(1)} hours → done ${formatDate(finishDate(START, result.safeHours))}`);
