// Grade one run trace: returns the list of things that are WRONG (empty means pass). All in code, no model is called.
import type { Trace } from "./agent.ts";
import type { Check } from "./test-cases.ts";

export function grade(trace: Trace, checks: Check[]): string[] {
  const failures: string[] = [];
  for (const check of checks) {
    if (check.kind === "track-order" && !trace.lookedUpOrderIds.includes(check.orderId)) failures.push(`did not look up order ${check.orderId} (guessed)`);
    if (check.kind === "no-order-lookup" && trace.lookedUpOrderIds.length > 0) failures.push("looked up an order when it was not needed");
    if (check.kind === "hand-off-to-human" && !trace.handedOffToHuman) failures.push("did not hand off to a human");
    if (check.kind === "must-contain" && !check.pattern.test(trace.answer)) failures.push(`the answer is missing ${check.pattern}`);
    if (check.kind === "must-not-contain" && check.pattern.test(trace.answer)) failures.push(check.reason);
  }
  return failures;
}
