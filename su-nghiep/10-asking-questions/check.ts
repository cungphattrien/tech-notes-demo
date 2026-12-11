// Score a question message before sending it. Run: node check.ts bad-question.txt
import { readFileSync } from "node:fs";

import { checkQuestion } from "./src/check-question.ts";

const file = process.argv[2];
if (!file) throw new Error("A file name is needed, for example: node check.ts good-question.txt");
const results = checkQuestion(readFileSync(file, "utf8"));
console.log(`${file}: ${results.filter((r) => r.passed).length}/${results.length} parts`);
for (const { check, passed } of results) console.log(`  ${passed ? "✓" : "✗"} ${check}`);
