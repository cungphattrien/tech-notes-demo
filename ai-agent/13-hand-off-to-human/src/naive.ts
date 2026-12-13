// The first version of Mộc: no conversation state. Every message goes through the fake model like any other;
// only when the customer says outright that they want to reach a person, a promise sentence is added and then... the agent still answers the next message.
import { fakeModel } from "./fake-model.ts";
import { naiveDecision } from "./decision.ts";

export function handleNaive(message: string): string {
  if (naiveDecision(message)) return "Mộc sẽ nhờ nhân viên liên hệ bạn.";
  return fakeModel(message).content;
}
