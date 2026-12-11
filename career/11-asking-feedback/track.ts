// Print the status of the tasks after the feedback. Run: node track.ts feedback-log.txt 2026-12-16   (the date is yyyy-mm-dd, leave it out to use today)
import { readFileSync } from "node:fs";

import { readLog, summarize } from "./src/track.ts";

const file = process.argv[2];
if (!file) throw new Error("A file name is needed, for example: node track.ts feedback-log.txt 2026-12-16");
const today = process.argv[3] ?? new Date().toISOString().slice(0, 10);
const tasks = readLog(readFileSync(file, "utf8"));

console.log(`Date ${today}: ${tasks.length} tasks`);
for (const [group, list] of summarize(tasks, today)) {
  if (list.length === 0) continue;
  console.log(`\n${group} (${list.length})`);
  for (const t of list) console.log(`  - ${t.description} (${t.from}, due ${t.due.split("-").reverse().join("/")})`);
}
