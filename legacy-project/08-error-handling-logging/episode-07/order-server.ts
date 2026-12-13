import { createServer, type IncomingMessage, type Server, type ServerResponse } from "node:http";

import { listIssues, newOrderSchema } from "../src/order-schema.ts";
import { listOrders, type Order } from "../src/orders.ts";

const JSON_HEADERS = { "content-type": "application/json; charset=utf-8" };
const TEXT_HEADERS = { "content-type": "text/plain; charset=utf-8" };
const MAX_BODY_BYTES = 100_000;

// HTTP server for orders. It receives normalized orders, does not read files and does not open a port itself.
export function createOrderServer(orders: Order[]): Server {
  return createServer(async (request, response) => {
    if (request.url === "/orders" && request.method === "POST") return receiveOrder(request, response, orders);
    if (request.url === "/orders") return sendOrderList(response, orders);
    response.writeHead(404).end();
  });
}

async function receiveOrder(request: IncomingMessage, response: ServerResponse, orders: Order[]): Promise<void> {
  const body = await readBody(request);
  if (body === null) return sendError(response, 413, "The request body is too large");

  let data: unknown;
  try {
    data = JSON.parse(body);
  } catch {
    return sendError(response, 400, "The request body is not valid JSON");
  }

  const result = newOrderSchema.safeParse(data);
  if (!result.success) return sendError(response, 400, "Invalid order", listIssues(result.error));

  const order: Order = {
    id: Math.max(0, ...orders.map((existing) => existing.id)) + 1,
    createdAt: new Date().toISOString(),
    source: "web",
    ...result.data,
  };
  orders.push(order);
  response.writeHead(201, JSON_HEADERS).end(JSON.stringify({ id: order.id }));
}

// Read at most MAX_BODY_BYTES; if more is sent, return null so the caller rejects the request.
async function readBody(request: IncomingMessage): Promise<string | null> {
  let body = "";
  for await (const chunk of request) {
    body += chunk;
    if (body.length > MAX_BODY_BYTES) return null;
  }
  return body;
}

function sendError(response: ServerResponse, status: number, message: string, details?: unknown): void {
  response.writeHead(status, JSON_HEADERS).end(JSON.stringify({ error: message, ...(details ? { details: details } : {}) }));
}

function sendOrderList(response: ServerResponse, orders: Order[]): void {
  try {
    const orderListJson = JSON.stringify(listOrders(orders), null, 2);
    response.writeHead(200, JSON_HEADERS).end(orderListJson);
  } catch (error) {
    console.error(error);
    response.writeHead(500, TEXT_HEADERS).end("Server error");
  }
}
