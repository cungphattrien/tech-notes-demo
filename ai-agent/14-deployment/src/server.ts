// An HTTP server wrapped around the switchboard of episode 13: it receives the customer's message, and has everything a service that runs for real needs:
// health checks, rate limiting, size limiting, the agent off switch, metrics, and graceful shutdown.
import { timingSafeEqual } from "node:crypto";
import { createServer, type IncomingMessage, type Server, type ServerResponse } from "node:http";
import type { Config } from "./config.ts";
import type { Log } from "./log.ts";
import type { Meter } from "./meter.ts";
import type { Switchboard } from "./switchboard.ts";

export type ServiceHandle = { server: Server; stop: (drainWaitMs?: number) => Promise<void> };

const CONVERSATION_ID = /^[\w-]{1,64}$/;
const MAX_BODY_BYTES = 10_000;
const sleep = (ms: number) => new Promise<void>((r) => setTimeout(r, ms));

function send(res: ServerResponse, statusCode: number, content: unknown): void {
  res.writeHead(statusCode, { "content-type": "application/json; charset=utf-8" }).end(JSON.stringify(content));
}

async function readBody(req: IncomingMessage): Promise<string | null> {
  let total = 0;
  const piece: Buffer[] = [];
  for await (const m of req) {
    total += (m as Buffer).length;
    if (total > MAX_BODY_BYTES) return null;
    piece.push(m as Buffer);
  }
  return Buffer.concat(piece).toString("utf8");
}

export function createService(opts: { config: Config; switchboard: Switchboard; meter: Meter; log: Log; clock?: () => number }): ServiceHandle {
  const { config, switchboard, meter, log } = opts;
  const clock = opts.clock ?? Date.now;
  const recentRequests = new Map<string, number[]>(); // conversationId → the timestamps within the last 60 seconds
  let inUse = false;

  const isAdminKeyCorrect = (header: string | string[] | undefined) => {
    const provided = Buffer.from(typeof header === "string" ? header : "");
    const that = Buffer.from(config.ADMIN_KEY);
    return provided.length === that.length && timingSafeEqual(provided, that);
  };

  const overLimit = (conversationId: string): boolean => {
    const now = clock();
    const turns = (recentRequests.get(conversationId) ?? []).filter((t) => now - t < 60_000);
    if (turns.length >= config.LIMIT_PER_MINUTE) {
      recentRequests.set(conversationId, turns);
      return true;
    }
    turns.push(now);
    recentRequests.set(conversationId, turns);
    return false;
  };

  async function handleMessage(req: IncomingMessage, res: ServerResponse): Promise<void> {
    if (inUse) return send(res, 503, { error: "in-use" });
    const body = await readBody(req);
    if (body === null) {
      meter.rejectedLength++;
      return send(res, 413, { error: "body-too-large" });
    }
    let rawInput: { conversationId?: unknown; message?: unknown };
    try {
      rawInput = JSON.parse(body);
    } catch {
      return send(res, 400, { error: "bad-json" });
    }
    const { conversationId, message } = rawInput;
    if (typeof conversationId !== "string" || !CONVERSATION_ID.test(conversationId)) return send(res, 400, { error: "bad-conversation-id" });
    if (typeof message !== "string" || message.trim() === "") return send(res, 400, { error: "empty-message" });
    if (message.length > config.MAX_MESSAGE_LENGTH) {
      meter.rejectedLength++;
      log.record({ kind: "reject-length", conversationId, length: message.length });
      return send(res, 413, { error: "message-too-long", max: config.MAX_MESSAGE_LENGTH });
    }
    if (overLimit(conversationId)) {
      meter.rejectedLimit++;
      log.record({ kind: "reject-limit", conversationId });
      return send(res, 429, { error: "too-many-messages", retryAfter: "60s" });
    }

    meter.messageCount++;
    const startedAt = clock();
    if (config.MODEL_LATENCY_MS > 0) await sleep(config.MODEL_LATENCY_MS); // the place where a real service would call the model
    const before = switchboard.tickets.length;
    const alreadyHandedOff = (switchboard.conversation.get(conversationId)?.status ?? "agent") !== "agent";
    const answer = config.AGENT_OFF ? switchboard.handOffDirectly(conversationId, message) : switchboard.customer(conversationId, message);
    if (switchboard.tickets.length > before) meter.recordHandoff(switchboard.tickets[switchboard.tickets.length - 1]!.reason);
    else if (alreadyHandedOff) meter.stayedSilent++; // the conversation is already with a real person, the agent only says "already handed off"
    else meter.answered++;
    meter.recordLatency(clock() - startedAt);
    send(res, 200, { answer });
  }

  const server = createServer(async (req, res) => {
    try {
      if (req.url === "/healthz" && req.method === "GET") return send(res, 200, { ok: true }); // the process is still alive
      if (req.url === "/readyz" && req.method === "GET") return send(res, inUse ? 503 : 200, { ready: !inUse });
      if (req.url === "/metrics" && req.method === "GET") {
        if (!isAdminKeyCorrect(req.headers["x-admin-key"])) return send(res, 401, { error: "wrong-key" });
        return send(res, 200, { agentOff: config.AGENT_OFF, ...meter.summary() });
      }
      if (req.url === "/message" && req.method === "POST") return await handleMessage(req, res);
      send(res, 404, { error: "not-found" });
    } catch (error) {
      meter.internalErrors++;
      log.record({ kind: "internal-error", notice: error instanceof Error ? error.message : "unknown" });
      if (!res.headersSent) send(res, 500, { error: "internal-error" }); // the customer does not see a stack trace
    }
  });

  /**
   * Graceful shutdown. Step 1: mark "not ready" (/readyz returns 503) then wait `drainWaitMs` so the load balancer can stop sending work here.
   * Step 2: stop accepting new connections and wait for the requests being processed to finish. Connections that have finished but are still open (keep-alive)
   * must be closed straight away, otherwise server.close() waits for Node's whole keep-alive timeout.
   */
  const stop = async (drainWaitMs = 0) => {
    inUse = true;
    if (drainWaitMs > 0) await sleep(drainWaitMs);
    await new Promise<void>((done, reject) => {
      const timer = setInterval(() => server.closeIdleConnections(), 50);
      server.close((error) => {
        clearInterval(timer);
        error ? reject(error) : done();
      });
    });
  };

  return { server, stop };
}
