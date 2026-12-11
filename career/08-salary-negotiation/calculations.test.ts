import assert from "node:assert/strict";
import { test } from "node:test";

import { countDays, checkOffer, type OfferLetter } from "./check-offer.ts";
import { estimatedTakeHome, firstYearTotal } from "./compare-offers.ts";

const sampleOffer: OfferLetter = {
  company: "A", position: "Junior", requiredLevel: "college-or-higher", grossOfficialSalary: 10_000_000,
  probation: { from: "2026-12-01", to: "2027-01-29", salaryPercent: 85 },
  insuranceSalary: 10_000_000, month13: 0, salaryReviewDate: "2027-06-01",
};

test("counts both the first day and the last day", () => {
  assert.equal(countDays("2026-12-01", "2026-12-01"), 1);
  assert.equal(countDays("2026-12-01", "2027-01-31"), 62);
  assert.equal(countDays("2026-12-01", "2027-01-29"), 60);
});

test("probation of exactly 60 days and 85% does not break the law", () => {
  assert.deepEqual(checkOffer(sampleOffer).filter((item) => item.kind === "law"), []);
});

test("probation of 61 days or a probation salary of 84% is flagged", () => {
  assert.equal(checkOffer({ ...sampleOffer, probation: { ...sampleOffer.probation, to: "2027-01-30" } }).filter((m) => m.kind === "law").length, 1);
  assert.equal(checkOffer({ ...sampleOffer, probation: { ...sampleOffer.probation, salaryPercent: 84 } }).filter((m) => m.kind === "law").length, 1);
});

test("items missing from the letter are listed to ask about", () => {
  const asks = checkOffer({ ...sampleOffer, insuranceSalary: null, month13: null }).filter((m) => m.kind === "ask");
  assert.equal(asks.length, 2);
});

test("first year total: 2 probation months at 85% and 10 months at full salary", () => {
  assert.equal(firstYearTotal({ name: "x", officialSalary: 10_000_000, probationPercent: 85, probationMonths: 2 }), 117_000_000);
});

test("take-home subtracts 10.5% insurance; a salary that is too high is refused", () => {
  assert.equal(estimatedTakeHome(10_000_000), 8_950_000);
  assert.throws(() => estimatedTakeHome(30_000_000), /outside the scope/);
});
