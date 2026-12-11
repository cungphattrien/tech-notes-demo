// Score a message that asks for feedback before sending it. Run: node check-request.ts bad-request.txt
import { readFileSync } from "node:fs";

import { checkRequest } from "./src/check-request.ts";

const file = process.argv[2];
if (!file) throw new Error("A file name is needed, for example: node check-request.ts good-request.txt");
const results = checkRequest(readFileSync(file, "utf8"));
console.log(`${file}: ${results.filter((r) => r.passed).length}/${results.length} parts`);
for (const { check, passed } of results) console.log(`  ${passed ? "✓" : "✗"} ${check}`);
