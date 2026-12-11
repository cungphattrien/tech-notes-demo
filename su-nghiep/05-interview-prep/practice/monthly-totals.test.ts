// Run: node practice/monthly-totals.test.ts   (Node.js 22.18+, nothing to install)
import assert from "node:assert/strict";
import { test } from "node:test";

import { totalsByMonth } from "./monthly-totals.ts";

test("an empty list has no month at all", () => {
  assert.deepEqual(totalsByMonth([]), []);
});

test("adds the expenses of the same month, newest month first", () => {
  const result = totalsByMonth([
    { date: "2026-10-30", amount: 50000 },
    { date: "2026-11-03", amount: 35000 },
    { date: "2026-11-15", amount: 32000 },
  ]);
  assert.deepEqual(result, [
    { month: "2026-11", total: 67000 },
    { month: "2026-10", total: 50000 },
  ]);
});

test("December of the previous year comes after January of the next year", () => {
  const result = totalsByMonth([
    { date: "2025-12-31", amount: 10000 },
    { date: "2026-01-01", amount: 20000 },
  ]);
  assert.deepEqual(result.map((row) => row.month), ["2026-01", "2025-12"]);
});
