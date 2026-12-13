// Read the .cpuprofile written by `node --cpu-prof` and print the most time-consuming functions ("self" time: child functions not counted).
// Run: node read-profile.ts <file.cpuprofile>
import { readFileSync } from "node:fs";

type Node = { id: number; callFrame: { functionName: string; url: string; lineNumber: number } };
type Profile = { nodes: Node[]; samples: number[]; timeDeltas: number[] };

const file = process.argv[2];
if (!file) throw new Error("Usage: node read-profile.ts <file.cpuprofile>");
const profile: Profile = JSON.parse(readFileSync(file, "utf8"));

const nodeById = new Map(profile.nodes.map((node) => [node.id, node]));
const microsecondsByFunction = new Map<string, number>();
// Sample i lasts timeDeltas[i + 1] microseconds (until the next sample is taken).
profile.samples.forEach((nodeId, i) => {
  const { functionName, url, lineNumber } = nodeById.get(nodeId)!.callFrame;
  const name = `${functionName || "(anonymous)"} ${url.split("/").slice(-2).join("/")}:${lineNumber + 1}`;
  microsecondsByFunction.set(name, (microsecondsByFunction.get(name) ?? 0) + (profile.timeDeltas[i + 1] ?? 0));
});

const total = [...microsecondsByFunction.values()].reduce((a, b) => a + b, 0);
const top = [...microsecondsByFunction].sort((a, b) => b[1] - a[1]).slice(0, 5);
for (const [name, microseconds] of top) console.log(`${String(Math.round(microseconds / 1000)).padStart(6)} ms  ${((microseconds / total) * 100).toFixed(1).padStart(5)}%  ${name}`);
