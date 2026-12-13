import { askFakeModel } from "../../../lib/fake-model.js";

export const dynamic = "force-dynamic";

// POST /api/chat-wait-full: the old version. It waits until the model has written the whole answer, then returns one JSON blob.
export async function POST(request) {
  const { message } = await request.json();
  let answerText = "";
  for await (const piece of askFakeModel(message)) answerText += piece;
  return Response.json({ answerText });
}
