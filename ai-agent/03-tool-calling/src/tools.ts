// The two tools the model may call: the description (sent to the model) and the real code (run on our machine).
import type Anthropic from "@anthropic-ai/sdk";

import { findOrderById, findOrderByPhone } from "./orders.ts";

export const TOOLS: Anthropic.Tool[] = [
  {
    name: "get_order",
    description:
      "Xem món và trạng thái hiện tại của một đơn hàng theo mã đơn (4 chữ số, ví dụ 1041). " +
      "Gọi công cụ này mỗi khi khách hỏi đơn đã giao chưa, đang ở đâu, khi nào tới.",
    strict: true,
    input_schema: {
      type: "object",
      properties: { order_id: { type: "string", description: "Mã đơn gồm 4 chữ số, không có dấu #" } },
      required: ["order_id"],
      additionalProperties: false,
    },
  },
  {
    name: "find_order_by_phone",
    description:
      "Tìm mã đơn gần nhất của khách theo số điện thoại (10 chữ số, bắt đầu bằng 0). " +
      "Chỉ trả về mã đơn; muốn biết trạng thái thì gọi tiếp get_order.",
    strict: true,
    input_schema: {
      type: "object",
      properties: { phone_number: { type: "string", description: "Số điện thoại 10 chữ số" } },
      required: ["phone_number"],
      additionalProperties: false,
    },
  },
];

export type ToolResult = { content: string; error: boolean };

// Input written by the model: always validate it before use, as with data that users send in.
export function runTool(name: string, rawInput: unknown): ToolResult {
  const input = (rawInput ?? {}) as Record<string, unknown>;
  if (name === "get_order") {
    const orderId = String(input.order_id ?? "").trim();
    if (!/^\d{4}$/.test(orderId)) return { content: `Mã đơn "${orderId}" không hợp lệ, cần đúng 4 chữ số.`, error: true };
    const order = findOrderById(orderId);
    if (!order) return { content: `Không có đơn ${orderId}.`, error: true };
    return { content: JSON.stringify({ order_id: order.orderId, items: order.items, status: order.status, placed_at: order.placedAt }), error: false };
  }
  if (name === "find_order_by_phone") {
    const phone = String(input.phone_number ?? "").replace(/\s/g, "");
    if (!/^0\d{9}$/.test(phone)) return { content: `Số điện thoại "${phone}" không hợp lệ.`, error: true };
    const order = findOrderByPhone(phone);
    if (!order) return { content: "Không tìm thấy đơn nào với số này.", error: true };
    return { content: JSON.stringify({ order_id: order.orderId }), error: false };
  }
  return { content: `Không có công cụ tên "${name}".`, error: true };
}
