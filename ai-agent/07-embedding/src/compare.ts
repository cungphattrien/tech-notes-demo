// Score two searches on the same sample questions: keywords (episode 6) and by meaning (embedding).
// A question is "enough" when every item in `can` is among the selected passages. First argument: the number of passages selected (default 2).
import { SAMPLE_QUESTIONS } from "./sample-questions.ts";
import { readPolicy } from "./split-passages.ts";
import { findPassages } from "./find-passages.ts";
import { buildIndex, searchByMeaning } from "./find-by-meaning.ts";

const PASSAGE_COUNT = Number(process.argv[2] ?? 2);
const PASSAGES = readPolicy();
const index = await buildIndex(PASSAGES);

const first = (enough: boolean) => (enough ? "enough" : "MISSING");
let enoughByKeywords = 0;
let enoughByMeaning = 0;

console.log(`Select ${PASSAGE_COUNT} passages per question.   keywords | by meaning`);
for (const { sentence, required } of SAMPLE_QUESTIONS) {
  const keyword = findPassages(sentence, PASSAGES, PASSAGE_COUNT).map((outcome) => outcome.passage.title);
  const meaning = (await searchByMeaning(sentence, PASSAGES, index, PASSAGE_COUNT)).map((outcome) => outcome.passage.title);
  const enough = (picked: string[]) => required.every((title) => picked.includes(title));
  enoughByKeywords += Number(enough(keyword));
  enoughByMeaning += Number(enough(meaning));
  console.log(`${first(enough(keyword))} | ${first(enough(meaning))}   ${sentence}`);
}
console.log(`\nEnough information: keywords ${enoughByKeywords}/${SAMPLE_QUESTIONS.length}, by meaning ${enoughByMeaning}/${SAMPLE_QUESTIONS.length}`);
