// The first version of the order server: reads process.env directly everywhere. Run: node src/server-naive.ts
import { createServer } from "node:http";
import { readFileSync } from "node:fs";

const port = Number(process.env.PORT ?? 3000);
const details = Boolean(process.env.LOG_REQUESTS);
const orderList = JSON.parse(readFileSync(process.env.ORDERS_FILE ?? "data/orders.json", "utf8"));

const server = createServer((request, response) => {
  if (details) console.log(`${request.method} ${request.url}`);
  if (request.url === "/orders" && request.method === "GET") {
    return void response.writeHead(200, { "content-type": "application/json" }).end(JSON.stringify(orderList));
  }
  if (request.url === "/orders" && request.method === "POST") {
    // The website sends "Authorization: Bearer <key>". Compare it with the key from the environment variable.
    if (request.headers.authorization !== "Bearer " + process.env.ORDER_API_KEY) {
      return void response.writeHead(401).end("Wrong key");
    }
    return void response.writeHead(201).end("Order received");
  }
  response.writeHead(404).end();
});

server.listen(port, () => console.log(`Server listening on port ${(server.address() as { port: number }).port}`));
