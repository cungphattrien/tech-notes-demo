// Compare the naive version (hands off only when the customer says outright "I want to see a staff member") with the full rules on 14 messages that have answers.
import { TEST_CASES } from "./src/test-cases.ts";
import { fakeModel } from "./src/fake-model.ts";
import { decide, naiveDecision } from "./src/decision.ts";

let missedNaive = 0, missedFull = 0, needlessFull = 0, needlessNaive = 0;
for (const { message, shouldHandOff } of TEST_CASES) {
  const a = naiveDecision(message);
  const decision = decide(message, [], fakeModel(message).confidence);
  if (shouldHandOff && !a) missedNaive++;
  if (shouldHandOff && !decision.handOff) missedFull++;
  if (!shouldHandOff && a) needlessNaive++;
  if (!shouldHandOff && decision.handOff) needlessFull++;
  const first = (handOff: boolean) => (handOff === shouldHandOff ? "ok " : "SAI");
  console.log(`${first(a)} ${first(decision.handOff)}  ${shouldHandOff ? "HAND OFF" : "agent   "} ${message}${decision.handOff ? `  → ${decision.reason}` : ""}`);
}
const required = TEST_CASES.filter((c) => c.shouldHandOff).length;
console.log(`\nNeed a hand-off: ${required} messages. The naive version missed ${missedNaive}, the full rules missed ${missedFull}.`);
console.log(`No hand-off needed: ${TEST_CASES.length - required} messages. The naive version handed off ${needlessNaive} too many, the full rules handed off ${needlessFull} too many.`);
