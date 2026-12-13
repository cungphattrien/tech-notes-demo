import { pipeline } from "@xenova/transformers";

import type { Passage } from "./split-passages.ts";

// A small embedding model (384 dimensions, about 120 MB), running right on this machine, understands Vietnamese.
// On the first run it downloads once and then stores itself in the library's cache folder.
const MODEL_NAME = "Xenova/multilingual-e5-small";

let embedder: Awaited<ReturnType<typeof pipeline>> | undefined;

async function embed(texts: string[]): Promise<number[][]> {
  embedder ??= await pipeline("feature-extraction", MODEL_NAME);
  const results = await embedder(texts, { pooling: "mean", normalize: true });
  return results.tolist() as number[][];
}

// The e5 model family was trained with prefixes: "query: " for questions and "passage: " for document passages.
export async function embedQuestion(question: string): Promise<number[]> {
  return (await embed([`query: ${question}`]))[0];
}

// By default only the passage content is embedded. Set WITH_TITLE=1 to embed the section title too (see the comparison in the post).
export async function embedPassages(passages: Passage[]): Promise<number[][]> {
  const withTitle = process.env.WITH_TITLE === "1";
  return embed(passages.map((d) => `passage: ${withTitle ? `${d.title}. ` : ""}${d.content}`));
}

// Vectors are normalized to length 1, so the dot product is exactly the similarity (cosine similarity).
export function similarity(a: number[], b: number[]): number {
  return a.reduce((total, x, i) => total + x * b[i], 0);
}
