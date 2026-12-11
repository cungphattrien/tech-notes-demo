import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { forecast, checkReport, REPORT_NOW_THRESHOLD } from "./progress.ts";
import { slipFactors, finishDate, percentile, weekdayOf, onTimeRate, estimate, type Task } from "./estimate.ts";

const history = JSON.parse(readFileSync("history.json", "utf8")) as Task[];

test("slip factors of the sample history: 8 values, from 0.75 to 1.83", () => {
  const factors = slipFactors(history);
  assert.equal(factors.length, 8);
  assert.equal(Math.min(...factors), 0.75);
  assert.equal(Number(Math.max(...factors).toFixed(2)), 1.83);
});

test("percentile nearest-rank: p50 of 1..4 is 2, p80 of 1..10 is 8, p100 is the largest value", () => {
  assert.equal(percentile([4, 1, 3, 2], 0.5), 2);
  assert.equal(percentile([1, 2, 3, 4, 5, 6, 7, 8, 9, 10], 0.8), 8);
  assert.equal(percentile([3, 9, 1], 1), 9);
});

test("percentile throws when there is no data and does not change the original array", () => {
  assert.throws(() => percentile([], 0.5), /At least one value/);
  const original = [3, 1, 2];
  percentile(original, 0.5);
  assert.deepEqual(original, [3, 1, 2]);
});

test("only 1 of the 8 tasks finished on time or earlier", () => {
  assert.equal(onTimeRate(history), 1 / 8);
});

test("estimate: sum 11 hours, usual 14.7 hours, safe 19.3 hours", () => {
  const result = estimate([{ name: "a", hours: 1.5 }, { name: "b", hours: 3 }, { name: "c", hours: 3 }, { name: "d", hours: 2 }, { name: "e", hours: 1.5 }], history);
  assert.equal(result.sumHours, 11);
  assert.equal(result.usualHours.toFixed(1), "14.7");
  assert.equal(result.safeHours.toFixed(1), "19.3");
});

test("weekdayOf: 14/12/2026 is a Monday", () => {
  assert.equal(weekdayOf("2026-12-14"), "Monday");
  assert.equal(weekdayOf("2026-12-20"), "Sunday");
});

test("finishDate: 10 hours from Monday is Tuesday; 15 hours is Wednesday; 19.3 hours is Thursday", () => {
  assert.equal(finishDate("2026-12-14", 10), "2026-12-15");
  assert.equal(finishDate("2026-12-14", 15), "2026-12-16");
  assert.equal(finishDate("2026-12-14", 19.3), "2026-12-17");
});

test("finishDate skips the weekend: 3 days of work starting on Thursday finish on the next Monday", () => {
  assert.equal(finishDate("2026-12-17", 15), "2026-12-21");
});

test("finishDate: starting on Saturday counts from Monday; a very small task still takes one day", () => {
  assert.equal(finishDate("2026-12-19", 1), "2026-12-21");
  assert.equal(finishDate("2026-12-14", 0.5), "2026-12-14");
});

test("forecast: 24% off does not report, exactly 25% reports", () => {
  assert.equal(REPORT_NOW_THRESHOLD, 0.25);
  assert.equal(forecast({ originalEstimate: 10, spent: 5, remaining: 7.4 }).reportNow, false);
  assert.equal(forecast({ originalEstimate: 10, spent: 5, remaining: 7.5 }).reportNow, true);
});

test("forecast with the numbers of Minh: end of Monday no report (+15%), end of Tuesday report (+80%)", () => {
  assert.deepEqual(forecast({ originalEstimate: 10, spent: 5, remaining: 6.5 }), { expectedHours: 11.5, slipPercent: 15, reportNow: false });
  assert.deepEqual(forecast({ originalEstimate: 10, spent: 10, remaining: 8 }), { expectedHours: 18, slipPercent: 80, reportNow: true });
});

test("forecast: working faster than expected gives a negative slip and no report", () => {
  assert.deepEqual(forecast({ originalEstimate: 10, spent: 4, remaining: 4 }), { expectedHours: 8, slipPercent: -20, reportNow: false });
});

test("checkReport: the bad report passes 1/5, the good report passes 5/5", () => {
  const passed = (f: string) => checkReport(readFileSync(f, "utf8")).filter((r) => r.passed).length;
  assert.equal(passed("bad-report.txt"), 1);
  assert.equal(passed("good-report.txt"), 5);
});

test("'almost done' is not a date; 'expected' must come with a real date mark", () => {
  const passed = (s: string) => checkReport(s).find((r) => r.name.startsWith("Expected"))!.passed;
  assert.equal(passed("Em dự kiến sắp xong rồi ạ."), false);
  assert.equal(passed("Em dự kiến xong vào thứ năm."), true);
  assert.equal(passed("Em dự kiến xong vào 17/12."), true);
});

test("saying clearly 'nothing is blocking' also counts as having talked about blockers", () => {
  const result = checkReport("Hiện không có gì vướng.").find((r) => r.name.startsWith("Where"))!;
  assert.equal(result.passed, true);
});

test("known limit: a message with all the keywords but no meaning still passes all five parts", () => {
  const hollow = "đã xong gì đó. đang làm gì đó. vướng gì đó. dự kiến xong vào thứ hai. sẽ báo lại.";
  assert.equal(checkReport(hollow).every((r) => r.passed), true);
});
