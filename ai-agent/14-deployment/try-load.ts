// Run the real service (in the same process, random port) and try four situations: steady load, one customer sending a burst, the agent off switch, graceful shutdown.
// Run: node try-load.ts      The model is a fake model, the 50 ms latency is a number I chose.
import type { AddressInfo } from "node:net";
import { TEST_CASES } from "./src/test-cases.ts";
import { readConfig } from "./src/config.ts";
import { createService } from "./src/server.ts";
import { Log } from "./src/log.ts";
import { Meter } from "./src/meter.ts";
import { Switchboard } from "./src/switchboard.ts";

const TEST_ADMIN_KEY = "admin-key-0123456789";

async function start(env: Record<string, string>) {
  const config = readConfig({ ADMIN_KEY: TEST_ADMIN_KEY, ...env });
  const log = new Log();
  const meter = new Meter();
  const service = createService({ config, switchboard: new Switchboard(log), meter, log });
  await new Promise<void>((done) => service.server.listen(0, done));
  const base = `http://127.0.0.1:${(service.server.address() as AddressInfo).port}`;
  const send = (conversationId: string, message: string) =>
    fetch(`${base}/message`, { method: "POST", body: JSON.stringify({ conversationId, message }) }).then((r) => r.status);
  const metrics = async () => (await (await fetch(`${base}/metrics`, { headers: { "x-admin-key": TEST_ADMIN_KEY } })).json()) as Record<string, unknown>;
  return { service, base, send, metrics };
}

console.log("--- 1. Steady load: 300 messages, 100 customers, 10 requests at once, a fake model that takes 50 ms (1 message in 10 needs a hand-off to a person)");
const NEEDS_HANDOFF = TEST_CASES.filter((c) => c.shouldHandOff);
const NORMAL = TEST_CASES.filter((c) => !c.shouldHandOff);
{
  const { service, send, metrics } = await start({ MODEL_LATENCY_MS: "50" });
  const status: Record<number, number> = {};
  let nextIndex = 0;
  const worker = async () => {
    while (nextIndex < 300) {
      const i = nextIndex++;
      const statusCode = await send(`c-${String(i % 100).padStart(2, "0")}`, (i % 10 === 9 ? NEEDS_HANDOFF[Math.floor(i / 10) % NEEDS_HANDOFF.length]! : NORMAL[i % NORMAL.length]!).message);
      status[statusCode] = (status[statusCode] ?? 0) + 1;
    }
  };
  const startedAt = Date.now();
  await Promise.all(Array.from({ length: 10 }, worker));
  console.log(`Done after ${Date.now() - startedAt} ms. Status codes: ${JSON.stringify(status)}`);
  console.log("Metrics:", JSON.stringify(await metrics()));
  await service.stop();
}

console.log("\n--- 2. One customer sends a burst of 25 messages in a row (limit of 20 messages per minute)");
{
  const { service, send, metrics } = await start({});
  const results: number[] = [];
  for (let i = 0; i < 25; i++) results.push(await send("c-storm", "quán có món gì?"));
  console.log(`Status codes: ${results.filter((m) => m === 200).length} times 200, ${results.filter((m) => m === 429).length} times 429`);
  console.log(`rejectedLimit in the metrics: ${(await metrics()).rejectedLimit}`);
  await service.stop();
}

console.log("\n--- 3. The agent off switch (AGENT_OFF=true)");
{
  const { service, base, metrics } = await start({ AGENT_OFF: "true" });
  for (const message of ["quán mấy giờ mở cửa?", "đơn 1042 đâu rồi"]) {
    const r = await fetch(`${base}/message`, { method: "POST", body: JSON.stringify({ conversationId: "c-01", message }) });
    console.log(`Customer: ${message}\n  → ${r.status} ${(await r.json() as { answer: string }).answer}`);
  }
  const m = await metrics();
  console.log(`Metrics: agentOff=${m.agentOff}, answered=${m.answered}, stayedSilent=${m.stayedSilent}, handedOff=${m.handedOff}, ${JSON.stringify(m.handoffsByReason)}`);
  await service.stop();
}

console.log("\n--- 4. Graceful shutdown: one request is being processed (a model that takes 400 ms) when the service receives the stop command");
{
  const { service, base, send } = await start({ MODEL_LATENCY_MS: "400" });
  const inFlight = send("c-01", "quán có món gì?");
  await new Promise((r) => setTimeout(r, 100));
  const startedAt = Date.now();
  const stopDuration = service.stop(200).then(() => Date.now() - startedAt);
  await new Promise((r) => setTimeout(r, 50));
  console.log(`/readyz while shutting down: ${(await fetch(`${base}/readyz`).catch(() => null))?.status ?? "connection refused"}`);
  console.log(`The request being processed at shutdown: returned ${await inFlight}`);
  console.log(`The service stopped completely ${await stopDuration} ms after the stop command (it waited for that request to finish)`);
  console.log(`A new request after shutdown: ${(await send("c-02", "xin chào").catch((l: Error) => `connection error (${(l.cause as { code?: string } | undefined)?.code ?? l.message})`))}`);
}
