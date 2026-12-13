// Offline mode: NOT a real model. It returns exactly the SHAPE of the API response when tools are involved
// (a tool_use block, stop_reason "tool_use"), following a script for a few sample questions, so you can run the code
// without a key. The wording of a real model differs every time, and it decides by itself whether to call a tool.
import type Anthropic from "@anthropic-ai/sdk";

export type Response = Pick<Anthropic.Message, "content" | "stop_reason"> & { inputTokens: number; outputTokens: number };

let counter = 0;
function callTool(name: string, input: Record<string, string>): Response {
  counter += 1;
  const block = { type: "tool_use", id: `toolu_offline_${counter}`, name, input } as Anthropic.ToolUseBlock;
  return { content: [block], stop_reason: "tool_use", inputTokens: 0, outputTokens: 0 };
}

function answer(text: string): Response {
  return { content: [{ type: "text", text } as Anthropic.TextBlock], stop_reason: "end_turn", inputTokens: 0, outputTokens: 0 };
}

function findLine(system: string, keyword: RegExp): string | undefined {
  return system.split("\n").find((line) => keyword.test(line));
}

export function offlineModel(system: string, messages: Anthropic.MessageParam[]): Response {
  const question = String(messages[0].content).toLowerCase();
  const last = messages.at(-1)!;

  // First turn: there is only the customer's question.
  if (typeof last.content === "string") {
    const orderId = question.match(/\b\d{4}\b/)?.[0];
    if (orderId) return callTool("get_order", { order_id: orderId });
    const phone = question.match(/\b0\d{9}\b/)?.[0];
    if (phone) return callTool("find_order_by_phone", { phone_number: phone });
    if (/giờ|mở cửa/.test(question)) return answer(`Dạ, ${(findLine(system, /mở cửa từ/) ?? "").replace("Mộc mở", "quán mở")}`);
    return answer("Dạ Mộc chưa có thông tin này ạ.");
  }

  // Later turn: our code sent the tool result back (in a message with role "user").
  const results = (last.content as Anthropic.ToolResultBlockParam[]).find((b) => b.type === "tool_result")!;
  const content = String(results.content);
  if (results.is_error) {
    return answer(`Dạ Mộc chưa tìm thấy đơn này (${content.replace(/\.$/, "")}). Bạn kiểm tra lại mã đơn hoặc gửi Mộc số điện thoại đặt hàng nhé!`);
  }
  const order = JSON.parse(content) as { order_id: string; items?: string[]; status?: string; placed_at?: string };
  // There is an order code, and the customer asks about the status: we need to call get_order as well.
  if (!order.status) return callTool("get_order", { order_id: order.order_id });
  return answer(`Dạ đơn ${order.order_id} (${order.items!.join(", ")}) bạn đặt ${order.placed_at} hiện vẫn ${order.status}, chưa giao ạ. Mộc sẽ báo bạn ngay khi đơn lên đường nhé!`);
}
