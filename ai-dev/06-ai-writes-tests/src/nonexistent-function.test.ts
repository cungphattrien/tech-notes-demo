// A line that sounds very reasonable, but grammY 1.46.0 has no processUpdate function.
import assert from "node:assert/strict";
import { test } from "node:test";

import { createTestBot } from "./bot-harness.ts";

test("the bot receives an update and replies", async () => {
  const attempt = createTestBot();
  const update = { update_id: 1, message: { message_id: 1, date: 1796000000, chat: { id: 42, type: "private" }, from: { id: 42, is_bot: false, first_name: "A" }, text: "cà phê 35k" } };
  await attempt.bot.processUpdate(update);
  assert.ok(attempt.sent.length > 0);
});
