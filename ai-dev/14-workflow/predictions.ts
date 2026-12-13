// A "guess first" log: write down what you think AI will do BEFORE it does it, then settle the result afterwards. The purpose is to keep you understanding
// the problem: if you guess mostly right, you understand; if you are wrong a lot, that is where you should stop and read.
// Stored in a JSON Lines file. Run: node predictions.ts record "task" "prediction"  |  settle <number> right|wrong|partial "note"  |  summary
import { existsSync, readFileSync, writeFileSync } from "node:fs";

export type Result = "right" | "wrong" | "partial";
export type Item = { id: number; task: string; prediction: string; result?: Result; note?: string };

export const readLog = (text: string): Item[] => text.split(/\r?\n/).filter(Boolean).map((d) => JSON.parse(d) as Item);
export const writeLog = (items: Item[]): string => items.map((m) => JSON.stringify(m)).join("\n") + "\n";

export function record(items: Item[], task: string, prediction: string): Item[] {
  if (prediction.trim().length < 10) throw new Error("The prediction is too short: write at least one sentence saying what you think AI will do and what the result will look like.");
  return [...items, { id: (items.at(-1)?.id ?? 0) + 1, task, prediction }];
}

export function settle(items: Item[], id: number, result: Result, note = ""): Item[] {
  const item = items.find((m) => m.id === id);
  if (!item) throw new Error(`There is no item number ${id}.`);
  if (item.result) throw new Error(`Item ${id} is already settled as "${item.result}" and cannot be changed after the result is known.`);
  if (result !== "right" && note.trim() === "") throw new Error("A wrong or partly right guess must have a note saying why: that is the most valuable part.");
  return items.map((m) => (m.id === id ? { ...m, result, note } : m));
}

export function summarize(items: Item[]): string[] {
  const done = items.filter((m) => m.result);
  const count = (k: Result) => done.filter((m) => m.result === k).length;
  const lines = [`${items.length} items, ${done.length} settled, ${items.length - done.length} not settled.`];
  if (done.length > 0) lines.push(`Guessed right ${count("right")}, partly right ${count("partial")}, wrong ${count("wrong")} (${Math.round((count("right") / done.length) * 100)}% completely right).`);
  for (const m of done.filter((x) => x.result !== "right")) lines.push(`  #${m.id} ${m.task}: ${m.result}. ${m.note}`);
  return lines;
}

if (process.argv[1]?.endsWith("predictions.ts")) {
  const file = process.env.PREDICTIONS_FILE ?? "predictions.jsonl";
  const [command, ...rest] = process.argv.slice(2);
  const items = existsSync(file) ? readLog(readFileSync(file, "utf8")) : [];
  if (command === "record") writeFileSync(file, writeLog(record(items, rest[0] ?? "", rest[1] ?? "")));
  else if (command === "settle") writeFileSync(file, writeLog(settle(items, Number(rest[0]), rest[1] as Result, rest[2])));
  else if (command === "summary") for (const d of summarize(items)) console.log(d);
  else throw new Error('Usage: record "<task>" "<prediction>" | settle <number> right|wrong|partial "<note>" | summary');
}
