// Each row of the table "Quy tắc đọc số tiền" in SPEC.md (v1.1) is one test.
import assert from "node:assert/strict";
import { test } from "node:test";

import { parseExpense } from "./parse-expense.ts";

const ok: [string, string, number][] = [
  ["cà phê 35k", "cà phê", 35000],
  ["cơm trưa 45.000", "cơm trưa", 45000],
  ["xăng 50000", "xăng", 50000],
  ["tiền nhà 3tr", "tiền nhà", 3000000],
  ["điện thoại 1tr2", "điện thoại", 1200000],
  ["trà sữa 32K", "trà sữa", 32000],
  ["35k cà phê", "cà phê", 35000],
  // v1.1
  ["cà phê 35 nghìn", "cà phê", 35000],
  ["bánh mì 20 ngàn", "bánh mì", 20000],
  ["học phí 2 triệu", "học phí", 2000000],
  ["cà phê 35  nghìn", "cà phê", 35000], // extra space typed
];

for (const [message, note, amount] of ok) {
  test(`reads "${message}"`, () => {
    assert.deepEqual(parseExpense(message), { note, amount });
  });
}

for (const message of ["cà phê", "cà phê 0k", "cà phê 35k 40k", "35k", "laptop 1 triệu 2"]) {
  test(`does not understand "${message}"`, () => {
    assert.equal(parseExpense(message), null);
  });
}
