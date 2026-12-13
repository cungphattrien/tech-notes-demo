// The test version that "looks like enough": one test per feature, and all of them green. A common kind of test when you ask AI to write tests
// without saying what they need to protect.
import assert from "node:assert/strict";
import { test } from "node:test";

import { createTestBot } from "./bot-harness.ts";

test("the bot replies when it receives an expense message", async () => {
  const bot = createTestBot();
  const reply = await bot.send(42, "cà phê 35k");
  assert.ok(reply);
  assert.ok(reply.includes("Saved"));
});

test("/tong replies", async () => {
  const bot = createTestBot();
  await bot.send(42, "cà phê 35k");
  const reply = await bot.send(42, "/tong");
  assert.ok(reply);
  assert.ok(reply.includes("total"));
});

test("a message that is not understood gets instructions from the bot", async () => {
  const bot = createTestBot();
  const reply = await bot.send(42, "xin chào");
  assert.ok(reply?.includes("did not understand"));
});
