// Remember answers to avoid calling the model: the wrong way (by message content) and the right way (only general questions). Run: node try-shorter-answers.ts
import { GeneralQuestionCache, MessageContentCache } from "./src/answer-cache.ts";

const ask = "Đơn của em đâu rồi?";
let turn = 0;
const callCount = () => turn++;

console.log("The wrong way: remember by message content");
const wrong = new MessageContentCache();
console.log(`  Customer 0901000002 asks "${ask}" -> ${wrong.ask("0901000002", ask, callCount)}`);
console.log(`  Customer 0901000003 asks "${ask}" -> ${wrong.ask("0901000003", ask, callCount)}  (${turn} model calls)`);

turn = 0;
console.log("The right way: remember only general questions");
const right = new GeneralQuestionCache();
console.log(`  Customer 0901000002 asks "${ask}" -> ${right.ask("0901000002", ask, 0, callCount)}`);
console.log(`  Customer 0901000003 asks "${ask}" -> ${right.ask("0901000003", ask, 1, callCount)}`);
const timePrefix = "Quán mấy giờ đóng cửa vậy?";
const before = turn;
for (let i = 0; i < 3; i++) right.ask(`09010000${10 + i}`, timePrefix, 10 + i, callCount);
console.log(`  Three other customers ask "${timePrefix}" -> ${turn - before} model calls (a general question is only called once)`);
