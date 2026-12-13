// Simulate one day at the Mộc shop: 200 messages from 60 customers, then compute the cost for each way of operating.
// No real model is called: the token counts are estimates and the price table is an assumption. What matters is the DIFFERENCE between the ways.
import { chooseModel } from "./routing.ts";
import { type CallRecord, computeCost, type Model } from "./prices.ts";
import { PREFIX } from "./policy.ts";
import { PromptCache } from "./prompt-cache.ts";
import { estimateTokens } from "./token.ts";

export type Kind = "track-order" | "menu" | "opening-hours" | "refund" | "out-of-scope";
export type Request = { seconds: number; customer: string; kind: Kind; message: string };

const MESSAGES: Record<Kind, string[]> = {
  "track-order": ["Đơn 1041 của em đâu rồi?", "Đơn 1042 khi nào tới vậy quán?", "Đơn 1043 đã giao chưa?"],
  "menu": ["Quán có những món gì?", "Quán có món gì uống với bánh không?"],
  "opening-hours": ["Quán mấy giờ đóng cửa vậy?", "Giờ mở cửa của quán thế nào?"],
  "refund": ["Em muốn hoàn tiền đơn 1041.", "Giao trễ quá, quán đền tiền cho em đi."],
  "out-of-scope": ["Hôm nay Hà Nội có mưa không?", "Viết giúp em một hàm sắp xếp mảng."],
};
const WEIGHTS: [Kind, number][] = [["track-order", 45], ["menu", 20], ["opening-hours", 15], ["refund", 10], ["out-of-scope", 10]];
// Output tokens of each model call for each kind of message (estimates). "track-order" has two calls: a tool call, then the answer.
const OUTPUT_TOKENS: Record<Kind, number[]> = { "track-order": [30, 70], "menu": [90], "opening-hours": [45], "refund": [60], "out-of-scope": [40] };

function seededRandom(seed: number): () => number {
  let a = seed;
  return () => {
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

// Peak hours: morning, noon, afternoon, evening. Each element is [start hour, end hour, weight].
const TIME_WINDOWS = [[7, 9, 3], [11, 13, 5], [15, 17, 2], [19, 21, 1]];

export function generateTraffic(requestCount = 200, seed = 2026): Request[] {
  const random = seededRandom(seed);
  const totalWeight = TIME_WINDOWS.reduce((t, k) => t + k[2], 0);
  const list: Request[] = [];
  for (let i = 0; i < requestCount; i++) {
    let r = random() * totalWeight;
    const frame = TIME_WINDOWS.find((k) => (r -= k[2]) < 0) ?? TIME_WINDOWS[0];
    const seconds = Math.floor((frame[0] + random() * (frame[1] - frame[0])) * 3600);
    let p = random() * 100;
    const kind = WEIGHTS.find(([, w]) => (p -= w) < 0)?.[0] ?? "track-order";
    const messages = MESSAGES[kind];
    const customer = `09010000${String(1 + Math.floor(random() * 60)).padStart(2, "0")}`;
    list.push({ seconds, customer, kind, message: messages[Math.floor(random() * messages.length)] });
  }
  return list.sort((a, b) => a.seconds - b.seconds);
}

export type OperatingMode = {
  cache: "none" | "5m" | "1h";
  routing: boolean;
  /** The maximum number of model calls for one message. If not set, a "tool loop" message runs all 12 calls. */
  maxTurns?: number;
  /** A common mistake: putting the current time at the START of the instructions, making the prefix different on every call and breaking the cache. */
  timeAtStart?: boolean;
};
export type Result = { cost: number; callCount: number; read: number; write: number; none: number; humanHandoffs: number };

const LOOP_TURNS = 12; // one message makes the agent call the same tool again and again (simulating a loop bug)

export function runDay(traffic: Request[], way: OperatingMode): Result {
  const ttl = way.cache === "1h" ? 3600 : 300;
  const caches: Record<Model, PromptCache> = { large: new PromptCache(ttl), small: new PromptCache(ttl) };
  const outcome: Result = { cost: 0, callCount: 0, read: 0, write: 0, none: 0, humanHandoffs: 0 };
  traffic.forEach((request, i) => {
    const model: Model = way.routing ? chooseModel(request.message) : "large";
    const isLooping = i % 50 === 7; // 4 of the 200 messages make the agent loop on a tool
    const tokensOut = isLooping ? Array<number>(LOOP_TURNS).fill(30) : OUTPUT_TOKENS[request.kind];
    const max = way.maxTurns ?? Infinity;
    const turnCount = Math.min(tokensOut.length, max);
    if (tokensOut.length > max) outcome.humanHandoffs++;
    let variablePart = estimateTokens(request.message); // the part that changes with the message; each later call adds ~80 tokens of tool result
    for (let l = 0; l < turnCount; l++) {
      const timePrefix = way.timeAtStart ? `Bây giờ là ${new Date((request.seconds + l) * 1000).toISOString().slice(11, 19)}.\n` : "";
      const prefix = timePrefix + PREFIX;
      const prefixTokens = estimateTokens(prefix);
      const turn: CallRecord = { model, tokensIn: prefixTokens + variablePart, tokensOut: tokensOut[l], prefixTokens, cache: "none" };
      if (way.cache !== "none") {
        const cacheOutcome = caches[model].use(`${model}|${prefix}`, prefixTokens, request.seconds + l);
        turn.cache = cacheOutcome === "read" ? "read" : cacheOutcome === "write" ? (way.cache === "1h" ? "write1h" : "write5m") : "none";
        outcome[cacheOutcome]++;
      }
      outcome.cost += computeCost(turn);
      outcome.callCount++;
      variablePart += 80;
    }
  });
  return outcome;
}
