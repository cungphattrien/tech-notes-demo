// Five fake form submissions, to see how the robot filter (the hidden "website" field and the fill-in time) decides.
// Run: node try-robot.ts
import { emailProblem, looksAutomated, signupSource } from "./src/newsletter.ts";

const NOW = 1_700_000_000_000; // a fixed point in time so the result is repeatable

const ATTEMPTS: { name: string; email: string; website: string; started: string; source: string }[] = [
  { name: "real person, filled in after 8 seconds", email: "an@example.com", website: "", started: String(NOW - 8000), source: "/bai-viet/lam-blog-ca-nhan-0d" },
  { name: "robot fills the hidden field", email: "spam@example.com", website: "http://quang-cao.example", started: String(NOW - 8000), source: "/" },
  { name: "robot submits after 40 ms", email: "spam2@example.com", website: "", started: String(NOW - 40), source: "/" },
  { name: "person who blocks JavaScript (no timestamp)", email: "binh@example.com", website: "", started: "", source: "/lo-trinh" },
  { name: "email without a domain", email: "chi@", website: "", started: String(NOW - 8000), source: "/" },
];

for (const attempt of ATTEMPTS) {
  const emailError = emailProblem(attempt.email);
  const isMachine = looksAutomated({ honeypot: attempt.website, startedAt: attempt.started, now: NOW });
  const result = emailError ? `error shown to the user: ${emailError}` : isMachine ? "accepted as normal but NOT saved" : "saved to the database";
  console.log(`${attempt.name.padEnd(46)} -> ${result}  (source: ${JSON.stringify(signupSource(attempt.source))})`);
}
console.log("\nUnknown source dropped:", JSON.stringify(signupSource("https://kẻ-xấu.example/?x=<script>")));
