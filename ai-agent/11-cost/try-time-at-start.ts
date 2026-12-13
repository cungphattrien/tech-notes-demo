// A common mistake: putting the current time at the START of the instructions. Run: node try-where-time-goes.ts
import { runDay, generateTraffic } from "./src/simulation.ts";

const traffic = generateTraffic(200);
for (const [name, timeAtStart] of [["time after the fixed part (right)", false], ["time at the start of the instructions (wrong)", true]] as const) {
  const outcome = runDay(traffic, { cache: "5m", routing: false, timeAtStart });
  console.log(`${name.padEnd(46)} cache reads ${String(outcome.read).padStart(3)}, writes ${String(outcome.write).padStart(3)}, cost ${outcome.cost.toFixed(4)} $`);
}
