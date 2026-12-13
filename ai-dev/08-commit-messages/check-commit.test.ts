import assert from "node:assert/strict";
import { test } from "node:test";

import { checkCommit, MAX_SUBJECT } from "./check-commit.ts";

const commit = (subject: string, body = "") => ({ hash: "abc1234", subject, body });

test("a vague subject such as 'fix' or 'ok' is reported", () => {
  for (const subject of ["fix", "ok", "update", "done", "fix more", "fix again"]) {
    assert.match(checkCommit(commit(subject)).join(), /vague/, subject);
  }
});

test("a well-formed subject with a body: no problems", () => {
  assert.deepEqual(checkCommit(commit("feat(bot): update the expense when a message is edited", "Why: ...")), []);
});

test("feat and fix need a body, docs does not", () => {
  assert.match(checkCommit(commit("fix(bot): do not stop on errors")).join(), /missing a body/);
  assert.deepEqual(checkCommit(commit("docs: fix a typo in the README")), []);
});

test("a subject longer than the limit is reported", () => {
  const longSubject = `docs: ${"a".repeat(MAX_SUBJECT)}`;
  assert.match(checkCommit(commit(longSubject)).join(), /at most 72/);
});
