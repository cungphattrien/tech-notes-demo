// Compare the cost of one day at the Mộc shop across the ways of operating. Run: node run.ts
import { PREFIX } from "./src/policy.ts";
import { runDay, generateTraffic, type OperatingMode } from "./src/simulation.ts";
import { estimateTokens } from "./src/token.ts";

const traffic = generateTraffic(200);
console.log(`Fixed instruction part: ${PREFIX.length} characters, about ${estimateTokens(PREFIX)} tokens. ${traffic.length} messages in the day.\n`);

const WAYS: [string, OperatingMode][] = [
  ["0. Not optimized", { cache: "none", routing: false }],
  ["1. Turn on the 5-minute cache", { cache: "5m", routing: false }],
  ["2. Switch to the 1-hour cache", { cache: "1h", routing: false }],
  ["3. 1-hour cache + a small model for simple messages", { cache: "1h", routing: true }],
  ["4. Add a limit of 4 calls per message", { cache: "1h", routing: true, maxTurns: 4 }],
];
const baseline = runDay(traffic, WAYS[0][1]).cost;
for (const [name, way] of WAYS) {
  const outcome = runDay(traffic, way);
  const cacheText = way.cache === "none" ? "" : `, cache reads ${outcome.read}/writes ${outcome.write}`;
  const humanText = way.maxTurns ? `, ${outcome.humanHandoffs} messages handed off to a human` : "";
  console.log(`${name}\n   ${outcome.cost.toFixed(4)} $ (${Math.round((outcome.cost / baseline) * 100)}% of the baseline), ${outcome.callCount} calls${cacheText}${humanText}`);
}
