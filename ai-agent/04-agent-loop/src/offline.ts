// Fake model: a hand-written script that returns exactly the shape of the API response, so it runs without a key.
// It decides with regexes and does not understand sentences like a real model does.
import type Anthropic from "@anthropic-ai/sdk";

import { MENU } from "./shop-info.ts";

export type Response = Pick<Anthropic.Message, "content" | "stop_reason"> & { inputTokens: number; outputTokens: number };

let counter = 0;
function callTool(name: string, input: Record<string, string | number>): Response {
  counter += 1;
  const block = { type: "tool_use", id: `toolu_offline_${counter}`, name, input } as Anthropic.ToolUseBlock;
  return { content: [block], stop_reason: "tool_use", inputTokens: 0, outputTokens: 0 };
}

function answer(text: string): Response {
  return { content: [{ type: "text", text } as Anthropic.TextBlock], stop_reason: "end_turn", inputTokens: 0, outputTokens: 0 };
}

const itemInSentence = (sentence: string) => Object.keys(MENU).find((item) => sentence.includes(item));
const wantsToAdd = (sentence: string) => /\bthêm\b/.test(sentence) && itemInSentence(sentence) !== undefined;

// Name of the tool in the latest call: find the tool_use block whose id equals the tool_use_id of the result.
function toolName(messages: Anthropic.MessageParam[], toolUseId: string): string {
  const before = messages.at(-2)!.content as Anthropic.ContentBlock[];
  return (before.find((b) => b.type === "tool_use" && b.id === toolUseId) as Anthropic.ToolUseBlock).name;
}

export function offlineModel(system: string, messages: Anthropic.MessageParam[]): Response {
  const question = String(messages[0].content).toLowerCase();
  const last = messages.at(-1)!;

  // First turn: there is only the customer's question.
  if (typeof last.content === "string") {
    const orderId = question.match(/\b\d{4}\b/)?.[0];
    if (orderId && wantsToAdd(question)) return callTool("add_item", { order_id: orderId, item: itemInSentence(question)!, quantity: 1 });
    if (orderId) return callTool("get_order", { order_id: orderId });
    const phone = question.match(/\b0\d{9}\b/)?.[0];
    if (phone) return callTool("find_order_by_phone", { phone_number: phone });
    if (wantsToAdd(question)) return answer("Dạ bạn cho Mộc xin mã đơn hoặc số điện thoại đặt hàng để Mộc thêm món nhé!");
    if (/giờ|mở cửa/.test(question)) {
      return answer(`Dạ, ${(system.split("\n").find((d) => /mở cửa từ/.test(d)) ?? "").replace("Mộc mở", "quán mở")}`);
    }
    return answer("Dạ Mộc chưa có thông tin này ạ.");
  }

  // Later turn: our code sent the tool result back (in a message with role "user").
  const results = (last.content as Anthropic.ToolResultBlockParam[]).find((b) => b.type === "tool_result")!;
  const content = String(results.content);
  if (results.is_error) return answer(`Dạ Mộc rất tiếc, ${content.charAt(0).toLowerCase()}${content.slice(1)} Bạn cần Mộc hỗ trợ gì thêm không ạ?`);

  const order = JSON.parse(content) as { order_id: string; items?: string[]; status?: string; placed_at?: string };
  const tool = toolName(messages, results.tool_use_id);
  if (tool === "find_order_by_phone") return callTool("get_order", { order_id: order.order_id });
  if (tool === "get_order" && wantsToAdd(question) && order.status === "đang pha chế") {
    return callTool("add_item", { order_id: order.order_id, item: itemInSentence(question)!, quantity: 1 });
  }
  if (tool === "add_item") return answer(`Dạ Mộc đã thêm vào đơn ${order.order_id}. Đơn giờ gồm: ${order.items!.join(", ")}, vẫn đang pha chế ạ.`);
  return answer(`Dạ đơn ${order.order_id} (${order.items!.join(", ")}) bạn đặt ${order.placed_at} hiện ${order.status} ạ.`);
}
