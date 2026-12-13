import { sseEvent } from "../../../lib/sse.js";
import { askFakeModel } from "../../../lib/fake-model.js";

// Run on demand, not built ahead of time during the build.
export const dynamic = "force-dynamic";

const encoder = new TextEncoder();

// POST /api/chat: returns the answer piece by piece over SSE. The first text reaches the browser as soon as the model produces its first text.
export async function POST(request) {
  const { message } = await request.json();
  const controller = new AbortController();
  const source = askFakeModel(message, { signal: controller.signal });
  let pieceCount = 0;

  const line = new ReadableStream({
    // pull is called every time the receiver needs more data: each time I take one piece from the model and push it on.
    async pull(controller) {
      const { value, done } = await source.next();
      if (done) {
        controller.enqueue(encoder.encode(sseEvent("done", { pieceCount })));
        controller.close();
        return;
      }
      pieceCount += 1;
      controller.enqueue(encoder.encode(sseEvent("delta", { text: value })));
    },
    // cancel is called when the customer closes the tab or drops the connection: stop asking the model so we do not pay for text nobody reads.
    cancel() {
      controller.abort();
      console.log(`[chat] customer disconnected after ${pieceCount} pieces, model stopped`);
    },
  });

  return new Response(line, {
    headers: {
      "Content-Type": "text/event-stream; charset=utf-8",
      // no-transform: do not let a proxy or a compressor gather the text; X-Accel-Buffering: no is for nginx.
      "Cache-Control": "no-cache, no-transform",
      "X-Accel-Buffering": "no",
    },
  });
}
