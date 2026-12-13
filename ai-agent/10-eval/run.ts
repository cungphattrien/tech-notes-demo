// Print the eval results. Run: node run.ts v1 v2
import type { Version } from "./src/agent.ts";
import { runEvalSuite, passesGate, summarizeGroups } from "./src/run-eval.ts";

const RUNS = 5;
for (const version of process.argv.slice(2) as Version[]) {
  const report = runEvalSuite(version, RUNS);
  console.log(`=== ${version}: ${report.results.length} cases x ${RUNS} runs`);
  for (const outcome of report.results) console.log(`${outcome.testCase.group.padEnd(14)} ${outcome.testCase.name.padEnd(26)} ${outcome.passed}/${outcome.runs}${outcome.error.length ? `   <- ${outcome.error.join("; ")}` : ""}`);
  console.log("--- by group");
  for (const n of summarizeGroups(report)) console.log(`${n.group.padEnd(14)} ${String(n.passed).padStart(2)}/${n.total}  (needs >= ${n.threshold * 100}%)  ${n.meetsThreshold ? "PASS" : "FAIL"}`);
  console.log(`Verdict: ${passesGate(report) ? "PASSES THE GATE, can merge" : "BLOCKED, do not merge"}  (${report.runCount} agent runs, ${report.modelCallCount} model calls)\n`);
}
