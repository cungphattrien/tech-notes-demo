// Try to "patch" the rule-based chatbot: move the order rule to the top and add the word "đặt" (to order).
// Three order questions get fixed — but see what happens to the two new messages.
import { messages, type Intent } from "./messages.ts";

const patchedRules: { pattern: RegExp; intent: Intent }[] = [
  { pattern: /đơn|đặt/i, intent: "track-order" }, // patch: prefer questions about orders
  { pattern: /giờ|mở cửa/i, intent: "opening-hours" },
  { pattern: /ship|giao/i, intent: "shipping-fee" },
  { pattern: /giá|bao nhiêu/i, intent: "item-price" },
];

const patchedBot = (text: string): Intent => patchedRules.find((rule) => rule.pattern.test(text))?.intent ?? "other";

const newMessages: { text: string; intent: Intent }[] = [
  { text: "Quán có giao đơn lẻ 1 ly không ạ?", intent: "shipping-fee" },
  { text: "Bánh mì trứng có đặt trước được không, giá sao ạ?", intent: "item-price" },
];

let correct = 0;
const all = [...messages, ...newMessages];
for (const message of all) {
  const guess = patchedBot(message.text);
  if (guess === message.intent) correct += 1;
  else console.log(`✗ ${message.text}\n    → understood as "${guess}", should be "${message.intent}"`);
}
console.log(`\nCorrect ${correct}/${all.length} messages (8 old + 2 new).`);
