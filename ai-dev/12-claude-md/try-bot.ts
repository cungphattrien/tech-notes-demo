// Send a few messages to the bot, first with AI working well, the second time with a network error in AI. Run: node try-bot.ts
import { createTestBot } from "./src/bot-harness.ts";

async function scenario(subject: string, kind: "good" | "error") {
  console.log(`--- ${subject}`);
  const bot = createTestBot(kind);
  for (const msg of ["cà phê 35k", "grab đi làm 62k", "tiền nhà 3tr", "mua áo 250k", "cà phê 35k", "/loai"]) {
    console.log(`You: ${msg}\nBot: ${await bot.send(42, msg)}`);
  }
  console.log(`(AI calls: ${bot.categorizer.callCount})\n`);
}

await scenario("AI works normally", "good");
await scenario("AI network error (every call throws)", "error");
