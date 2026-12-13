// Counts views with rules, then says clearly how many each rule rejected. Run: node run.ts
import { countViews } from "./src/count-views.ts";
import { PUBLISHED_POSTS, generateDayOfTraffic } from "./src/events.ts";
import { totalsSince, vnToday } from "./src/views.ts";

const events = generateDayOfTraffic();
const day = vnToday(new Date("2026-11-18T03:00:00Z"));
const res = countViews(events, PUBLISHED_POSTS, day);

const pageOpens = events.filter((s) => s.kind === "page-open").length;
console.log(`On day ${day}: ${pageOpens} page opens and ${events.length - pageOpens} direct calls to the server.\n`);
console.log("Views rejected, by rule:");
for (const [reason, count] of res.rejected) console.log(`  ${String(count).padStart(3)}  ${reason}`);

const total = res.table.reduce((t, d) => t + d.views, 0);
console.log(`\nViews recorded: ${total}`);

// The number of "real readers" counted as distinct (person, post) pairs who stayed for 5 seconds or more.
const readerPostPairs = new Set(events.flatMap((s) => (s.kind === "page-open" && s.reader >= 1 && s.reader <= 90 && s.realPage && s.secondsStayed >= 5 ? [`${s.reader}|${s.slug}`] : [])));
console.log(`Real (person, post) pairs that were read: ${readerPostPairs.size}  -> overcounted by ${total - readerPostPairs.size} because one person opened the same post in two tabs`);

console.log("\nMost read:");
for (const [slug, views] of totalsSince(res.table, day)) console.log(`  ${String(views).padStart(3)}  ${slug}`);
console.log(`\nThe table stores ${res.table.length} rows, each row has only: ${Object.keys(res.table[0]).join(", ")}`);
