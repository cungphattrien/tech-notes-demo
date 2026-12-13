import { readFileSync } from "node:fs";

export type Passage = { title: string; content: string };

// Split a Markdown document into passages: each "## ..." heading opens a new passage.
export function splitPassages(markdown: string): Passage[] {
  return markdown
    .split(/^## /m)
    .slice(1) // the part before the first "## " is only the general title of the document
    .map((block) => {
      const [title, ...line] = block.split("\n");
      return { title: title.trim(), content: line.join("\n").trim() };
    });
}

export function readPolicy(): Passage[] {
  return splitPassages(readFileSync(new URL("../policy.md", import.meta.url), "utf8"));
}
