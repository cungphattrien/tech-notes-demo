// Approach 3: agent — the model picks the next step itself and calls tools, looping until the job is done.
//
// This episode does not call a real LLM yet: `fakeModel` returns exactly the kind of response that an LLM with tool calling
// would return (a tool call, or a text answer), following a script for one message. The goal is to see
// the shape of the loop. Episodes 2–3 replace it with a real LLM; the loop below stays the same.
import { addItem, findOrderByPhone, getOrder } from "./shop.ts";

type ToolCall = { type: "tool"; name: string; input: Record<string, string | number> };
type FinalAnswer = { type: "text"; text: string };
type Step = ToolCall | FinalAnswer;
type HistoryEntry = { role: "customer" | "model" | "tool"; content: string };

// The tools the agent is allowed to use.
const tools: Record<string, (input: Record<string, string | number>) => string> = {
  find_order_by_phone: ({ phone }) => {
    const order = findOrderByPhone(String(phone));
    return order ? `Tìm thấy đơn ${order.id}.` : "Không tìm thấy đơn nào với số này.";
  },
  get_order: ({ id }) => getOrder(Number(id)),
  add_item: ({ id, item }) => addItem(Number(id), String(item)),
};

// Fake model: looks at the history and decides the next step.
function fakeModel(history: HistoryEntry[]): Step {
  const last = history.at(-1)!;
  const toolResults = history.filter((entry) => entry.role === "tool").length;
  if (toolResults === 0) return { type: "tool", name: "find_order_by_phone", input: { phone: "0901000001" } };
  if (toolResults === 1) {
    const id = last.content.match(/\d{4}/)?.[0] ?? "";
    return { type: "tool", name: "get_order", input: { id } };
  }
  if (toolResults === 2 && last.content.includes("đang pha chế")) {
    return { type: "tool", name: "add_item", input: { id: 1041, item: "bánh mì trứng" } };
  }
  return {
    type: "text",
    text: "Đơn 1041 của bạn vẫn đang pha chế nên chưa giao ạ. Mộc đã thêm 1 bánh mì trứng vào đơn, sẽ giao cùng lúc nhé!",
  };
}

export function runAgent(message: string, maxSteps = 5): string {
  const history: HistoryEntry[] = [{ role: "customer", content: message }];
  for (let step = 1; step <= maxSteps; step += 1) {
    const decision = fakeModel(history);
    if (decision.type === "text") {
      console.log(`[step ${step}] answer the customer`);
      return decision.text;
    }
    const result = tools[decision.name](decision.input);
    console.log(`[step ${step}] call ${decision.name}(${JSON.stringify(decision.input)}) → ${result}`);
    history.push({ role: "model", content: `${decision.name} ${JSON.stringify(decision.input)}` });
    history.push({ role: "tool", content: result });
  }
  return "Xin lỗi, Mộc cần nhân viên hỗ trợ thêm cho yêu cầu này."; // step limit
}

const message = "Đơn của em sđt 0901000001 giao chưa, nếu chưa thì thêm 1 bánh mì trứng nhé";
console.log(`Customer: ${message}\n`);
const answer = runAgent(message);
console.log(`\nMộc: ${answer}`);
