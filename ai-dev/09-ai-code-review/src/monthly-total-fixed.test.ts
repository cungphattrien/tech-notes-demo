import assert from "node:assert/strict";
import { test } from "node:test";

import type { Entry } from "./monthly-total.ts";
import { totalByMonth } from "./monthly-total-fixed.ts";

const entry = (at: string, amount: number): Entry => ({ at, amount, note: "x" });

test("month boundary in Vietnam time, whatever time zone the machine runs in", () => {
  // Run this file twice: TZ=UTC and TZ=Asia/Ho_Chi_Minh. Both must give the same result.
  const entries = [
    entry("2026-12-01T06:30:00+07:00", 29_000), // December (23:30 on 30/11 in UTC)
    entry("2026-11-30T23:59:59+07:00", 10_000), // still November
    entry("2026-12-31T23:59:59+07:00", 5_000), // still December
    entry("2027-01-01T00:00:00+07:00", 7_000), // January of the next year
  ];
  assert.equal(totalByMonth(entries, "2026-12"), 34_000);
  assert.equal(totalByMonth(entries, "2026-11"), 10_000);
  assert.equal(totalByMonth(entries, "2027-01"), 7_000);
});

test("does not change the order of the caller's array", () => {
  const entries = [entry("2026-12-02T10:00:00+07:00", 1), entry("2026-12-01T10:00:00+07:00", 1)];
  const before = entries.map((k) => k.at);
  totalByMonth(entries, "2026-12");
  assert.deepEqual(entries.map((k) => k.at), before);
});

test("a badly formatted month throws, a month with no entries returns 0", () => {
  for (const wrong of ["2026-13", "2026-00", "2026-1", "12/2026", ""]) assert.throws(() => totalByMonth([], wrong), RangeError, wrong);
  assert.equal(totalByMonth([], "2026-12"), 0);
});
