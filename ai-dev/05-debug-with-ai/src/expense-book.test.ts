// Tests for the section "Lệnh /tong" and feature 3 of SPEC.md (v1.2).
import assert from "node:assert/strict";
import { test } from "node:test";

import { handleMessage, type Entry } from "./expense-book.ts";

// Times are written in Vietnam time (+07:00) for readability.
const vn = (iso: string) => new Date(`${iso}+07:00`);

test("three expenses then /tong gives the right monthly total", () => {
  const entries: Entry[] = [];
  handleMessage("cà phê 35k", vn("2026-11-03T08:00"), entries);
  handleMessage("cơm trưa 45.000", vn("2026-11-03T12:00"), entries);
  handleMessage("điện thoại 1tr2", vn("2026-11-04T20:00"), entries);
  assert.equal(handleMessage("/tong", vn("2026-11-05T09:00"), entries), "Month 11/2026: total 1.280.000đ, entries: 3");
});

test("a month with no expenses", () => {
  assert.equal(handleMessage("/tong", vn("2026-11-05T09:00"), []), "No expenses in month 11/2026 yet.");
});

test("23:59 on 30/11 Vietnam time is still November", () => {
  const entries: Entry[] = [];
  handleMessage("trà sữa 32k", vn("2026-11-30T23:59"), entries);
  assert.equal(handleMessage("/tong", vn("2026-11-30T23:59"), entries), "Month 11/2026: total 32.000đ, entries: 1");
});

test("6:30 am on 1/12 Vietnam time (still 30/11 in UTC) belongs to December", () => {
  const entries: Entry[] = [];
  handleMessage("trà sữa 32k", vn("2026-11-30T20:00"), entries);
  handleMessage("bánh mì 20 ngàn", vn("2026-12-01T06:30"), entries);
  assert.equal(handleMessage("/tong", vn("2026-12-01T07:00"), entries), "Month 12/2026: total 20.000đ, entries: 1");
});

test("a message that is not understood stores nothing", () => {
  const entries: Entry[] = [];
  const reply = handleMessage("cà phê", vn("2026-11-05T09:00"), entries);
  assert.match(reply, /did not understand/);
  assert.equal(entries.length, 0);
});

test("a command followed by extra text is not recorded as an expense", () => {
  const entries: Entry[] = [];
  const reply = handleMessage("/tong tháng 10", vn("2026-11-05T09:00"), entries);
  assert.equal(reply, "I do not have the command /tong. Send /tong to see this month's total.");
  assert.equal(entries.length, 0);
});

test("/tổng (typed with the accent) is also the total command", () => {
  const entries: Entry[] = [];
  handleMessage("cà phê 35k", vn("2026-11-03T08:00"), entries);
  assert.equal(handleMessage("/Tổng", vn("2026-11-05T09:00"), entries), "Month 11/2026: total 35.000đ, entries: 1");
});
