// The MCP server of the Mộc shop: it packages three tools (look up an order / find an order / add an item) so every application can share them.
// Run directly (node src/moc-server.ts) it talks over stdin/stdout. Remember: stdout is reserved for the protocol, logs must go to stderr.
import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { z } from "zod";

import { addItem, findOrderById, findOrderByPhone } from "./orders.ts";

const orderId = z.string().regex(/^\d{4}$/, "Mã đơn gồm đúng 4 chữ số, không có dấu #").describe("Mã đơn gồm 4 chữ số, không có dấu #");

const reply = (content: unknown) => ({ content: [{ type: "text" as const, text: JSON.stringify(content) }] });
const error = (notice: string) => ({ content: [{ type: "text" as const, text: notice }], isError: true });

export function createService(): McpServer {
  const server = new McpServer({ name: "moc-orders", version: "1.0.0" });

  server.registerTool(
    "get_order",
    {
      title: "Xem đơn hàng",
      description:
        "Xem món và trạng thái hiện tại của một đơn hàng theo mã đơn (4 chữ số, ví dụ 1041). " +
        "Gọi công cụ này mỗi khi khách hỏi đơn đã giao chưa, đang ở đâu, khi nào tới.",
      inputSchema: { order_id: orderId },
      annotations: { readOnlyHint: true },
    },
    async ({ order_id }) => {
      const order = findOrderById(order_id);
      if (!order) return error(`Không có đơn ${order_id}.`);
      return reply({ order_id: order.orderId, items: order.items, status: order.status, placed_at: order.placedAt });
    },
  );

  server.registerTool(
    "find_order_by_phone",
    {
      title: "Tìm đơn theo số điện thoại",
      description:
        "Tìm mã đơn gần nhất của khách theo số điện thoại (10 chữ số, bắt đầu bằng 0). " +
        "Chỉ trả về mã đơn; muốn biết trạng thái thì gọi tiếp get_order.",
      inputSchema: { phone_number: z.string().regex(/^0\d{9}$/, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0").describe("Số điện thoại 10 chữ số") },
      annotations: { readOnlyHint: true },
    },
    async ({ phone_number }) => {
      const order = findOrderByPhone(phone_number);
      if (!order) return error("Không tìm thấy đơn nào với số này.");
      return reply({ order_id: order.orderId });
    },
  );

  server.registerTool(
    "add_item",
    {
      title: "Thêm món vào đơn",
      description:
        "Thêm món vào một đơn còn đang pha chế. Chỉ gọi khi khách nói rõ muốn thêm món nào, bao nhiêu phần. " +
        "Đơn đang giao hoặc đã giao thì công cụ sẽ báo lỗi.",
      inputSchema: {
        order_id: orderId,
        item: z.string().describe("Tên món đúng như trong bảng giá, ví dụ: bạc xỉu"),
        quantity: z.number().int().min(1).max(5).describe("Số phần, từ 1 đến 5"),
      },
      annotations: { readOnlyHint: false, destructiveHint: false },
    },
    async ({ order_id, item, quantity }) => {
      const outcome = addItem(order_id, item.trim().toLowerCase(), quantity);
      if (!outcome.ok) return error(outcome.reason);
      return reply({ order_id: outcome.order.orderId, items: outcome.order.items, status: outcome.order.status });
    },
  );

  return server;
}

if (import.meta.main) {
  await createService().connect(new StdioServerTransport());
  console.error("The Mộc MCP server is ready (stdio)"); // stderr, not stdout
}
