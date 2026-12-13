// Run the real bot: BOT_TOKEN=<token from @BotFather> node src/run-bot.ts
import { createBot } from "./bot.ts";
import type { Entry } from "./expense-book.ts";

const token = process.env.BOT_TOKEN;
if (!token) throw new Error("Missing the BOT_TOKEN environment variable (get it from @BotFather on Telegram).");

const book: Entry[] = []; // kept in memory: stopping the bot loses it
const bot = createBot(token, book);
await bot.start({ onStart: (me) => console.log(`Bot @${me.username} is receiving messages. Press Ctrl+C to stop.`) });
