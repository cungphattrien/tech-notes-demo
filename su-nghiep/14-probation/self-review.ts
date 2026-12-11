// Prepare the self-review at the end of probation with evidence, not with feelings. Two jobs:
// 1) `statistics`: from the work notes, how much evidence each skill has, good or not good, and which skill has no evidence at all.
// 2) `checkSelfReview`: whether a self-review has all five parts and has evidence attached.
// All the data about Minh is illustrative. Run: node self-review.ts stats   |   node self-review.ts check <file>
import { readFileSync } from "node:fs";

export type WorkNote = { week: number; task: string; skills: string[]; evidence: string; outcome: "good" | "not-good" };

/** The seven skills of a junior that the team of Minh (illustrative) says it will look at. Your team will have a different list. */
export const SKILLS: Record<string, string> = {
  "write-code": "Writing code",
  "testing": "Writing tests",
  "read-legacy-code": "Reading old code",
  "communication": "Communicating by message",
  "estimation": "Estimating and reporting progress",
  "learn-fast": "Taking feedback and fixing",
  "review": "Reviewing the code of others",
};

export type StatRow = { skill: string; name: string; good: number; notGood: number; weeks: number[] };

export function statistics(notes: WorkNote[]): StatRow[] {
  return Object.entries(SKILLS).map(([code, name]) => {
    const related = notes.filter((n) => n.skills.includes(code));
    return {
      skill: code,
      name,
      good: related.filter((n) => n.outcome === "good").length,
      notGood: related.filter((n) => n.outcome === "not-good").length,
      weeks: [...new Set(related.map((n) => n.week))].sort((a, b) => a - b),
    };
  });
}

export type Result = { name: string; passed: boolean; advice: string };

// The \b of JavaScript does not treat accented letters as letters, so word boundaries are checked with \p{L}. The self-reviews are in Vietnamese, so the keywords are too.
const word = (pattern: string) => new RegExp(String.raw`(?<!\p{L})(${pattern})(?!\p{L})`, "iu");
const EVIDENCE = /(PR #\d+|#\d+|https?:\/\/\S+|\d{1,2}\/\d{1,2}|\d+ (giờ|test|ngày|tuần|lần|dòng|PR))/iu;
const EMPTY_ADJECTIVES = word("tốt|chăm chỉ|nhiệt tình|nhanh|giỏi|ổn|đạt yêu cầu|cố gắng");

const section = (text: string, heading: string): string => {
  const m = new RegExp(String.raw`^\s*#{1,3}\s*${heading}[^\n]*\n([\s\S]*?)(?=^\s*#{1,3}\s|(?![\s\S]))`, "imu").exec(text);
  return m ? m[1]!.trim() : "";
};

export function checkSelfReview(text: string): Result[] {
  const done = section(text, "Đã làm được");
  const notGood = section(text, "Chưa tốt");
  const feedback = section(text, "Phản hồi");
  const need = section(text, "Mình cần");
  const goal = section(text, "Mục tiêu");
  const doneSentences = done.split(/(?<=[.!?])\s+|\n+/u).filter((s) => s.trim().length > 15);
  const withoutEvidence = doneSentences.filter((s) => !EVIDENCE.test(s));
  const empty = (done + " " + notGood).split(/(?<=[.!?])\s+|\n+/u).filter((s) => EMPTY_ADJECTIVES.test(s) && !EVIDENCE.test(s));
  return [
    { name: "The part 'Đã làm được' has evidence (PR, number, date) in every point", passed: doneSentences.length >= 2 && withoutEvidence.length === 0, advice: doneSentences.length < 2 ? "The part 'Đã làm được' is missing or has only one point." : `${withoutEvidence.length} points have no evidence, for example: "${withoutEvidence[0]?.slice(0, 70)}".` },
    { name: "Has a part 'Chưa tốt' that says one thing plainly", passed: notGood.length > 30, advice: "There is no part 'Chưa tốt', or it is too short; a self-review with only strengths is usually not believable." },
    { name: "Has feedback received from other people", passed: feedback.length > 30, advice: "There is no part 'Phản hồi đã nhận'; a self-review should have the voice of others, even if only one sentence." },
    { name: "Says clearly what you need from the team", passed: need.length > 20, advice: "There is no part 'Mình cần'; the reader does not know how they can help you." },
    { name: "The goal for the next 90 days has a number or a date", passed: goal.length > 20 && /\d/.test(goal), advice: "The goal is missing, or has no number or date to know when it is done." },
    { name: "Does not use empty adjectives (good, hardworking, fast...) without evidence", passed: empty.length === 0, advice: `${empty.length} sentences use empty adjectives, for example: "${empty[0]?.slice(0, 70)}".` },
  ];
}

if (process.argv[1]?.endsWith("self-review.ts")) {
  const [command, file] = process.argv.slice(2);
  if (command === "stats") {
    const notes = JSON.parse(readFileSync("work-notes.json", "utf8")) as WorkNote[];
    console.log(`${notes.length} notes in ${Math.max(...notes.map((n) => n.week))} weeks`);
    for (const row of statistics(notes)) {
      const n = row.good + row.notGood;
      console.log(n === 0 ? `  ${row.name}: NO EVIDENCE AT ALL` : `  ${row.name}: ${n} pieces of evidence (${row.good} good, ${row.notGood} not good), weeks ${row.weeks.join(", ")}`);
    }
  } else if (command === "check" && file) {
    const results = checkSelfReview(readFileSync(file, "utf8"));
    console.log(`${file}: ${results.filter((r) => r.passed).length}/${results.length}`);
    for (const r of results) console.log(`  ${r.passed ? "✓" : "✗"} ${r.name}${r.passed ? "" : `\n      ${r.advice}`}`);
  } else throw new Error("Usage: node self-review.ts stats  |  node self-review.ts check <file>");
}
