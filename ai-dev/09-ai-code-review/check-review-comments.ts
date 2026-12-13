// Run each comment as a probe, twice: once with the UTC time zone (like a server), once with Vietnam time.
// Run: node check-review-comments.ts
import { execFileSync } from "node:child_process";

import { REVIEW_COMMENTS } from "./src/review-comments.ts";

// Child mode: run the probes in the current process and print the result as JSON (the time zone comes from the process's TZ variable).
if (process.argv[2] === "--con") {
  console.log(JSON.stringify(REVIEW_COMMENTS.map((nx) => (nx.check ? nx.check() : null))));
  process.exit(0);
}

// Node reads the time zone at startup, so to change it you must run a new process with a different TZ variable.
const run = (tz: string): (boolean | null)[] =>
  JSON.parse(execFileSync(process.execPath, [import.meta.filename, "--con"], { env: { ...process.env, TZ: tz }, encoding: "utf8" }));

const utcResult = run("UTC");
const vnResult = run("Asia/Ho_Chi_Minh");

for (const [i, nx] of REVIEW_COMMENTS.entries()) {
  const utc = utcResult[i];
  const vn = vnResult[i];
  const verdict = utc === null ? "an opinion about style, not checked by running it" : utc || vn ? "CONFIRMED: the comment is right" : "NOT REPRODUCED: the comment is wrong";
  console.log(`#${nx.id} ${verdict}${utc !== vn && utc !== null ? ` (UTC: ${utc}, VN time: ${vn})` : ""}\n   "${nx.text.slice(0, 90)}${nx.text.length > 90 ? "…" : ""}"`);
}
