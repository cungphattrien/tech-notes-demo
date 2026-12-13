import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

import { normalizeDate, normalizePhone, normalizeMoney, splitItems } from "./normalize.ts";
import { splitCsvLine } from "./csv.ts";
import { importCsv } from "./import-csv.ts";

const OLD_FILE = readFileSync(new URL("./legacy-orders.csv", import.meta.url), "utf8");

test("splitCsvLine: a comma inside quotes does not split the cell, \"\" is one quote character", () => {
  assert.deepEqual(splitCsvLine('1,"Lê, Văn Cường","nói ""xin chào""",x'), ["1", "Lê, Văn Cường", 'nói "xin chào"', "x"]);
  assert.deepEqual(splitCsvLine("a,,c"), ["a", "", "c"]);
  assert.throws(() => splitCsvLine('1,"never closed'), /quote is never closed/);
});

test("normalizePhone: four ways of writing give the same number; an empty cell is a counter customer; a wrong number is rejected", () => {
  assert.equal(normalizePhone("0901 000 001"), "0901000001");
  assert.equal(normalizePhone("+84 902 000 002"), "0902000002");
  assert.equal(normalizePhone("(090)1000003"), "0901000003");
  assert.equal(normalizePhone("  "), undefined);
  assert.throws(() => normalizePhone("09O5000005"), /is not valid/); // the letter O instead of the digit 0
  assert.throws(() => normalizePhone("090100000"), /is not valid/); // one digit missing
});

test("normalizeDate: three ways of writing give the ISO form; a date that does not exist is rejected", () => {
  assert.equal(normalizeDate("03/11/2026"), "2026-11-03");
  assert.equal(normalizeDate("3-11-26"), "2026-11-03");
  assert.equal(normalizeDate("2026.11.03"), "2026-11-03");
  assert.throws(() => normalizeDate("31/02/2026"), /does not exist/);
  assert.throws(() => normalizeDate("03/13/2026"), /does not exist/); // month 13
  assert.throws(() => normalizeDate("3/11/226"), /does not exist/); // a year with three digits
  assert.throws(() => normalizeDate("hôm qua"), /wrong format/);
});

test("RECORD THE ASSUMPTION: 01/02/2026 is read as 1 February (day before month), not guessed as US style", () => {
  assert.equal(normalizeDate("01/02/2026"), "2026-02-01");
});

test("normalizeMoney: the ways of writing money; numbers below 1.000đ and strange text are rejected", () => {
  assert.equal(normalizeMoney("79.000đ"), 79000);
  assert.equal(normalizeMoney("32,000"), 32000);
  assert.equal(normalizeMoney("85k"), 85000);
  assert.equal(normalizeMoney("1.250.000"), 1250000);
  assert.equal(normalizeMoney("75000"), 75000);
  assert.throws(() => normalizeMoney("35"), /probably lost/);
  assert.throws(() => normalizeMoney("32,5"), /cannot be read/);
  assert.throws(() => normalizeMoney("abc"), /cannot be read/);
});

test("splitItems: with or without a quantity, messy whitespace", () => {
  assert.deepEqual(splitItems("1x cà phê muối ; 2 x bánh mì trứng"), [
    { name: "cà phê muối", quantity: 1 },
    { name: "bánh mì trứng", quantity: 2 },
  ]);
  assert.deepEqual(splitItems("cà phê sữa"), [{ name: "cà phê sữa", quantity: 1 }]);
  assert.throws(() => splitItems(" ; "), /has no items/);
});

test("importCsv on the sample file: 5 valid, 4 rejected with the right line numbers, no line disappears", () => {
  const { valid, rejected } = importCsv(OLD_FILE);
  assert.deepEqual(valid.map((order) => order.orderId), ["2001", "2002", "2003", "2004", "2007"]);
  assert.deepEqual(rejected.map((error) => error.line), [6, 7, 9, 10]);
  assert.equal(valid.length + rejected.length, 9);
  assert.equal(valid[2].customer, "Lê, Văn Cường");
  assert.equal(valid[3].phone, undefined);
});

test("importCsv: a file without a BOM and with \\n instead of \\r\\n line endings can still be read; a wrong header raises an error", () => {
  const noBom = OLD_FILE.replace(/^﻿/, "").replaceAll("\r\n", "\n");
  assert.equal(importCsv(noBom).valid.length, 5);
  assert.throws(() => importCsv("date,order_id\n1,2"), /header line/);
});
