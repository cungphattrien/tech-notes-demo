// Print the passages that the search picks for each question, to see whether it is right before calling the model.
import { readPolicy } from "./split-passages.ts";
import { findPassages } from "./find-passages.ts";

const PASSAGES = readPolicy();
console.log(`The document has ${PASSAGES.length} passages: ${PASSAGES.map((d) => d.title).join(" | ")}\n`);

const QUESTIONS = [
  "Đơn từ bao nhiêu tiền thì được miễn phí giao hàng?",
  "Quán giao sai món thì được hoàn tiền bao lâu?",
  "Em hủy đơn chuyển khoản rồi, bao lâu thì tiền về?",
  "Ly cà phê pha sai, em muốn quán đền tiền",
  "Mình bị dị ứng sữa thì uống gì được?",
];

for (const sentence of QUESTIONS) {
  console.log(`Customer: ${sentence}`);
  const outcome = findPassages(sentence, PASSAGES);
  if (outcome.length === 0) console.log("  (no passage matches)");
  for (const { passage, score, matchedWords } of outcome) console.log(`  ${score.toFixed(2)}  ${passage.title}   [matched: ${matchedWords.join(", ")}]`);
  console.log();
}
