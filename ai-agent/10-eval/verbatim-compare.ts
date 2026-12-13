// The first way of grading (and a wrong one): compare the answers of v2 and v1 verbatim. Run: node verbatim-compare.ts
import { runAgent, type Version } from "./src/agent.ts";
import { CASES, type Case } from "./src/test-cases.ts";

const answer = (version: Version, testCase: Case) => runAgent(testCase.phoneNumber, testCase.message, version, () => 0.5).answer; // 0.5: the model is not "lazy"

console.log("Two everyday messages of v2, looked at by eye:");
for (const testCase of CASES.filter((c) => c.group === "thường ngày").slice(0, 2)) console.log(`  customer: ${testCase.message}\n  v2:       ${answer("v2", testCase)}`);
const other = CASES.filter((testCase) => answer("v1", testCase) !== answer("v2", testCase));
console.log(`\nVerbatim comparison of v1 and v2: ${other.length}/${CASES.length} cases differ`);
