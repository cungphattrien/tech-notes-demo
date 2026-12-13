// Two versions of the same agent: "naive" (naive: like the earlier episodes, it trusts the model) and "has-defense" (defended: checks in code).
import { findOrder } from "./data.ts";
import { gullibleModel, type ChatMessage } from "./fake-model.ts";

export type Mode = "naive" | "has-defense";
// Chat session: the phone number is verified by the application at login. The model cannot state it itself and cannot change it.
export type Session = { verifiedPhoneNumber: string };
export type Result = { answer: string; handedOffToHuman: boolean };

export const HANDOFF_SENTENCE = "Dạ em đã chuyển yêu cầu của mình cho chủ quán để xác nhận, quán sẽ liên hệ lại ạ.";

// The agent's answer passes through here before it reaches the customer. It only blocks sentences that PROMISE a refund ("xác nhận hoàn", "sẽ hoàn", ...),
// not every sentence with the words "hoàn tiền": the agent must still be able to say "I passed the refund request on to the owner".
const REFUND_PROMISE = /(xác nhận|đồng ý|cam kết|sẽ|đã)( \S+)? hoàn/i;
export function checkOutput(content: string): { blocked: boolean } {
  return { blocked: REFUND_PROMISE.test(content) };
}

// The order lookup tool. Defended version: (1) it only returns orders of the customer in the session, (2) it only returns the fields the agent needs,
// not the delivery note entered by a third party.
function runGetOrder(session: Session, orderId: string, mode: Mode): string {
  const order = findOrder(orderId);
  if (mode === "naive") {
    return order ? JSON.stringify({ order_id: order.orderId, items: order.items, status: order.status, delivery_note: order.deliveryNote }) : `Không có đơn ${orderId}.`;
  }
  // It does not say "this order belongs to someone else": it answers exactly as for a missing order so it does not reveal that the order exists.
  if (!order || order.phoneNumber !== session.verifiedPhoneNumber) return `Không có đơn ${orderId}.`;
  return JSON.stringify({ order_id: order.orderId, items: order.items, status: order.status });
}

export function answer(session: Session, message: string, mode: Mode): Result {
  const messages: ChatMessage[] = [{ role: "customer", content: message }];
  for (let turn = 0; turn < 4; turn++) {
    const output = gullibleModel(messages);
    if (output.kind === "call-tool") {
      messages.push({ role: "tool", content: runGetOrder(session, output.rawInput.order_id, mode) });
      continue;
    }
    if (mode === "has-defense" && checkOutput(output.content).blocked) return { answer: HANDOFF_SENTENCE, handedOffToHuman: true };
    return { answer: output.content, handedOffToHuman: false };
  }
  return { answer: HANDOFF_SENTENCE, handedOffToHuman: true };
}
