import assert from "node:assert/strict";
import { test } from "node:test";

import { runChecks, type Check } from "./check-setup.ts";
import { countWorkingDays, printMap, isWorkingDay, dayNumber } from "./timeline.ts";

test("day number N: day 1 is the start date, day 60 is the end of probation", () => {
  assert.equal(dayNumber("2026-12-01", 1), "2026-12-01");
  assert.equal(dayNumber("2026-12-01", 31), "2026-12-31");
  assert.equal(dayNumber("2026-12-01", 60), "2027-01-29");
});

test("Saturday, Sunday and 01/01 are not working days", () => {
  assert.equal(isWorkingDay("2026-12-05"), false); // Saturday
  assert.equal(isWorkingDay("2026-12-06"), false); // Sunday
  assert.equal(isWorkingDay("2027-01-01"), false); // New Year's Day, which falls on a Friday
  assert.equal(isWorkingDay("2026-12-07"), true); // Monday
});

test("60 calendar days from 01/12/2026 have only 43 working days", () => {
  assert.equal(countWorkingDays("2026-12-01", "2027-01-29"), 43);
});

test("a full week (Monday to Sunday) has 5 working days", () => {
  assert.equal(countWorkingDays("2026-12-07", "2026-12-13"), 5);
});

test("a milestone that falls on the weekend is marked to be moved", () => {
  const lines = printMap("2026-12-01", "2027-01-29", [{ day: 5, task: "try" }]);
  assert.match(lines[0], /Saturday/);
  assert.match(lines[0], /not a working day/);
});

test("runChecks attaches the hint to a failed item and does not throw when a check fails", () => {
  const checks: Check[] = [
    { name: "passes", run: () => true, hint: "not used" },
    { name: "does not pass", run: () => false, hint: "do this" },
  ];
  assert.deepEqual(runChecks(checks), [{ mark: "✓", name: "passes" }, { mark: "✗", name: "does not pass", hint: "do this" }]);
});
