// Read a job offer letter (JSON) and check two legal articles and a few items you should ask about.
// Run: node check-offer.ts offer-letter.json
// The first two rules follow the 2019 Labor Code: Article 25 (probation at most 60 days for jobs that need a college degree or higher)
// and Article 26 (probation salary at least 85% of the salary of that job). The "should ask" items are a checklist I made, not law.
import { readFileSync } from "node:fs";

export type OfferLetter = {
  company: string;
  position: string;
  requiredLevel: "college-or-higher" | "other";
  grossOfficialSalary: number | null;
  probation: { from: string; to: string; salaryPercent: number };
  insuranceSalary: number | null;
  month13: number | null;
  salaryReviewDate: string | null;
};

export const MAX_PROBATION_DAYS = 60;
export const MIN_PROBATION_SALARY_PERCENT = 85;

// Count both the first day and the last day: from 01/12 to 31/01 is 62 days.
export function countDays(from: string, to: string): number {
  return Math.round((Date.parse(to) - Date.parse(from)) / 86_400_000) + 1;
}

export type CheckResult = { kind: "law" | "ask" | "ok"; message: string };

export function checkOffer(offer: OfferLetter): CheckResult[] {
  const results: CheckResult[] = [];
  const days = countDays(offer.probation.from, offer.probation.to);

  if (offer.requiredLevel === "college-or-higher") {
    results.push(days > MAX_PROBATION_DAYS
      ? { kind: "law", message: `Probation is ${days} days (${offer.probation.from} to ${offer.probation.to}), over the ${MAX_PROBATION_DAYS} days of Article 25. Ask about the end date.` }
      : { kind: "ok", message: `Probation is ${days} days, within the limit of ${MAX_PROBATION_DAYS} days.` });
  }
  results.push(offer.probation.salaryPercent < MIN_PROBATION_SALARY_PERCENT
    ? { kind: "law", message: `Probation salary is ${offer.probation.salaryPercent}%, lower than the minimum ${MIN_PROBATION_SALARY_PERCENT}% of Article 26.` }
    : { kind: "ok", message: `Probation salary is ${offer.probation.salaryPercent}%, not lower than ${MIN_PROBATION_SALARY_PERCENT}%.` });

  if (offer.grossOfficialSalary === null) results.push({ kind: "ask", message: "The letter does not state the official salary." });
  if (offer.insuranceSalary === null) results.push({ kind: "ask", message: "The letter does not say the salary used to pay insurance: ask whether it equals the salary in the contract." });
  if (offer.month13 === null) results.push({ kind: "ask", message: "The letter does not say whether there is a 13th month salary or a year-end bonus." });
  if (offer.salaryReviewDate === null) results.push({ kind: "ask", message: "The letter does not say when the salary will be reviewed." });
  return results;
}

if (import.meta.main) {
  const file = process.argv[2];
  if (!file) throw new Error("Usage: node check-offer.ts <offer-letter-file.json>");
  const offer: OfferLetter = JSON.parse(readFileSync(file, "utf8"));
  console.log(`${offer.company} — ${offer.position}`);
  const mark = { law: "✗ LAW   ", ask: "? ASK   ", ok: "✓ OK    " };
  for (const item of checkOffer(offer)) console.log(`${mark[item.kind]} ${item.message}`);
}
