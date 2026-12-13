// Run: node --test lib
import assert from "node:assert/strict";
import { test } from "node:test";

import { ANSWER_TEXT, askFakeModel, splitPieces } from "./fake-model.js";
import { SseReader, readNaive, sseEvent } from "./sse.js";

test("an SSE event consists of an event line, a data line and an empty line", () => {
  assert.equal(sseEvent("delta", { text: "Dạ, " }), 'event: delta\ndata: {"text":"Dạ, "}\n\n');
});

test("a chunk containing two events reads out both", () => {
  const doc = new SseReader();
  const outcome = doc.push(sseEvent("delta", { text: "a" }) + sseEvent("done", { pieceCount: 1 }));
  assert.deepEqual(outcome.map((s) => s.name), ["delta", "done"]);
});

test("an event cut in half between two chunks waits for the next chunk before it is returned", () => {
  const doc = new SseReader();
  const text = sseEvent("delta", { text: "quán giao hàng" });
  assert.deepEqual(doc.push(text.slice(0, 15)), []);
  assert.deepEqual(doc.push(text.slice(15)), [{ name: "delta", data: { text: "quán giao hàng" } }]);
});

test("text with a line break and a colon stays intact thanks to the JSON wrapping", () => {
  const doc = new SseReader();
  const [event] = doc.push(sseEvent("delta", { text: "Dòng 1\nGiờ: 6:30\n\nDòng 3" }));
  assert.equal(event.data.text, "Dòng 1\nGiờ: 6:30\n\nDòng 3");
});

test("cutting the byte stream at ANY position, even in the middle of an accented letter, still gives back the original text", () => {
  const stream = ["Dạ, ", "hoàn tiền ", "trong ba ngày ", "làm việc ạ."].map((text) => sseEvent("delta", { text })).join("");
  const byte = new TextEncoder().encode(stream);
  for (let cutPoint = 1; cutPoint < byte.length; cutPoint++) {
    const decoder = new TextDecoder();
    const doc = new SseReader();
    const outcome = [
      ...doc.push(decoder.decode(byte.slice(0, cutPoint), { stream: true })),
      ...doc.push(decoder.decode(byte.slice(cutPoint), { stream: true })),
    ];
    assert.equal(outcome.map((s) => s.data.text).join(""), "Dạ, hoàn tiền trong ba ngày làm việc ạ.", `cut at byte ${cutPoint}`);
  }
});

test("decoding each chunk separately breaks an accented letter when a chunk cuts through a character", () => {
  const byte = new TextEncoder().encode("Dạ");
  const broken = new TextDecoder().decode(byte.slice(0, 2)) + new TextDecoder().decode(byte.slice(2));
  assert.notEqual(broken, "Dạ");
  assert.match(broken, /�/u);
});

test("naive reading (each chunk is one event) loses or breaks an event that is cut in the middle", () => {
  const text = sseEvent("delta", { text: "quán" });
  let results;
  try {
    results = [...readNaive(text.slice(0, 15)), ...readNaive(text.slice(15))];
  } catch {
    results = "error";
  }
  assert.notDeepEqual(results, [{ name: "delta", data: { text: "quán" } }]);
});

test("the pieces joined together equal the answer", () => {
  assert.equal(splitPieces(ANSWER_TEXT).join(""), ANSWER_TEXT);
});

test("when told to cancel, the fake model stops releasing text", async () => {
  const controller = new AbortController();
  const pieces = [];
  for await (const piece of askFakeModel("hi", { signal: controller.signal })) {
    pieces.push(piece);
    if (pieces.length === 3) controller.abort();
  }
  assert.equal(pieces.length, 3);
});
