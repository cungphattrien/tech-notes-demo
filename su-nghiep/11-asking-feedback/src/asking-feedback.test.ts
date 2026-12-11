import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

import { checkRequest } from "./check-request.ts";
import { readLog, summarize, groupOf } from "./track.ts";

const read = (name: string) => readFileSync(new URL(`../${name}`, import.meta.url), "utf8");
const feedbackLog = readLog(read("feedback-log.txt"));

test("a vague message that asks for feedback passes 0/5", () => {
  assert.equal(checkRequest(read("bad-request.txt")).filter((r) => r.passed).length, 0);
});

test("a specific message that asks for feedback passes 5/5", () => {
  assert.equal(checkRequest(read("good-request.txt")).filter((r) => r.passed).length, 5);
});

test("asking too many things at once (four bullets) fails the part 'one or two things'", () => {
  const message = "Em muốn xin anh góp ý về PR #12.\n- a\n- b\n- c\n- d\nAnh xem giúp em trong 10 phút, trước thứ Hai, comment thẳng vào PR.";
  const result = Object.fromEntries(checkRequest(message).map((r) => [r.check, r.passed]));
  assert.equal(result["says clearly that it wants feedback on one or two things"], false);
});

test("known limit: a message stuffed with keywords but empty inside still passes 5/5", () => {
  const hollow = "Em muốn xin góp ý về PR #1.\n- gì đó\nXem giúp em 5 phút trước thứ Hai, comment trực tiếp vào PR.";
  assert.equal(checkRequest(hollow).filter((r) => r.passed).length, 5);
});

test("reading the log: four tasks, dates become yyyy-mm-dd, 'not yet' becomes null", () => {
  assert.equal(feedbackLog.length, 4);
  assert.equal(feedbackLog[0].due, "2026-12-15");
  assert.equal(feedbackLog[1].reportedBack, null);
  assert.equal(feedbackLog[0].from, "anh Phúc");
});

test("grouping on 16/12: done not reported, overdue, within deadline, loop closed, one task each", () => {
  const groups = summarize(feedbackLog, "2026-12-16");
  assert.deepEqual([...groups].map(([name, list]) => [name, list.length]), [
    ["done but not reported back", 1],
    ["overdue", 1],
    ["within the deadline", 1],
    ["done and reported back", 1],
  ]);
});

test("a task due today is not overdue yet; the next day it is overdue", () => {
  const task = feedbackLog[2]; // due 18/12
  assert.equal(groupOf(task, "2026-12-18"), "within the deadline");
  assert.equal(groupOf(task, "2026-12-19"), "overdue");
});

test("a line with a wrong shape or a missing field gives a clear error, it is not skipped", () => {
  assert.throws(() => readLog("việc gì đó"), /wrong shape/);
  assert.throws(() => readLog("- [ ] a | from: b | received: 01/12/2026 | due: 02/12/2026"), /missing "reported"/);
  assert.throws(() => readLog("- [ ] a | from: b | received: 1/12/26 | due: 02/12/2026 | reported: not yet"), /dd\/mm\/yyyy/);
});
