// A question that needs 4 model calls, but only 2 are allowed, to see how the agent stops.
import { runAgent } from "./agent.ts";

const question = "Em đặt sáng nay, sđt 0901000001. Nếu đơn chưa giao thì thêm giúp em một bạc xỉu nhé";
const outcome = await runAgent(question, 2);
console.log(`Customer: ${question}`);
for (const line of outcome.log) console.log(`  ${line}`);
console.log(`Mộc:      ${outcome.answer}`);
