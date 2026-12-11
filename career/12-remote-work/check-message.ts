// Check whether a message that asks for work can be read "later": the receiver may read it a few hours later, in another time zone,
// and still be able to act without asking back. It only checks that each part is present, with keywords, not the content.
// Run: node check-message.ts bad-message.txt
import { readFileSync } from "node:fs";
import { pathToFileURL } from "node:url";

export type Result = { name: string; passed: boolean; advice: string };

// Asking for permission before saying the task ("anh rảnh chưa ạ", "có đó không"): the other person must answer one round before knowing what you need.
const ASKS_PERMISSION = /rảnh chưa|có đó không|có đây không|bận không|hỏi (chút|một chút|cái này) được không/iu;
// A sentence that only greets or says "I have something" without saying what: it does not count as the need.
const VAGUE_SENTENCE = /rảnh chưa|có đó không|có đây không|bận không|có (một )?(chút )?việc|có chuyện|có cái này/iu;

// An absolute time: "15:00", "15h", "3pm"... together with a way to say the time zone.
const TIME = /\b(\d{1,2}:\d{2}|\d{1,2}h\d{0,2}|\d{1,2}\s?(am|pm))\b/iu;
const TIME_ZONE = /(giờ việt nam|giờ vn|utc\s?[+-]?\d|gmt\s?[+-]?\d|\bict\b)/iu;
const VAGUE_TIME = /\b(chiều nay|sáng nay|tối nay|mai|lát nữa|sớm|sớm nhất|cuối ngày|cuối tuần)\b/iu;

export function checkMessage(content: string): Result[] {
  const text = content.trim();
  const sentences = text.split(/(?<=[.?!])\s+/u);
  return [
    {
      name: "Does not ask for permission first",
      passed: !ASKS_PERMISSION.test(text),
      advice: "Asking 'are you free' before saying the task: the other person must answer one round before knowing what you need. Say the task in the same message.",
    },
    {
      name: "Has context you can click",
      passed: /https?:\/\/\S+|#\d+/u.test(text),
      advice: "A link or an id (pull request, issue, log) is missing: the reader does not know where to look.",
    },
    {
      name: "Says clearly what is needed",
      passed: sentences.filter((sentence) => !VAGUE_SENTENCE.test(sentence)).some((sentence) => /\?|(?<!\p{L})nhờ(?!\p{L})|(?<!\p{L})cần (anh|chị)(?!\p{L})/iu.test(sentence)),
      advice: "There is no concrete question or request.",
    },
    {
      name: "A deadline with a time and a time zone",
      passed: TIME.test(text) && TIME_ZONE.test(text),
      advice: VAGUE_TIME.test(text)
        ? "The deadline is said as 'this afternoon', 'tomorrow'...: for a person in another time zone, when is 'this afternoon'? Write a specific time and the time zone."
        : "The deadline is missing, or there is a time without a time zone.",
    },
    {
      name: "Says what you do while waiting",
      passed: /trong lúc chờ|nếu (đến|tới|quá) .{0,40}(chưa|không) .{0,40}(thì|em sẽ)/iu.test(text) || /em (sẽ )?(làm tiếp|làm trước)/iu.test(text),
      advice: "It does not say what you do while waiting and what you do if the deadline passes without an answer: you will sit and wait, and the other person feels pressure.",
    },
  ];
}

function runCommand(args: string[]): void {
  const file = args[0];
  if (!file) throw new Error("A file name is needed, for example: node check-message.ts bad-message.txt");
  const results = checkMessage(readFileSync(file, "utf8"));
  const passed = results.filter((r) => r.passed).length;
  console.log(`${file}: ${passed}/${results.length} parts`);
  for (const r of results) console.log(`  ${r.passed ? "✓" : "✗"} ${r.name}${r.passed ? "" : `\n      ${r.advice}`}`);
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) runCommand(process.argv.slice(2));
