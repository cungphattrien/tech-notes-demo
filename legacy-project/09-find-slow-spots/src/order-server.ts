import { randomUUID } from "node:crypto";
import { createServer, type IncomingMessage, type Server, type ServerResponse } from "node:http";

import { createLogger, describeError, type Logger } from "./logger.ts";
import { reportByCustomer } from "./report.ts";
import { listIssues, newOrderSchema } from "./order-schema.ts";
import { listOrders, type Order } from "./orders.ts";

const JSON_HEADERS = { "content-type": "application/json; charset=utf-8" };
const MAX_BODY_BYTES = 100_000;

// HTTP server for orders. Every request gets a short id (requestId) that is attached to all of its log lines.
export function createOrderServer(orders: Order[], logger: Logger = createLogger()): Server {
  return createServer(async (request, response) => {
    const requestId = randomUUID().slice(0, 8);
    const log = logger.child({ requestId, method: request.method, path: request.url });
    const startedAt = performance.now();

    // One summary line per request: status code and processing time. 4xx is the sender's fault
    // so it is only a warn; 5xx is the server's fault so it is an error.
    response.on("finish", () => {
      const status = response.statusCode;
      const level = status >= 500 ? "error" : status >= 400 ? "warn" : "info";
      log[level]("request", { status, ms: Math.round(performance.now() - startedAt) });
    });

    try {
      await route(request, response, orders, log);
    } catch (error) {
      // Unexpected error: write full details to the log, but give the caller only an id to look up.
      log.error("unexpected error", { error: describeError(error) });
      if (response.headersSent) response.end();
      else sendError(response, 500, "Server error", { errorId: requestId });
    }
  });
}

async function route(request: IncomingMessage, response: ServerResponse, orders: Order[], log: Logger): Promise<void> {
  if (request.url === "/orders" && request.method === "POST") return receiveOrder(request, response, orders, log);
  if (request.url === "/orders") return sendOrderList(response, orders);
  if (request.url === "/report") return sendReport(response, orders);
  response.writeHead(404).end();
}

async function receiveOrder(request: IncomingMessage, response: ServerResponse, orders: Order[], log: Logger): Promise<void> {
  const body = await readBody(request);
  if (body === null) {
    log.warn("order rejected", { reason: "body too large", limitBytes: MAX_BODY_BYTES });
    return sendError(response, 413, "The request body is too large");
  }

  let data: unknown;
  try {
    data = JSON.parse(body);
  } catch {
    log.warn("order rejected", { reason: "not JSON", length: body.length });
    return sendError(response, 400, "The request body is not valid JSON");
  }

  const result = newOrderSchema.safeParse(data);
  if (!result.success) {
    // Log field names and reasons, not the values the customer sent: phone number and name are personal data.
    const issues = listIssues(result.error);
    log.warn("order rejected", { reason: "invalid data", details: issues });
    return sendError(response, 400, "Invalid order", { details: issues });
  }

  const order: Order = {
    id: Math.max(0, ...orders.map((existing) => existing.id)) + 1,
    createdAt: new Date().toISOString(),
    source: "web",
    ...result.data,
  };
  orders.push(order);
  log.info("order accepted", { orderId: order.id, itemCount: order.items.length });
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

function sendError(response: ServerResponse, status: number, message: string, extra: object = {}): void {
  response.writeHead(status, JSON_HEADERS).end(JSON.stringify({ error: message, ...extra }));
}

function sendOrderList(response: ServerResponse, orders: Order[]): void {
  // No try/catch here any more: if listOrders throws, the outer wrapper logs it and returns 500.
  // Build the content first, then writeHead(200): once a 200 has been sent it cannot become a 500.
  const orderListJson = JSON.stringify(listOrders(orders), null, 2);
  response.writeHead(200, JSON_HEADERS).end(orderListJson);
}

// Total spending per customer, for the shop owner's management page.
function sendReport(response: ServerResponse, orders: Order[]): void {
  response.writeHead(200, JSON_HEADERS).end(JSON.stringify(reportByCustomer(orders)));
}
