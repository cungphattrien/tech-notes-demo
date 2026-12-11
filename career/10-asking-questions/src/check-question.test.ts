import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

import { checkQuestion } from "./check-question.ts";

const read = (name: string) => readFileSync(new URL(`../${name}`, import.meta.url), "utf8");
const passedCount = (message: string) => checkQuestion(message).filter((r) => r.passed).length;

test("the bad message passes no part", () => {
  assert.equal(passedCount(read("bad-question.txt")), 0);
});

test("the good message passes all six parts", () => {
  assert.equal(passedCount(read("good-question.txt")), 6);
});

test("removing the verbatim error line loses only the part 'pastes the error verbatim'", () => {
  const withoutError = read("good-question.txt").replace(/^Error:.*\n.*\n/m, "");
  assert.deepEqual(checkQuestion(withoutError).filter((r) => !r.passed).map((r) => r.check), ["pastes the error verbatim"]);
});

test("only one thing tried is not enough", () => {
  const oneThing = read("good-question.txt").replace(/^- Xóa node_modules.*\n- Tìm .*\n/m, "");
  assert.deepEqual(checkQuestion(oneThing).filter((r) => !r.passed).map((r) => r.check), ["lists at least two things already tried"]);
});

test("an error written inside a sentence (not at the start of a line) does not count as pasted verbatim", () => {
  assert.equal(checkQuestion("Em đang chạy test, bị Error: getaddrinfo ENOTFOUND db, anh biết sao không ạ?")[1].passed, false);
});

test("RECORDS A LIMIT: the empty template still gets 4 of 6 parts, because the checker only looks at keywords", () => {
  assert.equal(passedCount(read("question-template.txt")), 4);
});

test("RECORDS A LIMIT: a message stuffed with keywords but empty inside still passes the checker", () => {
  const hollow = "Em đang làm việc.\nEm mong đợi tốt, nhưng thực tế không.\nError: gì đó\nEm đã thử:\n- cái này\n- cái kia\nMôi trường: Windows, Node 22\nAnh ơi sao vậy ạ?";
  assert.equal(passedCount(hollow), 6);
});
