// The order server with validated configuration. Run: npm start  (that is node --env-file=.env src/server.ts)
import { timingSafeEqual } from "node:crypto";
import { readFileSync } from "node:fs";
import { createServer } from "node:http";

import { ConfigError, loadConfig, describeConfig, type Config } from "./config.ts";

let config: Config;
try {
  config = loadConfig();
} catch (problems) {
  if (!(problems instanceof ConfigError)) throw problems;
  console.error(problems.message);
  process.exit(1);
}

const LEVELS = ["debug", "info", "warn", "error"];
const writeLog = (section: string, content: string) => {
  if (LEVELS.indexOf(section) >= LEVELS.indexOf(config.LOG_LEVEL)) console.log(`[${section}] ${content}`);
};

// Compare keys with timingSafeEqual: the comparison time does not reveal how many characters of the key are right.
const keyIsValid = (header: string | undefined) => {
  const received = Buffer.from(header ?? "");
  const that = Buffer.from(`Bearer ${config.ORDER_API_KEY}`);
  return received.length === that.length && timingSafeEqual(received, that);
};

const orderList = JSON.parse(readFileSync(config.ORDERS_FILE, "utf8"));

const server = createServer((request, response) => {
  if (config.LOG_REQUESTS) writeLog("info", `${request.method} ${request.url}`);
  if (request.url === "/orders" && request.method === "GET") {
    return void response.writeHead(200, { "content-type": "application/json" }).end(JSON.stringify(orderList));
  }
  if (request.url === "/orders" && request.method === "POST") {
    if (!keyIsValid(request.headers.authorization)) return void response.writeHead(401).end("Wrong key");
    return void response.writeHead(201).end("Order received");
  }
  response.writeHead(404).end();
});

server.listen(config.PORT, () => {
  writeLog("info", `Server listening on port ${config.PORT}`);
  writeLog("debug", `Configuration: ${JSON.stringify(describeConfig(config))}`);
});
