// The same task, looked at at the end of each day: when should Minh report? Then check two reports.
// Run: node try-progress.ts   (every "remaining" number is illustrative)
import { readFileSync } from "node:fs";
import { forecast, checkReport } from "./src/progress.ts";

const ORIGINAL = 10; // "two days" = 10 focused hours
const END_OF_DAY = [
  { day: "Monday", spent: 5, remaining: 6.5 },
  { day: "Tuesday", spent: 10, remaining: 8 }, // at this moment Minh finds out that the report is off by a time zone
  { day: "Wednesday", spent: 15, remaining: 4 },
];
for (const { day, spent, remaining } of END_OF_DAY) {
  const f = forecast({ originalEstimate: ORIGINAL, spent, remaining });
  console.log(`End of ${day}: spent ${spent}, ${remaining} left → expected ${f.expectedHours} hours (${f.slipPercent >= 0 ? "+" : ""}${f.slipPercent}% against the estimate) ${f.reportNow ? "→ REPORT NOW" : "→ no need to report yet"}`);
}

for (const file of ["bad-report.txt", "good-report.txt"]) {
  const results = checkReport(readFileSync(file, "utf8"));
  console.log(`\n${file}: ${results.filter((r) => r.passed).length}/${results.length} parts`);
  for (const r of results) console.log(`  ${r.passed ? "✓" : "✗"} ${r.name}${r.passed ? "" : `\n      ${r.advice}`}`);
}
