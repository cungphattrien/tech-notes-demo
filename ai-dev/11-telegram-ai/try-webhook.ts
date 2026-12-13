// Send three fake requests to the webhook handler: missing header, wrong secret, correct secret. Run: node try-webhook.ts
import { createWebhook } from "./src/bot.ts";
import { createTestBot, createUpdate } from "./src/bot-harness.ts";

const SECRET = "demo-secret-123"; // only for trying; generate a real secret yourself and keep it in an environment variable
const { bot, sent } = createTestBot("good");
const webhook = createWebhook(bot, SECRET);

const pkg = (header: string | null) =>
  webhook(new Request("https://example.com/api/telegram", {
    method: "POST",
    headers: { "content-type": "application/json", ...(header ? { "X-Telegram-Bot-Api-Secret-Token": header } : {}) },
    body: JSON.stringify(createUpdate(1, 42, "cà phê 35k")),
  }));

for (const [name, header] of [["missing header", null], ["wrong secret", "guess"], ["correct secret", SECRET]] as const) {
  const res = await pkg(header);
  console.log(`${name.padEnd(14)} -> HTTP ${res.status}, the bot replied ${sent.length} times`);
  sent.length = 0;
}
