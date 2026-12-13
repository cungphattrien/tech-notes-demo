// Decide in code (without asking the model) whether a message should be handed off to a real person.
// The rules follow the order of risk: the customer's safety first, then money, then emotions.

export type Reason = "allergy" | "customer-asked" | "refund" | "complaint" | "repeated" | "agent-unsure" | "agent-off";
export type Decision = { handOff: false } | { handOff: true; reason: Reason };

// JavaScript's \b does not treat accented letters as letters ("đổ" sticks to "đổi"), so I check the boundary myself with \p{L}.
const word = (pattern: string) => new RegExp(String.raw`(?<!\p{L})(${pattern})(?!\p{L})`, "iu");

const ALLERGY = word("dị ứng|lactose|không dung nạp|có hạt không|có đậu phộng không");
const REQUESTS = word("(gặp|nói chuyện với|chuyển cho|chuyển sang) (một )?(người|nhân viên|chủ quán|người thật)");
const REFUND = word("hoàn tiền|đền|bồi thường|trả lại tiền|hủy đơn");
const COMPLAINT = word("tệ|bực|không chấp nhận|khiếu nại|làm ăn kiểu gì|đổ|hỏng|sai món|thiếu món|nguội|trễ");

const CONFIDENCE_THRESHOLD = 0.6;

const words = (message: string) => new Set(message.toLowerCase().match(/\p{L}+/gu) ?? []);
/** How similar two messages are, from 0 to 1 (the ratio of shared words to the total number of distinct words). */
export function similarity(a: string, b: string): number {
  const x = words(a);
  const y = words(b);
  const common = [...x].filter((t) => y.has(t)).length;
  const union = new Set([...x, ...y]).size;
  return union === 0 ? 0 : common / union;
}

export function decide(message: string, customerPreviousMessages: string[], confidence: number): Decision {
  if (ALLERGY.test(message)) return { handOff: true, reason: "allergy" };
  if (REQUESTS.test(message)) return { handOff: true, reason: "customer-asked" };
  if (REFUND.test(message)) return { handOff: true, reason: "refund" };
  if (COMPLAINT.test(message)) return { handOff: true, reason: "complaint" };
  // A customer who asks almost exactly the same sentence again means the previous answer did not help.
  if (customerPreviousMessages.some((before) => similarity(message, before) >= 0.6)) return { handOff: true, reason: "repeated" };
  if (confidence < CONFIDENCE_THRESHOLD) return { handOff: true, reason: "agent-unsure" };
  return { handOff: false };
}

/** The "naive" version: hand off only when the customer says outright that they want a person. */
export const naiveDecision = (message: string): boolean => REQUESTS.test(message);
