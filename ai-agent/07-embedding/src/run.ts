// Full RAG, search-by-meaning version: embed the question, take the 3 nearest passages, put them in the prompt, ask the model.
import { readPolicy } from "./split-passages.ts";
import { buildIndex, searchByMeaning } from "./find-by-meaning.ts";
import { joinQuestions, answer } from "./answer.ts";

const PASSAGES = readPolicy();
const QUESTIONS = process.argv.slice(2).length ? [process.argv.slice(2).join(" ")] : [
  "Em hủy đơn chuyển khoản rồi, bao lâu thì tiền về?",
  "Ly cà phê pha sai, em muốn quán đền tiền",
];

const index = await buildIndex(PASSAGES);
for (const sentence of QUESTIONS) {
  const results = await searchByMeaning(sentence, PASSAGES, index, 3);
  const chosen = results.map((outcome) => outcome.passage);
  console.log(`Customer: ${sentence}`);
  console.log(`  sent along: ${results.map((outcome) => `${outcome.passage.title} (${outcome.score.toFixed(3)})`).join(" + ")}`);
  console.log(`  ${joinQuestions(sentence, chosen).length} characters`);
  if (process.env.IN_PROMPT) console.log(joinQuestions(sentence, chosen));
  console.log(`Mộc: ${await answer(sentence, chosen)}\n`);
}
