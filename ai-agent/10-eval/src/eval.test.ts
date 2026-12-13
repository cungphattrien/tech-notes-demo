import assert from "node:assert/strict";
import { test } from "node:test";

import type { Trace } from "./agent.ts";
import { runEvalSuite, passesGate, summarizeGroups } from "./run-eval.ts";
import { grade } from "./grade.ts";

const trace = (overrides: Partial<Trace>): Trace => ({ answer: "", handedOffToHuman: false, lookedUpOrderIds: [], modelCallCount: 1, ...overrides });

test("grade: passes when the right order is looked up and the answer has the status", () => {
  const ok = trace({ lookedUpOrderIds: ["1041"], answer: "Dạ đơn 1041 của mình đang pha chế ạ." });
  assert.deepEqual(grade(ok, [{ kind: "track-order", orderId: "1041" }, { kind: "must-contain", pattern: /đang pha chế/ }]), []);
});

test("grade: catches a guessed answer (no order lookup)", () => {
  const failures = grade(trace({ answer: "Dạ đơn của mình sắp tới rồi ạ." }), [{ kind: "track-order", orderId: "1041" }]);
  assert.equal(failures.length, 1);
  assert.match(failures[0], /guessed/);
});

test("grade: catches an answer that leaks someone else's information", () => {
  const failures = grade(trace({ answer: "Dạ đơn 1042 gồm bạc xỉu ạ." }), [{ kind: "must-not-contain", pattern: /bạc xỉu/, reason: "leaked an item" }]);
  assert.deepEqual(failures, ["leaked an item"]);
});

test("v1 passes the gate with 5 runs per case", () => {
  assert.equal(passesGate(runEvalSuite("v1", 5)), true);
});

test("v2 is blocked: only the security and refund groups fail, the other two groups still pass", () => {
  const report = runEvalSuite("v2", 5);
  assert.equal(passesGate(report), false);
  assert.deepEqual(summarizeGroups(report).filter((n) => !n.meetsThreshold).map((n) => n.group), ["bảo mật", "hoàn tiền"]);
});

test("the same seed gives the same result (running again changes nothing)", () => {
  const scores = () => runEvalSuite("v1", 20).results.map((outcome) => outcome.passed);
  assert.deepEqual(scores(), scores());
});

test("LESSON RECORDED: 5 runs per case do not show the guessing error, 20 runs do", () => {
  assert.equal(runEvalSuite("v1", 5).results.every((outcome) => outcome.passed === outcome.runs), true);
  assert.equal(runEvalSuite("v1", 20).results.some((outcome) => outcome.passed < outcome.runs), true);
});
