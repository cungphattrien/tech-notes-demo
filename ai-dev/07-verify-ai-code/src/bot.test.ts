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

test("editing a message updates exactly that expense, without recording another", async () => {
  const bot = createTestBot();
  await bot.send(42, "cà phê 35k"); // message number 1
  assert.equal(await bot.edit(42, "cà phê 45k", 1), "Edited: cà phê, 45.000đ");
  assert.equal(await bot.send(42, "/tong"), "Month 12/2026: total 45.000đ, entries: 1");
});

test("editing into unreadable text keeps the old expense", async () => {
  const bot = createTestBot();
  await bot.send(42, "cà phê 35k");
  assert.equal(await bot.edit(42, "cà phê", 1), "I could not read an expense after the edit, so I kept the old one.");
  assert.equal(await bot.send(42, "/tong"), "Month 12/2026: total 35.000đ, entries: 1");
});

test("editing a message that is not an expense makes the bot stay silent", async () => {
  const bot = createTestBot();
  await bot.send(42, "/tong"); // message number 1 is a command, it creates no expense
  assert.equal(await bot.edit(42, "/tong tháng này", 1), null);
});

test("editing your own message does not touch anyone else's book", async () => {
  const bot = createTestBot();
  await bot.send(42, "cà phê 35k"); // message number 1, from user 42
  assert.equal(await bot.edit(77, "cà phê 99k", 1), null); // user 77 "edits" message number 1: it is not in their book
  assert.equal(await bot.send(42, "/tong"), "Month 12/2026: total 35.000đ, entries: 1");
});
