import assert from "node:assert/strict";
import type { AddressInfo } from "node:net";
import { test } from "node:test";
import { ConfigError, readConfig } from "./config.ts";
import { createService } from "./server.ts";
import { Log } from "./log.ts";
import { percentile, Meter } from "./meter.ts";
import { Switchboard } from "./switchboard.ts";

const TEST_ADMIN_KEY = "admin-key-0123456789";

async function start(env: Record<string, string> = {}, options: { clock?: () => number; switchboard?: Switchboard } = {}) {
  const config = readConfig({ ADMIN_KEY: TEST_ADMIN_KEY, ...env });
  const log = new Log();
  const meter = new Meter();
  const switchboard = options.switchboard ?? new Switchboard(log);
  const service = createService({ config, switchboard, meter, log, clock: options.clock });
  await new Promise<void>((done) => service.server.listen(0, "127.0.0.1", done));
  const base = `http://127.0.0.1:${(service.server.address() as AddressInfo).port}`;
  const send = (conversationId: unknown, message: unknown) => fetch(`${base}/message`, { method: "POST", body: JSON.stringify({ conversationId, message }) });
  return { service, base, send, meter, log, switchboard };
}

test("config: the default values when only ADMIN_KEY is given", () => {
  const c = readConfig({ ADMIN_KEY: TEST_ADMIN_KEY });
  assert.deepEqual(c, { PORT: 3300, AGENT_OFF: false, LIMIT_PER_MINUTE: 20, MAX_MESSAGE_LENGTH: 1000, MODEL_LATENCY_MS: 0, ADMIN_KEY: TEST_ADMIN_KEY });
});

test("config: an empty variable counts as not set, and AGENT_OFF=true and 1 both switch it on", () => {
  assert.equal(readConfig({ ADMIN_KEY: TEST_ADMIN_KEY, PORT: "" }).PORT, 3300);
  assert.equal(readConfig({ ADMIN_KEY: TEST_ADMIN_KEY, AGENT_OFF: "true" }).AGENT_OFF, true);
  assert.equal(readConfig({ ADMIN_KEY: TEST_ADMIN_KEY, AGENT_OFF: "1" }).AGENT_OFF, true);
  assert.equal(readConfig({ ADMIN_KEY: TEST_ADMIN_KEY, AGENT_OFF: "false" }).AGENT_OFF, false);
});

test("config: reports every wrong place at once and does not print the secret key", () => {
  try {
    readConfig({ PORT: "abc", AGENT_OFF: "yes", ADMIN_KEY: "short" });
    assert.fail("it must throw an error");
  } catch (error) {
    assert.ok(error instanceof ConfigError);
    assert.equal(error.errors.length, 3);
    assert.match(error.message, /PORT: .*"abc"/);
    assert.match(error.message, /AGENT_OFF: .*"yes"/);
    assert.doesNotMatch(error.message, /ngan/);
  }
});

test("config: without ADMIN_KEY the service does not start", () => {
  assert.throws(() => readConfig({}), /ADMIN_KEY: required/);
});

test("percentile and Meter: p50, p95, max of 100 measurements from 1 to 100", () => {
  assert.equal(percentile([3, 1, 2], 0.5), 2);
  const s = new Meter();
  for (let i = 1; i <= 100; i++) s.recordLatency(i);
  assert.deepEqual(s.summary().latencyMs, { p50: 50, p95: 95, max: 100 });
  assert.equal(new Meter().summary().latencyMs, null);
});

test("/healthz and /readyz return 200, an unknown path returns 404", async () => {
  const { service, base } = await start();
  assert.equal((await fetch(`${base}/healthz`)).status, 200);
  assert.equal((await fetch(`${base}/readyz`)).status, 200);
  assert.equal((await fetch(`${base}/khong-co`)).status, 404);
  await service.stop();
});

test("/metrics needs the admin key: no key or a wrong key gives 401", async () => {
  const { service, base } = await start();
  assert.equal((await fetch(`${base}/metrics`)).status, 401);
  assert.equal((await fetch(`${base}/metrics`, { headers: { "x-admin-key": "wrong-key-wrong-key-wrong" } })).status, 401);
  assert.equal((await fetch(`${base}/metrics`, { headers: { "x-admin-key": TEST_ADMIN_KEY } })).status, 200);
  await service.stop();
});

test("wrong input is rejected with the right code: broken JSON, a wrong conversation id, an empty message", async () => {
  const { service, base, send } = await start();
  assert.equal((await fetch(`${base}/message`, { method: "POST", body: "not json" })).status, 400);
  assert.equal((await send("has space!", "xin chào")).status, 400);
  assert.equal((await send(42, "xin chào")).status, 400);
  assert.equal((await send("c-1", "   ")).status, 400);
  assert.equal((await send("c-1", 5)).status, 400);
  await service.stop();
});

test("a message that is too long (413) and a request body that is too large (413) are both rejected and counted", async () => {
  const { service, base, send, meter } = await start({ MAX_MESSAGE_LENGTH: "50" });
  assert.equal((await send("c-1", "a".repeat(51))).status, 413);
  assert.equal((await fetch(`${base}/message`, { method: "POST", body: "x".repeat(20_000) })).status, 413);
  assert.equal(meter.rejectedLength, 2);
  assert.equal((await send("c-1", "a".repeat(50))).status, 200);
  await service.stop();
});

test("rate limit: the 21st message in one minute gets 429, after 60 seconds it is allowed again, other customers are not affected", async () => {
  let now = 1_000_000;
  const { service, send, meter } = await start({}, { clock: () => now });
  for (let i = 0; i < 20; i++) assert.equal((await send("c-1", "quán có món gì?")).status, 200);
  assert.equal((await send("c-1", "quán có món gì?")).status, 429);
  assert.equal((await send("c-2", "quán có món gì?")).status, 200);
  now += 61_000;
  assert.equal((await send("c-1", "quán có món gì?")).status, 200);
  assert.equal(meter.rejectedLimit, 1);
  await service.stop();
});

test("a message goes through the switchboard: an ordinary question is answered by the agent, a complaint is handed off and counted by reason", async () => {
  const { service, send, meter } = await start();
  const normal = (await (await send("c-1", "quán có món gì?")).json()) as { answer: string };
  assert.match(normal.answer, /cà phê sữa/);
  await send("c-2", "đơn 1042 bị đổ hết, đền mình");
  await send("c-2", "alo?");
  const t = meter.summary();
  assert.equal(t.answered, 1);
  assert.equal(t.handedOff, 1);
  assert.equal(t.stayedSilent, 1);
  assert.deepEqual(t.handoffsByReason, { "refund": 1 });
  await service.stop();
});

test("the AGENT_OFF switch: every new customer is handed off straight away, the model is not called", async () => {
  const { service, send, meter, log } = await start({ AGENT_OFF: "true" });
  const r = (await (await send("c-1", "quán mấy giờ mở cửa?")).json()) as { answer: string };
  assert.match(r.answer, /nhân viên trả lời trực tiếp/);
  assert.deepEqual(meter.summary().handoffsByReason, { "agent-off": 1 });
  assert.equal(log.ofConversation("c-1").filter((s) => s.kind === "agent-answered" || s.kind === "decision").length, 0);
  await service.stop();
});

test("an unexpected error in the switchboard: the customer gets a short 500, no stack trace leaks, and the error is counted and logged", async () => {
  const broken = new Switchboard(new Log());
  broken.customer = () => {
    throw new Error("the model crashed");
  };
  const { service, send, meter, log } = await start({}, { switchboard: broken });
  const r = await send("c-1", "xin chào");
  assert.equal(r.status, 500);
  const body = await r.text();
  assert.equal(body, '{"error":"internal-error"}');
  assert.equal(meter.internalErrors, 1);
  assert.ok(log.lines.some((d) => d.includes("the model crashed")));
  await service.stop();
});

test("graceful shutdown: a request being processed is still answered, then new connections are refused", async () => {
  const { service, base, send } = await start({ MODEL_LATENCY_MS: "200" });
  const inFlight = send("c-1", "quán có món gì?");
  await new Promise((r) => setTimeout(r, 50));
  let stopped = false;
  const stopping = service.stop().then(() => (stopped = true));
  await new Promise((r) => setTimeout(r, 50));
  assert.equal(stopped, false, "it must not stop while a request is still running");
  assert.equal((await inFlight).status, 200);
  await stopping;
  await assert.rejects(fetch(`${base}/healthz`));
});

test("graceful shutdown has a wait time: while waiting /readyz returns 503 but the service still answers", async () => {
  const { service, base } = await start();
  const stopping = service.stop(150);
  await new Promise((r) => setTimeout(r, 30));
  assert.equal((await fetch(`${base}/readyz`)).status, 503);
  assert.equal((await fetch(`${base}/healthz`)).status, 200);
  await stopping;
});
