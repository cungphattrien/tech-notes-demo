// The Server-Sent Events (SSE) format that the route sends, and the reader on the receiving side.
// An SSE event is a few lines of "name: value", ended by ONE EMPTY LINE.
// Example:
//   event: delta
//   data: {"text":"Dạ, "}
//
// I wrap the content in JSON so that text with a line break or a colon does not break the format.

export function sseEvent(name, data) {
  return `event: ${name}\ndata: ${JSON.stringify(data)}\n\n`;
}

// The reader takes the pieces of text (chunks) in exactly the order the network delivers them, and returns the events that are complete.
// A chunk can contain several events, or only half an event, so the incomplete part is kept for the next call.
export class SseReader {
  #counter = "";

  push(chunk) {
    this.#counter += chunk;
    const events = [];
    let position;
    while ((position = this.#counter.indexOf("\n\n")) !== -1) {
      const block = this.#counter.slice(0, position);
      this.#counter = this.#counter.slice(position + 2);
      const event = readBlock(block);
      if (event) events.push(event);
    }
    return events;
  }
}

function readBlock(block) {
  let name = "message";
  const dataParts = [];
  for (const line of block.split("\n")) {
    if (line.startsWith("event: ")) name = line.slice(7);
    else if (line.startsWith("data: ")) dataParts.push(line.slice(6));
  }
  if (dataParts.length === 0) return null;
  return { name, data: JSON.parse(dataParts.join("\n")) };
}

// The "naive" way of reading, for comparison: treat each chunk as one complete event. It breaks when a chunk is cut in the middle.
export function readNaive(chunk) {
  return chunk
    .split("\n\n")
    .filter(Boolean)
    .map((block) => readBlock(block))
    .filter(Boolean);
}
