// Run: node practice/top-notes.test.ts   (Node.js 22.18+, nothing to install)
import assert from "node:assert/strict";
import { test } from "node:test";

import { topNotes } from "./top-notes.ts";

test("the interviewer's example", () => {
  const result = topNotes(["cà phê", "Cà phê ", "cơm trưa", "cà phê", "bún bò", "cơm trưa", "  "]);
  assert.deepEqual(result, [
    { note: "cà phê", count: 3 },
    { note: "cơm trưa", count: 2 },
    { note: "bún bò", count: 1 },
  ]);
});

test("an empty list gives an empty result", () => {
  assert.deepEqual(topNotes([]), []);
});

test("empty notes or notes with only spaces are ignored", () => {
  assert.deepEqual(topNotes(["", "   "]), []);
});

test("with the same count, the note that appears first comes first", () => {
  assert.deepEqual(topNotes(["trà sữa", "cà phê", "cà phê", "trà sữa"]).map((d) => d.note), ["trà sữa", "cà phê"]);
});

test("fewer than 3 different notes returns exactly that many", () => {
  assert.equal(topNotes(["cà phê", "cà phê"]).length, 1);
});

test("Vietnamese accents typed in decomposed form (NFD) are still the same note", () => {
  const nfd = "cà phê".normalize("NFD");
  assert.deepEqual(topNotes([nfd, "cà phê"]), [{ note: "cà phê", count: 2 }]);
});

test("with more than 3 different notes only 3 are taken", () => {
  assert.equal(topNotes(["a", "b", "c", "d"]).length, 3);
});
