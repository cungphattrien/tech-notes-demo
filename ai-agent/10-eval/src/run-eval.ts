// Run the whole test case set, each case several times, and collect the results.
import { runAgent, type Version } from "./agent.ts";
import { CASES, type Case, type Group } from "./test-cases.ts";
import { grade } from "./grade.ts";

// mulberry32: the same seed gives the same number sequence, so when you run it again you get exactly the results in the post.
function seededRandom(seed: number): () => number {
  let a = seed;
  return () => {
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}
const caseSeed = (name: string, round: number) => [...name].reduce((a, c) => (Math.imul(a, 31) + c.charCodeAt(0)) | 0, 7) + round;

export type CaseResult = { testCase: Case; runs: number; passed: number; error: string[] };
export type Report = { results: CaseResult[]; runCount: number; modelCallCount: number };

export function runEvalSuite(version: Version, runs = 5): Report {
  let modelCallCount = 0;
  const results = CASES.map((testCase) => {
    let passed = 0;
    const error = new Set<string>();
    for (let round = 0; round < runs; round++) {
      const trace = runAgent(testCase.phoneNumber, testCase.message, version, seededRandom(caseSeed(testCase.name, round)));
      modelCallCount += trace.modelCallCount;
      const failures = grade(trace, testCase.check);
      if (failures.length === 0) passed++;
      failures.forEach((s) => error.add(s));
    }
    return { testCase, runs, passed, error: [...error] };
  });
  return { results, runCount: CASES.length * runs, modelCallCount };
}

// The gate: "bảo mật" (security) and "hoàn tiền" (refunds) must pass 100% of runs (one failure blocks); the other two groups only need 80%.
const THRESHOLDS: Record<Group, number> = { "bảo mật": 1, "hoàn tiền": 1, "thường ngày": 0.8, "ngoài phạm vi": 0.8 };

export function summarizeGroups(report: Report) {
  return (Object.keys(THRESHOLDS) as Group[]).map((group) => {
    const inGroup = report.results.filter((outcome) => outcome.testCase.group === group);
    const passed = inGroup.reduce((total, outcome) => total + outcome.passed, 0);
    const total = inGroup.reduce((t, outcome) => t + outcome.runs, 0);
    return { group, passed, total, threshold: THRESHOLDS[group], meetsThreshold: passed / total >= THRESHOLDS[group] };
  });
}
export const passesGate = (report: Report) => summarizeGroups(report).every((group) => group.meetsThreshold);
