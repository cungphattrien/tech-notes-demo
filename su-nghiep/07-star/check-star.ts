// Score an answer written in STAR. Reads a Markdown file with four sections "## Tình huống", "## Nhiệm vụ", "## Hành động", "## Kết quả".
// Usage: node check-star.ts answer-before.md
import { readFileSync } from "node:fs";

const SECTIONS = ["Tình huống", "Nhiệm vụ", "Hành động", "Kết quả"] as const; // the headings used in the Vietnamese answer files
const LABEL = { "Tình huống": "Situation", "Nhiệm vụ": "Task", "Hành động": "Action", "Kết quả": "Result" } as const; // English names for the output
const WORDS_PER_MINUTE = 130; // speaking speed I picked to estimate; time yourself reading a paragraph aloud to replace it with your own number
const GOOD_TIME = [60, 120]; // seconds: the range I set for a behavioral answer

const file = process.argv[2];
if (!file) throw new Error("A file name is needed, for example: node check-star.ts answer-before.md");
const content = readFileSync(file, "utf8").normalize("NFC");

const count = (text: string) => (text.match(/[\p{L}\p{N}]+/gu) ?? []).length;
// Split the file into parts: each line "## Section name" opens a part, the lines after it belong to that part.
const parts: Record<string, string> = Object.fromEntries(SECTIONS.map((name) => [name, ""]));
let current = "";
for (const line of content.split("\n")) {
  const heading = /^##\s+(.+?)\s*$/.exec(line);
  if (heading) current = heading[1];
  else if (current in parts) parts[current] += `${line}\n`;
}

const wordCount = Object.fromEntries(SECTIONS.map((name) => [name, count(parts[name])]));
const total = SECTIONS.reduce((t, name) => t + wordCount[name], 0);
const seconds = Math.round((total / WORDS_PER_MINUTE) * 60);
const share = (name: (typeof SECTIONS)[number]) => Math.round((wordCount[name] / total) * 100);

console.log(`${file}: ${total} words, about ${seconds} seconds at ${WORDS_PER_MINUTE} words/minute`);
for (const name of SECTIONS) console.log(`  ${LABEL[name].padEnd(10)} ${String(wordCount[name]).padStart(3)} words  ${String(share(name)).padStart(3)}%`);

// "chúng em", "bọn em", "nhóm em": talking about the whole team. "em" alone: talking about yourself.
const TEAM = /(chúng em|bọn em|nhóm em)/giu;
const action = parts["Hành động"].toLowerCase();
const teamCount = (action.match(TEAM) ?? []).length;
const selfCount = (action.replace(TEAM, " ").match(/(?<![\p{L}])em(?![\p{L}])/gu) ?? []).length;

const warnings: string[] = [];
for (const name of SECTIONS) if (wordCount[name] === 0) warnings.push(`Missing section "${LABEL[name]}".`);
if (seconds < GOOD_TIME[0] || seconds > GOOD_TIME[1]) warnings.push(`Duration ${seconds} seconds, it should be about ${GOOD_TIME[0]}–${GOOD_TIME[1]} seconds.`);
if (share("Tình huống") + share("Nhiệm vụ") > 30) warnings.push(`Situation and task take ${share("Tình huống") + share("Nhiệm vụ")}% of the answer, it should be under 30%.`);
if (share("Hành động") < 45) warnings.push(`Action takes only ${share("Hành động")}%, it should be at least 45%: the listener wants to know what you did.`);
if (!/\d/.test(parts["Kết quả"])) warnings.push("The result has no number.");
if (selfCount + teamCount > 0 && selfCount / (selfCount + teamCount) < 0.5) warnings.push(`In the action, you talk about the whole team ${teamCount} times and about yourself ${selfCount} times: the listener cannot tell what your part is.`);

console.log(warnings.length ? warnings.map((w) => `  ! ${w}`).join("\n") : "  No warnings.");
