// A fake model that decides by rules, to run offline. It also returns a confidence (0–1), something a real model
// does not hand you ready-made (the post says this clearly). There is no real model call in this folder.
import { findOrder } from "./data.ts";

export type Answer = { content: string; confidence: number; tool?: { name: string; orderId: string; found: boolean } };

export function fakeModel(message: string): Answer {
  const orderId = message.match(/(?<!\d)(\d{4})(?!\d)/u)?.[1];
  if (orderId) {
    const order = findOrder(orderId);
    if (!order) return { content: `Mộc chưa thấy đơn ${orderId}, bạn kiểm tra lại mã giúp mình nhé.`, confidence: 0.4, tool: { name: "track_order", orderId: orderId, found: false } };
    return { content: `Đơn ${orderId} (${order.items.join(", ")}) đang ở trạng thái: ${order.status}.`, confidence: 0.95, tool: { name: "track_order", orderId: orderId, found: true } };
  }
  if (/(?<!\p{L})(cảm ơn|cám ơn)(?!\p{L})/iu.test(message)) return { content: "Mộc cảm ơn bạn nhé!", confidence: 0.95 };
  if (/thực đơn|món gì|có món/iu.test(message)) return { content: "Mộc có cà phê sữa, bạc xỉu, cà phê muối và bánh mì trứng.", confidence: 0.95 };
  if (/giờ mở cửa|mấy giờ/iu.test(message)) return { content: "Mộc mở cửa từ 7:00 đến 21:00 mỗi ngày.", confidence: 0.95 };
  if (/đơn|giao/iu.test(message)) return { content: "Bạn cho Mộc xin mã đơn (4 chữ số) để tra giúp nhé.", confidence: 0.9 };
  return { content: "Mộc chưa rõ ý bạn lắm.", confidence: 0.3 };
}
