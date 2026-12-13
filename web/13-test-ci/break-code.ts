// "Deliberately breaking the code" (manual mutation testing): change src/newsletter.ts in one small place, run the test suite, and see whether any test goes red.
// Run: node break-code.ts src/newsletter.skeleton.test.ts   or   node break-code.ts src/newsletter.test.ts
// A red test = the bug is caught (good). A test that stays green = the bug slipped past that test suite.
import { spawnSync } from "node:child_process";
import { readFileSync, writeFileSync } from "node:fs";

const FILE = "src/newsletter.ts";
const ORIGINAL = readFileSync(FILE, "utf8");

const BUGS: { description: string; find: string; replacement: string }[] = [
  { description: "remove .toLowerCase() when normalizing the email", find: "value.trim().toLowerCase()", replacement: "value.trim()" },
  { description: "remove .trim() when normalizing the email", find: "value.trim().toLowerCase()", replacement: "value.toLowerCase()" },
  { description: "an email of exactly 254 characters is treated as invalid (> becomes >=)", find: "email.length > MAX_EMAIL_LENGTH", replacement: "email.length >= MAX_EMAIL_LENGTH" },
  { description: "allow two @ signs in the email", find: "/^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$/", replacement: "/^[^\\s]+@[^@\\s]+\\.[^@\\s]+$/" },
  { description: "a trap field with only whitespace is treated as a robot", find: "if (honeypot.trim()) return true;", replacement: "if (honeypot) return true;" },
  { description: "exactly 1.5 seconds is treated as a robot (< becomes <=)", find: "elapsed < MIN_FILL_MS", replacement: "elapsed <= MIN_FILL_MS" },
  { description: "a skewed clock (a timestamp in the future) is treated as a robot", find: "elapsed >= 0 && elapsed", replacement: "elapsed" },
  { description: "a timestamp of 0 or negative is no longer ignored", find: "!Number.isFinite(started) || started <= 0", replacement: "!Number.isFinite(started)" },
  { description: "the sign-up source is no longer cut at 120 characters", find: "value.slice(0, 120)", replacement: "value" },
  { description: "the sign-up source accepts addresses outside the site too (remove ^)", find: "/^\\/[\\w\\-/]*$/", replacement: "/\\/[\\w\\-/]*$/" },
];

const run = (testFile: string) =>
  spawnSync(process.execPath, ["node_modules/vitest/vitest.mjs", "run", testFile], { encoding: "utf8" });

const testFile = process.argv[2];
if (!testFile) throw new Error("A test file name is required, for example: node break-code.ts src/newsletter.test.ts");

const baseline = run(testFile);
if (baseline.status !== 0) throw new Error("The test suite must be green on the original code first:\n" + baseline.stdout);

let slipped = 0;
try {
  for (const { description, find, replacement } of BUGS) {
    if (!ORIGINAL.includes(find)) throw new Error(`Cannot find the part to change: ${find}`);
    writeFileSync(FILE, ORIGINAL.replace(find, () => replacement));
    const res = run(testFile);
    const caught = res.status !== 0;
    if (!caught) slipped++;
    console.log(`${caught ? "CAUGHT   " : "SLIPPED  "} ${description}`);
  }
} finally {
  writeFileSync(FILE, ORIGINAL); // always put the code back as it was
}
console.log(`\n${testFile}: ${BUGS.length - slipped}/${BUGS.length} bugs caught, ${slipped} slipped through.`);
