// Full RAG: find passages, put them in the prompt, ask the model. Compared with sending the whole document on every call.
import { readPolicy } from "./split-passages.ts";
import { joinQuestions, answer } from "./answer.ts";
import { findPassages } from "./find-passages.ts";

const PASSAGES = readPolicy();
const QUESTIONS = process.argv.slice(2).length ? [process.argv.slice(2).join(" ")] : [
  "Đơn từ bao nhiêu tiền thì được miễn phí giao hàng?",
  "Em hủy đơn chuyển khoản rồi, bao lâu thì tiền về?",
];

const documentChars = joinQuestions("", PASSAGES).length;
for (const sentence of QUESTIONS) {
  const chosen = findPassages(sentence, PASSAGES).map((outcome) => outcome.passage);
  console.log(`Customer: ${sentence}`);
  console.log(`  sent along: ${chosen.map((d) => d.title).join(" + ")}`);
  console.log(`  ${joinQuestions(sentence, chosen).length} characters (sending the whole document: ${documentChars} characters)`);
  console.log(`Mộc: ${await answer(sentence, chosen)}\n`);
}
