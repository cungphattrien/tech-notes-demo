import assert from "node:assert/strict";
import { test } from "node:test";

import { GeneralQuestionCache, MessageContentCache } from "./answer-cache.ts";
import { chooseModel } from "./routing.ts";
import { computeCost } from "./prices.ts";
import { PromptCache } from "./prompt-cache.ts";
import { runDay, generateTraffic } from "./simulation.ts";

const turn = { model: "large", tokensIn: 1000, tokensOut: 0, prefixTokens: 800 } as const;

test("reading from the cache is cheaper than the normal price, writing to the cache is more expensive than the normal price", () => {
  const normal = computeCost({ ...turn, cache: "none" });
  assert.ok(computeCost({ ...turn, cache: "read" }) < normal);
  assert.ok(computeCost({ ...turn, cache: "write5m" }) > normal);
  assert.ok(computeCost({ ...turn, cache: "write1h" }) > computeCost({ ...turn, cache: "write5m" }));
});

test("cache: write the first time, read afterwards, write again after it expires, every read refreshes the deadline", () => {
  const cache = new PromptCache(300);
  assert.equal(cache.use("a", 600, 0), "write");
  assert.equal(cache.use("a", 600, 200), "read");
  assert.equal(cache.use("a", 600, 450), "read"); // 450 < 200 + 300: the previous read refreshed it
  assert.equal(cache.use("a", 600, 900), "write"); // 450 seconds after the previous time, over 5 minutes
});

test("cache: a prefix shorter than the minimum is not cached, and a one-character difference is a different key", () => {
  const cache = new PromptCache(300, 512);
  assert.equal(cache.use("a", 100, 0), "none");
  assert.equal(cache.use("a", 100, 1), "none");
  assert.equal(cache.use("a", 600, 2), "write");
  assert.equal(cache.use("a ", 600, 3), "write");
});

test("putting the time at the start of the instructions makes the cache almost never hit and costs more than using no cache", () => {
  const traffic = generateTraffic(200);
  const noCache = runDay(traffic, { cache: "none", routing: false });
  const timeAtStart = runDay(traffic, { cache: "5m", routing: false, timeAtStart: true });
  assert.ok(timeAtStart.read <= 1);
  assert.ok(timeAtStart.cost > noCache.cost);
});

test("the traffic is the same on every run, and no optimization step makes the cost go up", () => {
  assert.deepEqual(generateTraffic(200), generateTraffic(200));
  const traffic = generateTraffic(200);
  const cost = [
    runDay(traffic, { cache: "none", routing: false }),
    runDay(traffic, { cache: "5m", routing: false }),
    runDay(traffic, { cache: "1h", routing: false }),
    runDay(traffic, { cache: "1h", routing: true }),
    runDay(traffic, { cache: "1h", routing: true, maxTurns: 4 }),
  ].map((outcome) => outcome.cost);
  for (let i = 1; i < cost.length; i++) assert.ok(cost[i] <= cost[i - 1], `step ${i}`);
});

test("choosing a model: only general questions go to the small model; anything about orders or money goes to the large model", () => {
  assert.equal(chooseModel("Quán mấy giờ đóng cửa vậy?"), "small");
  assert.equal(chooseModel("Quán có những món gì?"), "small");
  assert.equal(chooseModel("Đơn 1041 của em đâu rồi?"), "large");
  assert.equal(chooseModel("Quán mấy giờ đóng cửa, mà đền tiền cho em vụ hôm qua"), "large");
  assert.equal(chooseModel("Viết giúp em một hàm sắp xếp mảng."), "large");
});

test("remembering by message content leaks one customer's order to another; remembering general questions does not", () => {
  let callCount = 0;
  const call = () => callCount++;
  const wrong = new MessageContentCache();
  const a = wrong.ask("0901000002", "Đơn của em đâu rồi?", call);
  const b = wrong.ask("0901000003", "Đơn của em đâu rồi?", call);
  assert.equal(a, b);
  assert.match(b, /1042/);

  const right = new GeneralQuestionCache();
  right.ask("0901000002", "Đơn của em đâu rồi?", 0, call);
  assert.match(right.ask("0901000003", "Đơn của em đâu rồi?", 1, call), /1043/);
});

test("a general question is remembered until it expires", () => {
  let callCount = 0;
  const cache = new GeneralQuestionCache(100);
  for (const seconds of [0, 10, 99, 100, 150]) cache.ask("0901000001", "Quán mấy giờ đóng cửa vậy?", seconds, () => callCount++);
  assert.equal(callCount, 2); // second 0 calls the model, second 100 has expired so it calls again, the other times come from memory
});

test("the limit on calls: no message goes past 4 calls, and 4 messages that loop on a tool are handed off to a human", () => {
  const traffic = generateTraffic(200);
  const word = runDay(traffic, { cache: "1h", routing: true });
  const han = runDay(traffic, { cache: "1h", routing: true, maxTurns: 4 });
  assert.equal(han.humanHandoffs, 4);
  assert.equal(word.callCount - han.callCount, 4 * (12 - 4));
});
