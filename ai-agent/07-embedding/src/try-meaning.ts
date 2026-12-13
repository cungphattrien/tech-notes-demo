// Three example sentences to see how embeddings measure "similar meaning". No policy needed, no language model called.
import { similarity, embedQuestion } from "./embed.ts";

const SENTENCES = [
  "Ly cà phê pha sai, em muốn quán đền tiền",
  "Quán hoàn tiền trong ba ngày làm việc",
  "Mã giảm giá không cộng dồn với tích điểm",
];

const vector = await Promise.all(SENTENCES.map((sentence) => embedQuestion(sentence)));
console.log(`Each sentence becomes a vector of ${vector[0].length} numbers. The first three numbers of sentence 1: ${vector[0].slice(0, 3).map((x) => x.toFixed(4)).join(", ")}\n`);
for (const [a, b] of [[0, 1], [0, 2], [1, 2]]) {
  console.log(`${similarity(vector[a], vector[b]).toFixed(3)}  sentence ${a + 1} vs sentence ${b + 1}`);
}
