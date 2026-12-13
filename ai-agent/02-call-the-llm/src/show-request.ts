// Print what is sent to the model when a customer asks about order 1041.
// No key needed: it only builds the request, it does not send it.
import { MODEL } from "./call-llm.ts";
import { SYSTEM_V2 } from "./prompts.ts";

const request = {
  model: MODEL,
  max_tokens: 16000,
  system: SYSTEM_V2,
  messages: [{ role: "user", content: "Đơn 1041 của em giao chưa ạ?" }],
};

const json = JSON.stringify(request);
console.log(`The request is ${json.length} characters long and contains: ${Object.keys(request).join(", ")}.`);
const orderId = SYSTEM_V2.match(/\b\d{4}\b/g) ?? [];
console.log(`Does the system prompt contain any order code (4 digits)? ${orderId.length ? orderId.join(", ") : "no"}`);
console.log(`Information about order 1041 appears in: ${json.split("1041").length - 1} place(s), the customer's question.`);
