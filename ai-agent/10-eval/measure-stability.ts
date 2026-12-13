// Run the eval suite for v1 with a different number of runs per case. Run: node measure-stability.ts
import { runEvalSuite } from "./src/run-eval.ts";

for (const runs of [5, 20, 40]) {
  const report = runEvalSuite("v1", runs);
  const error = report.results.filter((outcome) => outcome.passed < outcome.runs);
  console.log(`${String(runs).padStart(2)} runs per case: ${error.length} cases show errors, ${String(report.modelCallCount).padStart(3)} model calls${error.map((outcome) => `  [${outcome.testCase.name} ${outcome.passed}/${outcome.runs}]`).join("")}`);
}
