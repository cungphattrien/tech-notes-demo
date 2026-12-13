// Import a big file: repeat the 9 data lines of legacy-orders.csv 400 times (3.600 lines) and measure the time. Run: node measure-speed.ts
import { readFileSync } from "node:fs";

import { importCsv } from "./src/import-csv.ts";

const [headings, ...lines] = readFileSync("src/legacy-orders.csv", "utf8").trim().split(/\r?\n/);
const bigFile = [headings, ...Array.from({ length: 400 }, () => lines).flat()].join("\n");

const startedAt = performance.now();
const { valid, rejected } = importCsv(bigFile);
console.log(`${valid.length + rejected.length} lines: ${valid.length} valid, ${rejected.length} rejected, took ${Math.round(performance.now() - startedAt)} ms`);
