// "Break the code on purpose" (mutation testing by hand): each time change one small spot in bot.ts, then run one test file.
// A good test must go RED when the code is broken. If the test stays green, it does not protect the spot that was just changed.
// Usage: node mutate.ts src/weak-bot.test.ts
import { spawnSync } from "node:child_process";
import { cpSync, readFileSync, rmSync, writeFileSync } from "node:fs";

const testFile = process.argv[2];
if (!testFile) throw new Error("A test file name is required, for example: node mutate.ts src/bot.test.ts");

// Each item: the name, the original code in bot.ts, the broken code put in its place.
const MUTATIONS: [string, string, string][] = [
  ["the whole bot shares one book (bug from post 5)", "const user = ctx.from.id;", "const user = 0;"],
  ["mixes up seconds and milliseconds (bug from post 4)", 'timeUnit === "seconds" ? ctx.message.date * 1000 : ctx.message.date', "ctx.message.date"],
  ['"message:text" becomes "message": photos also reach the handler', 'bot.on("message:text"', 'bot.on("message"'],
  ["edited messages are also recorded again", 'bot.on("message:text"', 'bot.on(["message:text", "edited_message:text"]'],
  ["the bot no longer calls handleMessage", "await ctx.reply(handleMessage(ctx.message.text, at, book));", 'await ctx.reply("Saved");'],
];

const WORK_DIR = ".mutate"; // temporary copy of src/, deleted when done; the real bot.ts is never touched
const original = readFileSync("src/bot.ts", "utf8");
const run = () => spawnSync(process.execPath, ["--test", `${WORK_DIR}/${testFile.replace(/^src\//, "")}`], { encoding: "utf8" }).status === 0;

console.log(`Checking ${testFile}:`);
cpSync("src", WORK_DIR, { recursive: true });
console.log(`  intact code: ${run() ? "green (as expected)" : "RED, fix the test first"}`);
let caughtCount = 0;
for (const [name, from, to] of MUTATIONS) {
  if (!original.includes(from)) throw new Error(`The code to change was not found in bot.ts: ${from}`);
  writeFileSync(`${WORK_DIR}/bot.ts`, original.replace(from, to));
  const caught = !run();
  if (caught) caughtCount += 1;
  console.log(`  ${caught ? "caught  " : "MISSED  "} ${name}`);
}
rmSync(WORK_DIR, { recursive: true, force: true });
console.log(`  => caught ${caughtCount}/${MUTATIONS.length} breakages`);
