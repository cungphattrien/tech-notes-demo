// Run: node src/ask-moc.ts [v1|v2]
//   v1: the system prompt only has the role
//   v2: the system prompt has the shop info, may say "chưa tra được" (cannot look it up yet), plus a final check layer
import { hasKey, askLLM, MODEL } from "./call-llm.ts";
import { blockMadeUpStatus } from "./check-fabrication.ts";
import { SYSTEM_V1, SYSTEM_V2 } from "./prompts.ts";

const QUESTIONS = [
  "Quán mở cửa mấy giờ vậy ạ?",
  "co ship qua quan 7 ko shop",
  "Giá cà phê muối bao nhiêu?",
  "Đơn 1041 của em giao chưa ạ?",
];

const promptVersion = process.argv[2] === "v1" ? "v1" : "v2";
const system = promptVersion === "v1" ? SYSTEM_V1 : SYSTEM_V2;

console.log(
  hasKey()
    ? `Calling the real Claude (${MODEL}), system prompt ${promptVersion}\n`
    : `OFFLINE mode (simulated, not a real model), system prompt ${promptVersion}\n`,
);

for (const question of QUESTIONS) {
  const results = await askLLM(system, question);
  const last = promptVersion === "v2" ? blockMadeUpStatus(results.text) : { text: results.text, blocked: false };
  console.log(`Customer: ${question}`);
  console.log(`Mộc:      ${last.text}${last.blocked ? "   [blocked a guess about the order status]" : ""}`);
  if (!results.offline) {
    console.log(`          (stop_reason: ${results.stopReason}, tokens in/out: ${results.inputTokens}/${results.outputTokens})`);
  }
  console.log();
}
