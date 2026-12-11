import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { checkSelfReview, statistics, type WorkNote } from "./self-review.ts";

const notes = JSON.parse(readFileSync("work-notes.json", "utf8")) as WorkNote[];
const passed = (results: ReturnType<typeof checkSelfReview>) => results.map((r) => r.passed);
const good = readFileSync("self-review-good.md", "utf8");

test("statistics: 12 notes in 8 weeks, split across seven skills", () => {
  assert.equal(notes.length, 12);
  assert.equal(Math.max(...notes.map((n) => n.week)), 8);
  assert.equal(statistics(notes).length, 7);
});

test("statistics: writing code has 4 pieces of evidence (3 good, 1 not good) in weeks 1, 2, 4, 7", () => {
  const row = statistics(notes).find((x) => x.skill === "write-code")!;
  assert.deepEqual([row.good, row.notGood, row.weeks], [3, 1, [1, 2, 4, 7]]);
});

test("statistics: estimation has 3 pieces of evidence, 2 of them not good", () => {
  const row = statistics(notes).find((x) => x.skill === "estimation")!;
  assert.deepEqual([row.good, row.notGood, row.weeks], [1, 2, [2, 4, 6]]);
});

test("statistics: reviewing the code of others has no evidence at all", () => {
  const row = statistics(notes).find((x) => x.skill === "review")!;
  assert.deepEqual([row.good, row.notGood, row.weeks], [0, 0, []]);
});

test("statistics: a week counts only once even if several notes have the same skill", () => {
  const many: WorkNote[] = [
    { week: 3, task: "a", skills: ["write-code"], evidence: "PR #1", outcome: "good" },
    { week: 3, task: "b", skills: ["write-code"], evidence: "PR #2", outcome: "good" },
  ];
  assert.deepEqual(statistics(many).find((x) => x.skill === "write-code")!.weeks, [3]);
});

test("the good self-review passes 6/6, the bad one passes 0/6", () => {
  assert.deepEqual(passed(checkSelfReview(good)), [true, true, true, true, true, true]);
  assert.deepEqual(passed(checkSelfReview(readFileSync("self-review-bad.md", "utf8"))), [false, false, false, false, false, false]);
});

test("removing the part 'Chưa tốt' fails the second criterion and only that one", () => {
  const removed = good.replace(/## Chưa tốt[\s\S]*?(?=## Phản hồi)/, "");
  assert.deepEqual(passed(checkSelfReview(removed)), [true, false, true, true, true, true]);
});

test("a goal without a number or a date does not pass", () => {
  const removed = good.replace(/## Mục tiêu 90 ngày tới[\s\S]*$/, "## Mục tiêu 90 ngày tới\nEm sẽ cải thiện việc ước lượng và học thêm về review.\n");
  assert.equal(checkSelfReview(removed)[4]!.passed, false);
});

test("the last part of the text (no heading after it) is still read completely", () => {
  assert.equal(checkSelfReview(good)[4]!.passed, true);
});

test("an empty adjective with evidence in the same sentence is accepted, without evidence it is flagged", () => {
  const withEvidence = good.replace("Em thêm trường ghi chú", "Em làm tốt việc thêm trường ghi chú");
  assert.equal(checkSelfReview(withEvidence)[5]!.passed, true);
  const without = good.replace("## Chưa tốt\n", "## Chưa tốt\nEm làm việc rất chăm chỉ.\n");
  assert.equal(checkSelfReview(without)[5]!.passed, false);
});

test("a point in 'Đã làm được' without evidence is pointed out with exactly that sentence", () => {
  const edited = good.replace("Em báo trễ task bộ lọc đơn vào cuối ngày thứ ba, ngày 15/12, thay vì chờ bị hỏi.", "Em báo trễ task bộ lọc đơn sớm thay vì chờ bị hỏi.");
  const r = checkSelfReview(edited)[0]!;
  assert.equal(r.passed, false);
  assert.match(r.advice, /1 points have no evidence.*báo trễ task bộ lọc đơn sớm/);
});

test("known limit: a text with all five parts and numbers but no meaning still passes all six criteria", () => {
  const hollow = "## Đã làm được\nEm làm gì đó ở PR #1.\nEm làm thêm gì đó ở PR #2.\n## Chưa tốt\nEm chưa làm tốt gì đó khoảng 3 lần.\n## Phản hồi đã nhận\nAnh nào đó nói em cần thêm 2 điều gì đó.\n## Mình cần\nEm cần nhiều thứ gì đó từ nhóm.\n## Mục tiêu\nEm sẽ làm gì đó 5 lần trước 15/03.\n";
  assert.deepEqual(passed(checkSelfReview(hollow)), [true, true, true, true, true, true]);
});
