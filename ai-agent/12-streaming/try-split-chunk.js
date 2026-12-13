// Two common mistakes when reading a stream: (1) a chunk cuts in the middle of an event, (2) a chunk cuts in the middle of an accented letter.
// Run: node try-split-chunk.js   (no server needed)
import { SseReader, readNaive, sseEvent } from "./lib/sse.js";

const encoder = new TextEncoder();
const stream = sseEvent("delta", { text: "Dạ, " }) + sseEvent("delta", { text: "quán giao hàng " }) + sseEvent("done", { pieceCount: 2 });
const byte = encoder.encode(stream);

// The network may cut the stream at any byte. I cut right inside the letter "ạ" of "Dạ" (this letter takes 3 bytes).
const cutPoint = byte.indexOf(0xe1) + 1; // after the first byte of "ạ"
const chunk1 = byte.slice(0, cutPoint);
const chunk2 = byte.slice(cutPoint);
console.log(`Cut the stream into 2 chunks: ${chunk1.length} bytes and ${chunk2.length} bytes; chunk 1 stops in the middle of the letter "ạ".\n`);

// Way 1: decode each chunk on its own, without keeping state.
const notKept = new TextDecoder();
const brokenText = notKept.decode(chunk1) + notKept.decode(chunk2);
console.log("Decoding each chunk separately:", JSON.stringify(brokenText.slice(0, 45)));

// Way 2: decode with { stream: true } to keep the unfinished bytes.
const streamDecoder = new TextDecoder();
const goodText = streamDecoder.decode(chunk1, { stream: true }) + streamDecoder.decode(chunk2, { stream: true });
console.log("Decoding with stream: true:", JSON.stringify(goodText.slice(0, 45)));

// Reading events: treating each chunk as a complete event is wrong when a chunk cuts in the middle of a line.
const textChunks = [goodText.slice(0, 20), goodText.slice(20)];
try {
  const naive = textChunks.flatMap((c) => readNaive(c));
  console.log("\nNaive reading:", naive.length, "events");
} catch (error) {
  console.log("\nNaive reading: error", error.name, "-", error.message);
}
const readCorrectly = new SseReader();
const event = textChunks.flatMap((c) => readCorrectly.push(c));
console.log("Using SseReader with a buffer:", event.length, "events:", event.map((s) => s.name).join(", "));
