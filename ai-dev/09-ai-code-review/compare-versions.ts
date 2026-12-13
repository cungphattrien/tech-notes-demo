// The December 2026 total of the same four expenses, computed by the old and the fixed version, on a machine running in two different time zones.
// Run: node compare-versions.ts
import { execFileSync } from "node:child_process";

import { totalByMonth as oldTotal, type Entry } from "./src/monthly-total.ts";
import { totalByMonth as newTotal } from "./src/monthly-total-fixed.ts";

if (process.argv[2] === "--con") {
  const entries: Entry[] = [
    { at: "2026-12-01T06:30:00+07:00", amount: 29_000, note: "cà phê" },
    { at: "2026-11-30T23:59:59+07:00", amount: 10_000, note: "bánh mì" },
    { at: "2026-12-31T23:59:59+07:00", amount: 5_000, note: "trà" },
    { at: "2027-01-01T00:00:00+07:00", amount: 7_000, note: "bạc xỉu" },
  ];
  console.log(JSON.stringify({ old: oldTotal([...entries], "2026-12"), fixed: newTotal(entries, "2026-12") }));
  process.exit(0);
}

for (const tz of ["Asia/Ho_Chi_Minh", "UTC"]) {
  const out = JSON.parse(execFileSync(process.execPath, [import.meta.filename, "--con"], { env: { ...process.env, TZ: tz }, encoding: "utf8" }));
  console.log(`machine running ${tz.padEnd(16)}: old version ${out.old}, fixed version ${out.fixed}`);
}
console.log("the right answer is 34000 (29000 + 5000)");
