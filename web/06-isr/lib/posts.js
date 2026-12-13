import { readFileSync } from "node:fs";
import { join } from "node:path";

let queryCount = 0;
const docFile = () => JSON.parse(readFileSync(join(process.cwd(), "data", "posts.json"), "utf8"));

// Stands in for one Supabase query: reads a file, waits 150 ms to feel like a network trip, and counts how many times it is called.
// Each time it is called, it prints one line to the server's terminal.
export async function getPost(slug) {
  queryCount += 1;
  console.log(`[db] query #${queryCount}: post "${slug}"`);
  await new Promise((resolve) => setTimeout(resolve, 150));
  return docFile().find((post) => post.slug === slug) ?? null;
}

export async function getAllSlugs() {
  return docFile().map((post) => post.slug);
}
