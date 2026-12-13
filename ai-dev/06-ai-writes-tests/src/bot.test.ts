// Tests for bot.ts: each test protects ONE thing that broke before or is already in SPEC.md, and says which.
import assert from "node:assert/strict";
import { test } from "node:test";

import { createTestBot } from "./bot-harness.ts";

test("one book per person: one person's /tong does not add the other person's expenses (bug from post 5)", async () => {
  const bot = createTestBot();
  await bot.send(42, "cà phê 35k");
  await bot.send(77, "trà sữa 32k");
  assert.equal(await bot.send(42, "/tong"), "Month 12/2026: total 35.000đ, entries: 1");
  assert.equal(await bot.send(77, "/tong"), "Month 12/2026: total 32.000đ, entries: 1");
});

test("the time Telegram sends is in seconds: 6:30 am on 1/12 Vietnam time belongs to December (bug from post 4)", async () => {
  const bot = createTestBot();
  await bot.send(42, "trà sữa 32k", "2026-12-01T06:30");
  assert.equal(await bot.send(42, "/tong", "2026-12-01T06:31"), "Month 12/2026: total 32.000đ, entries: 1");
});

test("a photo message, with no text, makes the bot stay silent", async () => {
  const bot = createTestBot();
  assert.equal(await bot.sendPhoto(42), null);
});

test("editing an old message does not record another expense", async () => {
  const bot = createTestBot();
  await bot.send(42, "cà phê 35k");
  assert.equal(await bot.edit(42, "cà phê 45k"), null);
  assert.equal(await bot.send(42, "/tong"), "Month 12/2026: total 35.000đ, entries: 1");
});
