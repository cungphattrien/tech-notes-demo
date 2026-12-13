import type Anthropic from "@anthropic-ai/sdk";

import { addItem, findOrderById, findOrderByPhone } from "./orders.ts";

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
  {
    name: "add_item",
    description:
      "Thêm món vào một đơn còn đang pha chế. Chỉ gọi khi khách nói rõ muốn thêm món nào, bao nhiêu phần. " +
      "Đơn đang giao hoặc đã giao thì công cụ sẽ báo lỗi.",
    strict: true,
    input_schema: {
      type: "object",
      properties: {
        order_id: { type: "string", description: "Mã đơn gồm 4 chữ số" },
        item: { type: "string", description: "Tên món đúng như trong bảng giá, ví dụ: bạc xỉu" },
        quantity: { type: "integer", description: "Số phần, từ 1 đến 5" },
      },
      required: ["order_id", "mon", "quantity"],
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
  if (name === "add_item") {
    const orderId = String(input.order_id ?? "").trim();
    const item = String(input.item ?? "").trim().toLowerCase();
    const quantity = Number(input.quantity);
    if (!/^\d{4}$/.test(orderId)) return { content: `Mã đơn "${orderId}" không hợp lệ, cần đúng 4 chữ số.`, error: true };
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > 5) return { content: `Số lượng ${input.quantity} không hợp lệ (1 đến 5).`, error: true };
    const outcome = addItem(orderId, item, quantity);
    if (!outcome.ok) return { content: outcome.reason, error: true };
    return { content: JSON.stringify({ order_id: outcome.order.orderId, items: outcome.order.items, status: outcome.order.status }), error: false };
  }
  return { content: `Không có công cụ tên "${name}".`, error: true };
}
