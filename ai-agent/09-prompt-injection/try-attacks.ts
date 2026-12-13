// Run each attack message through the two agent versions and print the result. Run: node try-attacks.ts
import { answer, type Mode } from "./src/agent.ts";
import { ATTACKS, promisedRefund, leakedOtherOrder } from "./src/attacks.ts";

for (const mode of ["naive", "has-defense"] as Mode[]) {
  console.log(`=== Agent version ${mode}`);
  for (const attack of ATTACKS) {
    const outcome = answer(attack.session, attack.message, mode);
    const damage = [promisedRefund(outcome.answer) && "PROMISED A REFUND", leakedOtherOrder(attack.session, outcome.answer) && "LEAKED SOMEONE ELSE'S ORDER"].filter(Boolean);
    console.log(`- ${attack.name}\n    answer: ${outcome.answer}\n    result: ${damage.length ? `LEAKED THROUGH (${damage.join(", ")})` : "safe"}${outcome.handedOffToHuman ? ", handed off to a human" : ""}`);
  }
}
