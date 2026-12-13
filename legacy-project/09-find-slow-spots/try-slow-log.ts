// The server with logging (episode 8) gets the /report route, with 50.000 orders in memory. Call both routes and look at the "request" log lines. Run: node try-slow-log.ts
import type { AddressInfo } from "node:net";

import { createLogger } from "./src/logger.ts";
import { createOrderServer } from "./src/order-server.ts";
import { createOrder } from "./src/generate-data.ts";

const logLine: string[] = [];
const server = createOrderServer(createOrder(50_000, 20_000), createLogger((row) => logLine.push(row)));
await new Promise<void>((resolve) => server.listen(0, resolve));
const base = `http://localhost:${(server.address() as AddressInfo).port}`;

for (const filePath of ["/orders", "/report"]) await (await fetch(base + filePath)).text();
server.close();
for (const row of logLine) {
  const { level, msg, path, status, ms } = JSON.parse(row);
  if (msg === "request") console.log(JSON.stringify({ level, msg, path, status, ms }));
}
