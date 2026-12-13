import type { Passage } from "./split-passages.ts";

// Words that are too common and do not help tell one passage from another.
const STOP_WORDS = new Set(["và", "là", "của", "có", "cho", "được", "không", "thì", "mà", "em", "mình", "bạn", "ạ", "nhé", "này", "một", "khi", "nếu", "bị", "để", "với", "các", "những", "thế", "nào", "sao", "gì", "quán", "mộc"]);

export function tokenizeWords(text: string): string[] {
  return (text.toLowerCase().match(/\p{L}+|\d+/gu) ?? []).filter((word) => !STOP_WORDS.has(word));
}

export type SearchResult = { passage: Passage; score: number; matchedWords: string[] };

// Score by keywords: every word of the question found in a passage earns points,
// the rarer the word (fewer passages contain it) the more points. The passage title counts together with the content.
export function findPassages(question: string, passages: Passage[], passageCount = 2): SearchResult[] {
  const passageWords = passages.map((d) => new Set(tokenizeWords(`${d.title} ${d.content}`)));
  const fromQuestion = [...new Set(tokenizeWords(question))];
  const idf = (word: string) => Math.log(1 + passages.length / (1 + passageWords.filter((s) => s.has(word)).length));

  return passages
    .map((passage, i) => {
      const matchedWords = fromQuestion.filter((word) => passageWords[i].has(word));
      return { passage, matchedWords, score: Number(matchedWords.reduce((total, word) => total + idf(word), 0).toFixed(2)) };
    })
    .filter((outcome) => outcome.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, passageCount);
}
