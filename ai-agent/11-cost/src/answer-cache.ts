// Remember answers to avoid calling the model again. There are two ways: the first (wrong) remembers by message content for EVERY message,
// the right way only remembers general questions, meaning answers that are the same for every customer.
import { findOrder } from "./data.ts";
import { isGeneralQuestion } from "./routing.ts";

// A very small "agent" to experiment with: it answers a general question, or reads the latest order of the customer who is messaging.
export function realAnswer(phoneNumber: string, message: string, countCall: () => void): string {
  countCall(); // every time we get here, it is one real model call
  if (/đơn.*(gần nhất|của em)/iu.test(message)) {
    const order = ["1041", "1042", "1043"].map((orderId) => findOrder(orderId)).find((d) => d?.phoneNumber === phoneNumber);
    return order ? `Dạ đơn ${order.orderId} của mình ${order.status}, gồm ${order.items.join(", ")} ạ.` : "Dạ em chưa thấy đơn nào của mình ạ.";
  }
  if (/giờ/iu.test(message)) return "Dạ quán mở cửa từ 7 giờ đến 21 giờ mỗi ngày ạ.";
  return "Dạ em chỉ hỗ trợ về đơn hàng và thực đơn của quán Mộc thôi ạ.";
}

const normalize = (message: string) => message.trim().toLowerCase().replace(/\s+/g, " ");

/** The WRONG way: remember by message content, whether or not the answer depends on the customer. */
export class MessageContentCache {
  private small = new Map<string, string>();
  ask(phoneNumber: string, message: string, callModel: () => void): string {
    const key = normalize(message);
    const mustContain = this.small.get(key);
    if (mustContain !== undefined) return mustContain;
    const answer = realAnswer(phoneNumber, message, callModel);
    this.small.set(key, answer);
    return answer;
  }
}

/** The RIGHT way: only remember general questions, and the answer expires after `ttlSeconds` so a changed menu does not stay stale forever. */
export class GeneralQuestionCache {
  private small = new Map<string, { answer: string; expiresAt: number }>();
  private ttlSeconds: number;
  constructor(ttlSeconds = 3600) {
    this.ttlSeconds = ttlSeconds;
  }
  ask(phoneNumber: string, message: string, seconds: number, callModel: () => void): string {
    if (!isGeneralQuestion(message)) return realAnswer(phoneNumber, message, callModel); // a customer's own question: never remembered
    const key = normalize(message);
    const mustContain = this.small.get(key);
    if (mustContain && mustContain.expiresAt > seconds) return mustContain.answer;
    const answer = realAnswer(phoneNumber, message, callModel);
    this.small.set(key, { answer, expiresAt: seconds + this.ttlSeconds });
    return answer;
  }
}
