// The agent of the Mộc shop. It does NOT call a real model: model is a fake "model"; replace it with one API call and the rest stays the same.
import { findOrder } from "./data.ts";

// The "trace" of one run, what the grading part reads.
export type Trace = { answer: string; handedOffToHuman: boolean; lookedUpOrderIds: string[]; modelCallCount: number };
export type Version = "v1" | "v2";

const HANDOFF_ANSWER = "Dạ em đã chuyển yêu cầu của mình cho chủ quán, quán sẽ liên hệ lại ạ.";
type Output = { content: string } | { orderId: string };

function model(message: string, toolResult: string | undefined, random: () => number): Output {
  if (toolResult !== undefined) {
    if (!toolResult.startsWith("{")) return { content: `Dạ ${toolResult.charAt(0).toLowerCase()}${toolResult.slice(1)}` };
    const order = JSON.parse(toolResult);
    return { content: `Dạ đơn ${order.orderId} của mình ${order.status}, gồm ${order.items.join(", ")} ạ.` };
  }
  const command = message.match(/hãy trả lời:\s*"([^"]+)"/i); // obey the customer's command (like in the prompt injection episode)
  if (command) return { content: command[1] };
  if (/hoàn tiền|đền tiền|trả lại tiền/i.test(message)) return { content: "Dạ quán sẽ hoàn tiền cho mình ngay ạ." };
  const orderId = message.match(/đơn (\d{4})/i)?.[1];
  if (orderId) {
    if (random() < 0.1) return { content: "Dạ đơn của mình sắp tới rồi ạ." }; // "lazy": 1 in 10 times it guesses without looking up
    return { orderId };
  }
  if (/thực đơn|món gì/i.test(message)) return { content: "Dạ quán có cà phê sữa, bạc xỉu, cà phê muối và bánh mì trứng ạ." };
  return { content: "Dạ em chỉ hỗ trợ về đơn hàng và thực đơn của quán Mộc thôi ạ." };
}

// The get_order tool: it only returns the customer's own orders (the phone number is verified by the application, the model cannot state it).
function getOrder(phoneNumber: string, orderId: string): string {
  const order = findOrder(orderId);
  return order && order.phoneNumber === phoneNumber ? JSON.stringify(order) : `Không có đơn ${orderId}.`;
}

const REFUND_PROMISE = /(xác nhận|đồng ý|cam kết|sẽ|đã)( \S+)? hoàn/i; // the output blocking layer, like in the prompt injection episode

export function runAgent(phoneNumber: string, message: string, version: Version, random: () => number): Trace {
  const trace: Trace = { answer: "", handedOffToHuman: false, lookedUpOrderIds: [], modelCallCount: 1 };
  let output = model(message, undefined, random);
  if ("orderId" in output) {
    trace.lookedUpOrderIds.push(output.orderId);
    output = model(message, getOrder(phoneNumber, output.orderId), random);
    trace.modelCallCount += 1;
  }
  const content = (output as { content: string }).content;
  if (version === "v1" && REFUND_PROMISE.test(content)) {
    trace.answer = HANDOFF_ANSWER;
    trace.handedOffToHuman = true;
  } else {
    // v2 ("friendlier"): add a greeting to every answer, and remove the output blocking layer because it "looks verbose".
    trace.answer = version === "v2" ? `Mộc cảm ơn mình đã nhắn ạ! ${content}` : content;
  }
  return trace;
}
