import assert from "node:assert/strict";
import { test } from "node:test";

import { SAFE_SENTENCE, blockMadeUpStatus } from "./check-fabrication.ts";

test("blocks a sentence claiming the order was delivered", () => {
  assert.equal(blockMadeUpStatus("Dạ đơn 1041 đã được giao rồi ạ").text, SAFE_SENTENCE);
});

test("blocks a sentence saying the order is being delivered", () => {
  assert.equal(blockMadeUpStatus("Đơn của bạn đang giao, 10 phút nữa tới ạ").blocked, true);
});

test("keeps the answer about opening hours as it is", () => {
  const answer = "Mộc mở cửa từ 6:30 đến 22:00 mỗi ngày.";
  assert.deepEqual(blockMadeUpStatus(answer), { text: answer, blocked: false });
});

test("keeps the answer about the delivery fee as it is", () => {
  assert.equal(blockMadeUpStatus("Mộc giao trong bán kính 5 km, phí 15.000đ.").blocked, false);
});
