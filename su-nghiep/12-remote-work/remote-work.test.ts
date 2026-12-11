// Run: node --test remote-work.test.ts
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

import { offsetMinutes, intersect, clock, workingWindow, localMoment, type Person } from "./overlap.ts";
import { checkMessage } from "./check-message.ts";

const team = JSON.parse(readFileSync("team.json", "utf8")) as Person[];
const sharedMinutes = (date: string) => {
  const shared = intersect(team.map((p) => workingWindow(p, date)));
  return shared ? (shared.end - shared.start) / 60000 : 0;
};

test("Vietnam is UTC+7 all year, Berlin is UTC+1 in winter and UTC+2 in summer", () => {
  assert.equal(offsetMinutes(Date.UTC(2026, 11, 14, 0, 0), "Asia/Ho_Chi_Minh"), 420);
  assert.equal(offsetMinutes(Date.UTC(2026, 11, 14, 0, 0), "Europe/Berlin"), 60);
  assert.equal(offsetMinutes(Date.UTC(2027, 6, 12, 0, 0), "Europe/Berlin"), 120);
});

test("9:00 in the morning in Berlin on 14/12/2026 is 08:00 UTC, which is 15:00 Vietnam time", () => {
  const t = localMoment("2026-12-14", "09:00", "Europe/Berlin");
  assert.equal(new Date(t).toISOString(), "2026-12-14T08:00:00.000Z");
  assert.equal(clock(t, "Asia/Ho_Chi_Minh"), "15:00");
});

test("in winter the whole team overlaps 120 minutes (15:00–17:00 Vietnam time)", () => {
  assert.equal(sharedMinutes("2026-12-14"), 120);
});

test("in summer Berlin moves its clock: the overlap grows to 180 minutes and starts one hour earlier", () => {
  assert.equal(sharedMinutes("2027-07-12"), 180);
  const shared = intersect(team.map((p) => workingWindow(p, "2027-07-12")));
  assert.equal(clock(shared!.start, "Asia/Ho_Chi_Minh"), "14:00");
});

test("the overlap changes exactly on the day Europe changes its clock (28/3/2027)", () => {
  assert.equal(sharedMinutes("2027-03-26"), 120);
  assert.equal(sharedMinutes("2027-03-29"), 180);
});

test("two time zones that are too far apart have no shared hour", () => {
  const far: Person[] = [
    { name: "A", timeZone: "Asia/Ho_Chi_Minh", from: "09:00", to: "18:00" },
    { name: "B", timeZone: "America/Los_Angeles", from: "09:00", to: "18:00" },
  ];
  assert.equal(intersect(far.map((p) => workingWindow(p, "2026-12-14"))), null);
});

const passed = (content: string) => Object.fromEntries(checkMessage(content).map((r) => [r.name, r.passed]));

test("the bad message of Minh passes no part", () => {
  assert.equal(checkMessage(readFileSync("bad-message.txt", "utf8")).filter((r) => r.passed).length, 0);
});

test("the good message passes all five parts", () => {
  assert.equal(checkMessage(readFileSync("good-message.txt", "utf8")).filter((r) => r.passed).length, 5);
});

test("a time without a time zone does not pass the deadline part", () => {
  assert.equal(passed("Anh trả lời giúp em trước 15:00 nhé?")["A deadline with a time and a time zone"], false);
  assert.equal(passed("Anh trả lời giúp em trước 15:00 giờ Việt Nam nhé?")["A deadline with a time and a time zone"], true);
});

test("a deadline like 'this afternoon' is pointed out as vague for a person in another time zone", () => {
  const result = checkMessage("Anh trả lời em chiều nay nhé?").find((r) => r.name === "A deadline with a time and a time zone")!;
  assert.equal(result.passed, false);
  assert.match(result.advice, /another time zone/);
});

test("asking for permission before saying the task does not pass the first part", () => {
  assert.equal(passed("Anh ơi, anh có đó không ạ?")["Does not ask for permission first"], false);
});

test("KNOWN LIMIT: a message full of keywords but meaningless still passes, the checker only sees presence", () => {
  const meaningless = "https://x.example nhờ anh trước 15:00 giờ Việt Nam. Nếu đến 15:00 em chưa thấy trả lời thì em sẽ làm tiếp.";
  assert.equal(checkMessage(meaningless).filter((r) => r.passed).length, 5);
});
