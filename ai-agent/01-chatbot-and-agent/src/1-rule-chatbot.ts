// Approach 1: a rule-based chatbot — it looks for keywords and answers with a ready-made template.
import { messages, type Intent } from "./messages.ts";

const rules: { pattern: RegExp; intent: Intent }[] = [
  { pattern: /giờ|mở cửa/i, intent: "opening-hours" },
  { pattern: /ship|giao/i, intent: "shipping-fee" },
  { pattern: /giá|bao nhiêu/i, intent: "item-price" },
  { pattern: /đơn/i, intent: "track-order" },
];

export function ruleBot(text: string): Intent {
  return rules.find((rule) => rule.pattern.test(text))?.intent ?? "other";
}

let correct = 0;
for (const message of messages) {
  const guess = ruleBot(message.text);
  const ok = guess === message.intent;
  if (ok) correct += 1;
  console.log(`${ok ? "✓" : "✗"} ${message.text}\n    → understood as "${guess}"${ok ? "" : `, should be "${message.intent}"`}`);
}
console.log(`\nCorrect ${correct}/${messages.length} messages.`);
