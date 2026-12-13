import { similarity, embedPassages, embedQuestion } from "./embed.ts";
import type { Passage } from "./split-passages.ts";

export type MeaningResult = { passage: Passage; score: number };

// Index: the vector of each passage, computed once at startup (14 passages take a few seconds).
export async function buildIndex(passages: Passage[]): Promise<number[][]> {
  return embedPassages(passages);
}

// Search by meaning: the passage whose vector is nearest to the question vector comes first.
export async function searchByMeaning(question: string, passages: Passage[], index: number[][], passageCount = 2): Promise<MeaningResult[]> {
  const questionVector = await embedQuestion(question);
  return passages
    .map((passage, i) => ({ passage, score: similarity(questionVector, index[i]) }))
    .sort((a, b) => b.score - a.score) // sort by the unrounded score: the passages are close, rounding first would cause ties
    .slice(0, passageCount);
}
